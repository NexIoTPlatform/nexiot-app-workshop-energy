package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 * 能源测点原始数据 Mapper。
 */
@Mapper
public interface EnergyPointDataMapper extends BaseMapperX<EnergyPointDataDO> {

    default List<EnergyPointDataDO> selectByQuery(EnergyPointDataQueryReq req) {
        LambdaQueryWrapperX<EnergyPointDataDO> wrapper = buildQueryWrapper(req);
        if (Boolean.TRUE.equals(req.getDesc())) {
            wrapper.orderByDesc(EnergyPointDataDO::getSampleTime)
                    .orderByDesc(EnergyPointDataDO::getId);
        } else {
            wrapper.orderByAsc(EnergyPointDataDO::getSampleTime)
                    .orderByAsc(EnergyPointDataDO::getId);
        }
        applyLimit(wrapper, req.getPageNo(), req.getPageSize(), req.getLimit());
        return selectList(wrapper);
    }

    default Long countByQuery(EnergyPointDataQueryReq req) {
        return selectCount(buildQueryWrapper(req));
    }

    default List<EnergyPointDataDO> selectRecentList(Integer limit) {
        LambdaQueryWrapperX<EnergyPointDataDO> wrapper = new LambdaQueryWrapperX<EnergyPointDataDO>()
                .orderByDesc(EnergyPointDataDO::getSampleTime);
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }
        return selectList(wrapper);
    }

    default List<EnergyPointDataDO> selectListByMeterIdAndTimeRange(Long meterId, java.time.LocalDateTime startTime,
                                                                    java.time.LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .ge(EnergyPointDataDO::getSampleTime, startTime)
                .lt(EnergyPointDataDO::getSampleTime, endTime)
                .orderByAsc(EnergyPointDataDO::getSampleTime)
                .orderByAsc(EnergyPointDataDO::getId));
    }

    default EnergyPointDataDO selectLatestByMeterId(Long meterId) {
        return selectOne(new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .orderByDesc(EnergyPointDataDO::getSampleTime)
                .orderByDesc(EnergyPointDataDO::getId)
                .last("LIMIT 1"));
    }

    default EnergyPointDataDO selectLatestByMeterIdAndPointIds(Long meterId, Collection<Long> pointIds) {
        if (pointIds == null || pointIds.isEmpty()) {
            return null;
        }
        return selectOne(new LambdaQueryWrapper<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .in(EnergyPointDataDO::getPointId, pointIds)
                .orderByDesc(EnergyPointDataDO::getSampleTime)
                .orderByDesc(EnergyPointDataDO::getId)
                .last("LIMIT 1"));
    }

    default EnergyPointDataDO selectLastByMeterIdAndPointIdBeforeTime(Long meterId, Long pointId,
                                                                      java.time.LocalDateTime beforeTime) {
        return selectOne(new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .eq(EnergyPointDataDO::getPointId, pointId)
                .lt(EnergyPointDataDO::getSampleTime, beforeTime)
                .orderByDesc(EnergyPointDataDO::getSampleTime)
                .orderByDesc(EnergyPointDataDO::getId)
                .last("LIMIT 1"));
    }

    default Long countByMeterIdAndTimeRange(Long meterId, java.time.LocalDateTime startTime,
                                            java.time.LocalDateTime endTime) {
        return selectCount(new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .geIfPresent(EnergyPointDataDO::getSampleTime, startTime)
                .ltIfPresent(EnergyPointDataDO::getSampleTime, endTime));
    }

    default Long countWarnByMeterIdAndTimeRange(Long meterId, java.time.LocalDateTime startTime,
                                                java.time.LocalDateTime endTime) {
        return selectCount(new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .geIfPresent(EnergyPointDataDO::getSampleTime, startTime)
                .ltIfPresent(EnergyPointDataDO::getSampleTime, endTime)
                .ne(EnergyPointDataDO::getQualityStatus, 0));
    }

    default List<EnergyPointDataDO> selectReadingCorrectionList(Long meterId, Integer limit) {
        LambdaQueryWrapperX<EnergyPointDataDO> wrapper = new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eq(EnergyPointDataDO::getMeterId, meterId)
                .in(EnergyPointDataDO::getSourceType, List.of("manual_initialize", "manual_correction"))
                .orderByDesc(EnergyPointDataDO::getSampleTime)
                .orderByDesc(EnergyPointDataDO::getId);
        applyLimit(wrapper, null, null, limit);
        return selectList(wrapper);
    }

    private static void applyLimit(LambdaQueryWrapperX<EnergyPointDataDO> wrapper, Integer pageNo,
                                   Integer pageSize, Integer limit) {
        int safeLimit = sanitizeLimit(pageSize != null ? pageSize : limit);
        if (pageNo != null && pageNo > 1) {
            int offset = (pageNo - 1) * safeLimit;
            wrapper.last("LIMIT " + offset + ", " + safeLimit);
            return;
        }
        wrapper.last("LIMIT " + safeLimit);
    }

    private static int sanitizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 200;
        }
        return Math.min(limit, 2000);
    }

    private static LambdaQueryWrapperX<EnergyPointDataDO> buildQueryWrapper(EnergyPointDataQueryReq req) {
        LambdaQueryWrapperX<EnergyPointDataDO> wrapper = new LambdaQueryWrapperX<EnergyPointDataDO>()
                .eqIfPresent(EnergyPointDataDO::getTenantId, req.getTenantId())
                .eqIfPresent(EnergyPointDataDO::getSiteId, req.getSiteId())
                .eqIfPresent(EnergyPointDataDO::getMeterId, req.getMeterId())
                .eqIfPresent(EnergyPointDataDO::getPointId, req.getPointId())
                .eqIfPresent(EnergyPointDataDO::getConfigId, req.getConfigId())
                .eqIfPresent(EnergyPointDataDO::getProductKey, req.getProductKey())
                .eqIfPresent(EnergyPointDataDO::getDeviceId, req.getDeviceId())
                .eqIfPresent(EnergyPointDataDO::getPropertyCode, req.getPropertyCode())
                .eqIfPresent(EnergyPointDataDO::getMetricCode, req.getMetricCode())
                .eqIfPresent(EnergyPointDataDO::getSourceType, req.getSourceType())
                .geIfPresent(EnergyPointDataDO::getSampleTime, req.getStartTime())
                .leIfPresent(EnergyPointDataDO::getSampleTime, req.getEndTime());
        if (StrUtil.isNotBlank(req.getKeyword())) {
            String keyword = req.getKeyword();
            wrapper.and(item -> item.like(EnergyPointDataDO::getDeviceId, keyword)
                    .or()
                    .like(EnergyPointDataDO::getPropertyCode, keyword)
                    .or()
                    .like(EnergyPointDataDO::getMetricCode, keyword)
                    .or()
                    .like(EnergyPointDataDO::getSourceType, keyword)
                    .or()
                    .like(EnergyPointDataDO::getExtraJson, keyword)
                    .or()
                    .like(EnergyPointDataDO::getSourceTraceId, keyword));
        }
        return wrapper;
    }
}
