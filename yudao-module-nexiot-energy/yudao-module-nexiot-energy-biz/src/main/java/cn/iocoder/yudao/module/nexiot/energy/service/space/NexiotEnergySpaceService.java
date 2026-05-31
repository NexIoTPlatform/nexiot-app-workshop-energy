package cn.iocoder.yudao.module.nexiot.energy.service.space;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_HAS_CHILDREN;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_HAS_METERS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_PARENT_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_PARENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_SITE_CHANGE_NOT_ALLOWED;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SPACE_SITE_MISMATCH;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.space.EnergySpaceConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergySpaceService {

    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createSpace(EnergySpaceSaveReqVO createReqVO) {
        siteService.validateSiteExists(createReqVO.getSiteId());
        validateParent(createReqVO.getSiteId(), createReqVO.getParentId(), null);
        createReqVO.setCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getCode(), "SPACE",
                createReqVO.getSiteId(), createReqVO.getParentId(), createReqVO.getSpaceType(), createReqVO.getName()));
        validateSpaceCodeUnique(null, createReqVO.getSiteId(), createReqVO.getCode());
        EnergySpaceDO space = EnergySpaceConvert.INSTANCE.convert(createReqVO);
        spaceMapper.insert(space);
        updatePath(space.getId(), resolvePath(createReqVO.getParentId(), space.getId()));
        return space.getId();
    }

    public void updateSpace(EnergySpaceSaveReqVO updateReqVO) {
        EnergySpaceDO existSpace = validateSpaceExists(updateReqVO.getId());
        if (!existSpace.getSiteId().equals(updateReqVO.getSiteId())) {
            throw exception(ENERGY_SPACE_SITE_CHANGE_NOT_ALLOWED);
        }
        siteService.validateSiteExists(updateReqVO.getSiteId());
        validateParent(updateReqVO.getSiteId(), updateReqVO.getParentId(), existSpace);
        updateReqVO.setCode(StrUtil.blankToDefault(updateReqVO.getCode(), existSpace.getCode()));
        validateSpaceCodeUnique(updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getCode());
        EnergySpaceDO updateObj = EnergySpaceConvert.INSTANCE.convert(updateReqVO);
        spaceMapper.updateById(updateObj);
        String newPath = resolvePath(updateReqVO.getParentId(), updateReqVO.getId());
        updatePath(updateReqVO.getId(), newPath);
        refreshChildrenPath(updateReqVO.getId(), newPath);
    }

    public void deleteSpace(Long id) {
        validateSpaceExists(id);
        if (spaceMapper.selectCountByParentId(id) > 0) {
            throw exception(ENERGY_SPACE_HAS_CHILDREN);
        }
        if (meterMapper.selectCountBySpaceId(id) > 0) {
            throw exception(ENERGY_SPACE_HAS_METERS);
        }
        spaceMapper.deleteById(id);
    }

    public EnergySpaceDO getSpace(Long id) {
        return validateSpaceExists(id);
    }

    public List<EnergySpaceDO> getSpaceList(Long siteId, String name, Integer status) {
        return spaceMapper.selectList(siteId, name, status);
    }

    public EnergySpaceDO validateSpaceExists(Long id) {
        EnergySpaceDO space = spaceMapper.selectById(id);
        if (space == null) {
            throw exception(ENERGY_SPACE_NOT_EXISTS);
        }
        return space;
    }

    private void validateSpaceCodeUnique(Long id, Long siteId, String code) {
        EnergySpaceDO space = spaceMapper.selectBySiteIdAndCode(siteId, code);
        if (space == null) {
            return;
        }
        if (id == null || !space.getId().equals(id)) {
            throw exception(ENERGY_SPACE_CODE_DUPLICATE);
        }
    }

    private void validateParent(Long siteId, Long parentId, EnergySpaceDO currentSpace) {
        if (parentId == null || parentId.equals(0L)) {
            return;
        }
        EnergySpaceDO parentSpace = spaceMapper.selectById(parentId);
        if (parentSpace == null) {
            throw exception(ENERGY_SPACE_PARENT_NOT_EXISTS);
        }
        if (!siteId.equals(parentSpace.getSiteId())) {
            throw exception(ENERGY_SPACE_SITE_MISMATCH);
        }
        if (currentSpace == null) {
            return;
        }
        if (currentSpace.getId().equals(parentId)) {
            throw exception(ENERGY_SPACE_PARENT_INVALID);
        }
        if (StrUtil.isNotBlank(parentSpace.getPath())
                && StrUtil.startWith(parentSpace.getPath(), currentSpace.getPath() + "/")) {
            throw exception(ENERGY_SPACE_PARENT_INVALID);
        }
    }

    private String resolvePath(Long parentId, Long id) {
        if (parentId == null || parentId.equals(0L)) {
            return "/" + id;
        }
        EnergySpaceDO parentSpace = spaceMapper.selectById(parentId);
        if (parentSpace == null || StrUtil.isBlank(parentSpace.getPath())) {
            throw exception(ENERGY_SPACE_PARENT_NOT_EXISTS);
        }
        return parentSpace.getPath() + "/" + id;
    }

    private void updatePath(Long id, String path) {
        EnergySpaceDO updateObj = new EnergySpaceDO();
        updateObj.setId(id);
        updateObj.setPath(path);
        spaceMapper.updateById(updateObj);
    }

    private void refreshChildrenPath(Long parentId, String parentPath) {
        List<EnergySpaceDO> children = spaceMapper.selectListByParentId(parentId);
        for (EnergySpaceDO child : children) {
            String childPath = parentPath + "/" + child.getId();
            updatePath(child.getId(), childPath);
            refreshChildrenPath(child.getId(), childPath);
        }
    }
}
