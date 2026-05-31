package cn.iocoder.yudao.module.nexiot.energy.service.setup;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_NAME_REQUIRED;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_SITE_MISMATCH;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo.EnergyRoomMeterSetupReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo.EnergyRoomMeterSetupRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergySetupService {

    private static final int STATUS_ENABLE = 1;
    private static final String SPACE_TYPE_CAMPUS = "CAMPUS";
    private static final String SPACE_TYPE_BUILDING = "BUILDING";
    private static final String SPACE_TYPE_FLOOR = "FLOOR";
    private static final String SPACE_TYPE_ROOM = "ROOM";

    @Resource
    private NexiotEnergySiteService siteService;
    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergyMeterPointMapper meterPointMapper;

    @Transactional(rollbackFor = Exception.class)
    public EnergyRoomMeterSetupRespVO setupRoomMeter(EnergyRoomMeterSetupReqVO reqVO) {
        siteService.validateSiteExists(reqVO.getSiteId());

        Counter counter = new Counter();
        EnergySpaceDO campus;
        EnergySpaceDO building;
        EnergySpaceDO floor;
        EnergySpaceDO room;
        int touchedSpaceCount;
        if (reqVO.getRoomId() != null) {
            room = validateExistingSpace(reqVO.getSiteId(), reqVO.getRoomId());
            List<EnergySpaceDO> hierarchy = resolveSpaceHierarchy(room);
            campus = findSpaceByType(hierarchy, SPACE_TYPE_CAMPUS);
            building = findSpaceByType(hierarchy, SPACE_TYPE_BUILDING);
            floor = findSpaceByType(hierarchy, SPACE_TYPE_FLOOR);
            touchedSpaceCount = hierarchy.size();
        } else {
            campus = resolveOptionalSpace(reqVO.getSiteId(), 0L, SPACE_TYPE_CAMPUS,
                    reqVO.getCampusId(), reqVO.getCampusCode(), reqVO.getCampusName(), counter);
            Long buildingParentId = campus != null ? campus.getId() : 0L;
            building = resolveRequiredSpace(reqVO.getSiteId(), buildingParentId, SPACE_TYPE_BUILDING,
                    reqVO.getBuildingId(), reqVO.getBuildingCode(), reqVO.getBuildingName(), counter);
            floor = resolveRequiredSpace(reqVO.getSiteId(), building.getId(), SPACE_TYPE_FLOOR,
                    reqVO.getFloorId(), reqVO.getFloorCode(), reqVO.getFloorName(), counter);
            room = resolveRequiredSpace(reqVO.getSiteId(), floor.getId(), SPACE_TYPE_ROOM,
                    reqVO.getRoomId(), reqVO.getRoomCode(), reqVO.getRoomName(), counter);
            touchedSpaceCount = 3 + (campus != null ? 1 : 0);
        }

        UpsertMeterResult meterResult = upsertMeter(reqVO, room.getId());
        List<EnergyRoomMeterSetupRespVO.PointResult> pointResults = upsertPoints(
                meterResult.meter().getId(), reqVO.getPoints(), counter);

        EnergyRoomMeterSetupRespVO respVO = new EnergyRoomMeterSetupRespVO();
        respVO.setSiteId(reqVO.getSiteId());
        respVO.setCampusId(campus != null ? campus.getId() : null);
        respVO.setBuildingId(building != null ? building.getId() : null);
        respVO.setFloorId(floor != null ? floor.getId() : null);
        respVO.setRoomId(room.getId());
        respVO.setMeterId(meterResult.meter().getId());
        respVO.setMeterCode(meterResult.meter().getMeterCode());
        respVO.setMeterCreated(meterResult.created());
        respVO.setMeterUpdated(!meterResult.created());
        respVO.setTouchedSpaceCount(touchedSpaceCount);
        respVO.setCreatedSpaceCount(counter.createdSpaceCount);
        respVO.setCreatedPointCount(counter.createdPointCount);
        respVO.setUpdatedPointCount(counter.updatedPointCount);
        respVO.setOperationMessage(buildOperationMessage(respVO));
        respVO.setNextActionHint("请初始化现场读数；如修改了历史读数，系统会自动刷新聚合");
        respVO.setPoints(pointResults);
        return respVO;
    }

    private EnergySpaceDO resolveOptionalSpace(Long siteId, Long parentId, String spaceType, Long id,
                                               String code, String name, Counter counter) {
        if (id == null && StrUtil.isBlank(code) && StrUtil.isBlank(name)) {
            return null;
        }
        return resolveRequiredSpace(siteId, parentId, spaceType, id, code, name, counter);
    }

    private EnergySpaceDO resolveRequiredSpace(Long siteId, Long parentId, String spaceType, Long id,
                                               String code, String name, Counter counter) {
        if (id != null) {
            EnergySpaceDO existing = spaceMapper.selectById(id);
            if (existing == null) {
                throw exception(ENERGY_SPACE_NOT_EXISTS);
            }
            if (!existing.getSiteId().equals(siteId)) {
                throw exception(ENERGY_SPACE_SITE_MISMATCH);
            }
            if (StrUtil.isNotBlank(name) && !safeEquals(existing.getName(), name)) {
                EnergySpaceDO updateObj = new EnergySpaceDO();
                updateObj.setId(existing.getId());
                updateObj.setName(StrUtil.trim(name));
                spaceMapper.updateById(updateObj);
                existing = spaceMapper.selectById(id);
            }
            return existing;
        }

        if (StrUtil.isBlank(code) && StrUtil.isBlank(name)) {
            throw exception(ENERGY_SPACE_NAME_REQUIRED);
        }

        String normalizedCode = normalizeCode(code, name, spaceType, siteId, parentId);
        EnergySpaceDO existing = spaceMapper.selectBySiteIdAndCode(siteId, normalizedCode);
        if (existing != null) {
            return existing;
        }

        EnergySpaceDO space = EnergySpaceDO.builder()
                .siteId(siteId)
                .parentId(parentId)
                .spaceType(spaceType)
                .code(normalizedCode)
                .name(StrUtil.blankToDefault(StrUtil.trim(name), normalizedCode))
                .sort(defaultSort(spaceType))
                .status(STATUS_ENABLE)
                .build();
        spaceMapper.insert(space);
        updateSpacePath(space.getId(), parentId);
        counter.createdSpaceCount++;
        return spaceMapper.selectById(space.getId());
    }

    private EnergySpaceDO validateExistingSpace(Long siteId, Long spaceId) {
        EnergySpaceDO space = spaceMapper.selectById(spaceId);
        if (space == null) {
            throw exception(ENERGY_SPACE_NOT_EXISTS);
        }
        if (!siteId.equals(space.getSiteId())) {
            throw exception(ENERGY_SPACE_SITE_MISMATCH);
        }
        return space;
    }

    private List<EnergySpaceDO> resolveSpaceHierarchy(EnergySpaceDO space) {
        List<EnergySpaceDO> hierarchy = new ArrayList<>();
        EnergySpaceDO current = space;
        while (current != null) {
            hierarchy.add(0, current);
            Long parentId = current.getParentId();
            if (parentId == null || parentId.equals(0L)) {
                break;
            }
            current = spaceMapper.selectById(parentId);
        }
        return hierarchy;
    }

    private EnergySpaceDO findSpaceByType(List<EnergySpaceDO> hierarchy, String spaceType) {
        for (EnergySpaceDO space : hierarchy) {
            if (spaceType.equalsIgnoreCase(StrUtil.nullToEmpty(space.getSpaceType()))) {
                return space;
            }
        }
        return null;
    }

    private UpsertMeterResult upsertMeter(EnergyRoomMeterSetupReqVO reqVO, Long roomId) {
        String meterCode = StrUtil.isNotBlank(reqVO.getMeterCode())
                ? NexiotEnergyCodeUtils.ensureCode(reqVO.getMeterCode(), "METER",
                reqVO.getSiteId(), roomId, reqVO.getEnergyType())
                : NexiotEnergyCodeUtils.buildStableCode("METER",
                reqVO.getSiteId(), roomId, reqVO.getEnergyType());
        EnergyMeterDO existing = reqVO.getMeterId() != null ? meterMapper.selectById(reqVO.getMeterId()) : null;
        if (existing == null) {
            existing = meterMapper.selectBySiteIdAndMeterCode(reqVO.getSiteId(), meterCode);
        }
        if (existing == null) {
            EnergyMeterDO meter = EnergyMeterDO.builder()
                    .siteId(reqVO.getSiteId())
                    .spaceId(roomId)
                    .meterCode(meterCode)
                    .meterName(StrUtil.blankToDefault(reqVO.getMeterName(), meterCode))
                    .meterType(StrUtil.blankToDefault(reqVO.getMeterType(), defaultMeterType(reqVO.getEnergyType())))
                    .energyType(reqVO.getEnergyType())
                    .meterRole(StrUtil.blankToDefault(reqVO.getMeterRole(), "physical"))
                    .parentMeterId(reqVO.getParentMeterId())
                    .collectMode(StrUtil.blankToDefault(reqVO.getCollectMode(), "device"))
                    .calcMode(StrUtil.blankToDefault(reqVO.getCalcMode(), "delta"))
                    .unit(reqVO.getUnit())
                    .multiplier(defaultBigDecimal(reqVO.getMultiplier(), BigDecimal.ONE))
                    .rolloverMaxValue(reqVO.getRolloverMaxValue())
                    .hourlyUsageWarnThreshold(reqVO.getHourlyUsageWarnThreshold())
                    .installTime(reqVO.getInstallTime())
                    .status(reqVO.getStatus() != null ? reqVO.getStatus() : STATUS_ENABLE)
                    .remark(reqVO.getRemark())
                    .build();
            meterMapper.insert(meter);
            return new UpsertMeterResult(meter, true);
        }

        EnergyMeterDO updateObj = EnergyMeterDO.builder()
                .id(existing.getId())
                .siteId(reqVO.getSiteId())
                .spaceId(roomId)
                .meterCode(existing.getMeterCode())
                .meterName(StrUtil.blankToDefault(reqVO.getMeterName(), existing.getMeterName()))
                .meterType(StrUtil.blankToDefault(reqVO.getMeterType(), existing.getMeterType()))
                .energyType(StrUtil.blankToDefault(reqVO.getEnergyType(), existing.getEnergyType()))
                .meterRole(StrUtil.blankToDefault(reqVO.getMeterRole(), existing.getMeterRole()))
                .parentMeterId(reqVO.getParentMeterId())
                .collectMode(StrUtil.blankToDefault(reqVO.getCollectMode(), existing.getCollectMode()))
                .calcMode(StrUtil.blankToDefault(reqVO.getCalcMode(), existing.getCalcMode()))
                .unit(StrUtil.blankToDefault(reqVO.getUnit(), existing.getUnit()))
                .multiplier(defaultBigDecimal(reqVO.getMultiplier(), existing.getMultiplier()))
                .rolloverMaxValue(reqVO.getRolloverMaxValue() != null
                        ? reqVO.getRolloverMaxValue() : existing.getRolloverMaxValue())
                .hourlyUsageWarnThreshold(reqVO.getHourlyUsageWarnThreshold() != null
                        ? reqVO.getHourlyUsageWarnThreshold() : existing.getHourlyUsageWarnThreshold())
                .installTime(reqVO.getInstallTime() != null ? reqVO.getInstallTime() : existing.getInstallTime())
                .status(reqVO.getStatus() != null ? reqVO.getStatus() : existing.getStatus())
                .remark(StrUtil.blankToDefault(reqVO.getRemark(), existing.getRemark()))
                .build();
        meterMapper.updateById(updateObj);
        return new UpsertMeterResult(meterMapper.selectById(existing.getId()), false);
    }

    private List<EnergyRoomMeterSetupRespVO.PointResult> upsertPoints(
            Long meterId, List<EnergyRoomMeterSetupReqVO.PointMapping> points, Counter counter) {
        if (points == null || points.isEmpty()) {
            return List.of();
        }
        List<EnergyRoomMeterSetupRespVO.PointResult> results = new ArrayList<>(points.size());
        for (EnergyRoomMeterSetupReqVO.PointMapping point : points) {
            UpsertPointResult pointResult = upsertPoint(meterId, point);
            if (pointResult.created()) {
                counter.createdPointCount++;
            } else {
                counter.updatedPointCount++;
            }
            EnergyRoomMeterSetupRespVO.PointResult respPoint = new EnergyRoomMeterSetupRespVO.PointResult();
            respPoint.setPointId(pointResult.point().getId());
            respPoint.setMetricCode(pointResult.point().getMetricCode());
            respPoint.setCreated(pointResult.created());
            results.add(respPoint);
        }
        return results;
    }

    private UpsertPointResult upsertPoint(Long meterId, EnergyRoomMeterSetupReqVO.PointMapping point) {
        EnergyMeterPointDO existing = point.getPointId() != null ? meterPointMapper.selectById(point.getPointId()) : null;
        if (existing == null) {
            existing = meterPointMapper.selectByDeviceMapping(point.getConfigId(), point.getProductKey(),
                    point.getDeviceId(), point.getPropertyCode());
        }
        if (existing == null) {
            EnergyMeterPointDO meterPoint = buildMeterPoint(null, meterId, point);
            meterPointMapper.insert(meterPoint);
            return new UpsertPointResult(meterPoint, true);
        }
        EnergyMeterPointDO updateObj = buildMeterPoint(existing.getId(), meterId, point);
        meterPointMapper.updateById(updateObj);
        return new UpsertPointResult(meterPointMapper.selectById(existing.getId()), false);
    }

    private EnergyMeterPointDO buildMeterPoint(Long id, Long meterId, EnergyRoomMeterSetupReqVO.PointMapping point) {
        EnergyMeterPointDO meterPoint = EnergyMeterPointDO.builder()
                .id(id)
                .meterId(meterId)
                .configId(point.getConfigId())
                .productKey(point.getProductKey())
                .deviceId(point.getDeviceId())
                .propertyCode(point.getPropertyCode())
                .metricCode(StrUtil.blankToDefault(point.getMetricCode(), defaultMetricCode(point)))
                .metricName(point.getMetricName())
                .sourceUnit(point.getSourceUnit())
                .targetUnit(point.getTargetUnit())
                .coefficient(defaultBigDecimal(point.getCoefficient(), BigDecimal.ONE))
                .expression(point.getExpression())
                .pointRole(StrUtil.blankToDefault(point.getPointRole(),
                        Boolean.TRUE.equals(point.getIsTotalizer()) ? "totalizer" : "instant"))
                .isTotalizer(Boolean.TRUE.equals(point.getIsTotalizer()))
                .status(point.getStatus() != null ? point.getStatus() : STATUS_ENABLE)
                .remark(point.getRemark())
                .build();
        return meterPoint;
    }

    private void updateSpacePath(Long id, Long parentId) {
        EnergySpaceDO updateObj = new EnergySpaceDO();
        updateObj.setId(id);
        updateObj.setPath(resolvePath(parentId, id));
        spaceMapper.updateById(updateObj);
    }

    private String resolvePath(Long parentId, Long id) {
        if (parentId == null || parentId.equals(0L)) {
            return "/" + id;
        }
        EnergySpaceDO parent = spaceMapper.selectById(parentId);
        if (parent == null || StrUtil.isBlank(parent.getPath())) {
            return "/" + parentId + "/" + id;
        }
        return parent.getPath() + "/" + id;
    }

    private String normalizeCode(String code, String name, String spaceType, Long siteId, Long parentId) {
        return StrUtil.isNotBlank(code)
                ? NexiotEnergyCodeUtils.ensureCode(code, spaceType, siteId, parentId, name)
                : NexiotEnergyCodeUtils.buildStableCode(spaceType, siteId, parentId, name);
    }

    private Integer defaultSort(String spaceType) {
        return switch (spaceType) {
            case SPACE_TYPE_CAMPUS -> 10;
            case SPACE_TYPE_BUILDING -> 20;
            case SPACE_TYPE_FLOOR -> 30;
            case SPACE_TYPE_ROOM -> 40;
            default -> 100;
        };
    }

    private String defaultMeterType(String energyType) {
        return "water".equals(energyType) ? "water-meter" : "electric-meter";
    }

    private String defaultMetricCode(EnergyRoomMeterSetupReqVO.PointMapping point) {
        String role = StrUtil.blankToDefault(point.getPointRole(),
                Boolean.TRUE.equals(point.getIsTotalizer()) ? "usage" : "instant");
        return StrUtil.blankToDefault(point.getPropertyCode(), role).toUpperCase();
    }

    private BigDecimal defaultBigDecimal(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }

    private String buildOperationMessage(EnergyRoomMeterSetupRespVO respVO) {
        String meterAction = Boolean.TRUE.equals(respVO.getMeterCreated()) ? "新建表计 1 块" : "更新表计 1 块";
        return "已确认空间 " + defaultInteger(respVO.getTouchedSpaceCount()) + " 个"
                + "，新建空间 " + defaultInteger(respVO.getCreatedSpaceCount()) + " 个"
                + "，" + meterAction
                + "，新建测点 " + defaultInteger(respVO.getCreatedPointCount()) + " 个"
                + "，更新测点 " + defaultInteger(respVO.getUpdatedPointCount()) + " 个";
    }

    private Integer defaultInteger(Integer value) {
        return value != null ? value : 0;
    }

    private boolean safeEquals(Object left, Object right) {
        return left == null ? right == null : left.equals(right);
    }

    private static class Counter {

        private int createdSpaceCount;
        private int createdPointCount;
        private int updatedPointCount;
    }

    private record UpsertMeterResult(EnergyMeterDO meter, boolean created) {
    }

    private record UpsertPointResult(EnergyMeterPointDO point, boolean created) {
    }
}
