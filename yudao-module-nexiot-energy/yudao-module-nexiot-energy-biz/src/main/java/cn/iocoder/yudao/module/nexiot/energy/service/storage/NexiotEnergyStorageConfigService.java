package cn.iocoder.yudao.module.nexiot.energy.service.storage;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_STORAGE_CONFIG_NOT_EXISTS;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.storage.EnergyStorageConfigConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.storage.EnergyStorageConfigDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.storage.EnergyStorageConfigMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyStorageConfigService {

    @Resource
    private EnergyStorageConfigMapper storageConfigMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createStorageConfig(EnergyStorageConfigSaveReqVO createReqVO) {
        validateSite(createReqVO.getSiteId());
        if (Boolean.TRUE.equals(createReqVO.getIsDefault())) {
            storageConfigMapper.clearDefaultBySiteId(createReqVO.getSiteId());
        }
        EnergyStorageConfigDO config = EnergyStorageConfigConvert.INSTANCE.convert(createReqVO);
        storageConfigMapper.insert(config);
        return config.getId();
    }

    public void updateStorageConfig(EnergyStorageConfigSaveReqVO updateReqVO) {
        validateStorageConfigExists(updateReqVO.getId());
        validateSite(updateReqVO.getSiteId());
        if (Boolean.TRUE.equals(updateReqVO.getIsDefault())) {
            storageConfigMapper.clearDefaultBySiteId(updateReqVO.getSiteId());
        }
        EnergyStorageConfigDO updateObj = EnergyStorageConfigConvert.INSTANCE.convert(updateReqVO);
        storageConfigMapper.updateById(updateObj);
    }

    public void deleteStorageConfig(Long id) {
        validateStorageConfigExists(id);
        storageConfigMapper.deleteById(id);
    }

    public EnergyStorageConfigDO getStorageConfig(Long id) {
        return validateStorageConfigExists(id);
    }

    public PageResult<EnergyStorageConfigDO> getStorageConfigPage(EnergyStorageConfigPageReqVO pageReqVO) {
        return storageConfigMapper.selectPage(pageReqVO);
    }

    public String resolveStoragePolicy(Long siteId) {
        EnergyStorageConfigDO siteDefault = storageConfigMapper.selectDefaultBySiteId(siteId);
        if (siteDefault != null) {
            return siteDefault.getPolicyCode();
        }
        if (siteId != null) {
            EnergyStorageConfigDO globalDefault = storageConfigMapper.selectDefaultBySiteId(null);
            if (globalDefault != null) {
                return globalDefault.getPolicyCode();
            }
        }
        return null;
    }

    public EnergyStorageConfigDO validateStorageConfigExists(Long id) {
        EnergyStorageConfigDO config = storageConfigMapper.selectById(id);
        if (config == null) {
            throw exception(ENERGY_STORAGE_CONFIG_NOT_EXISTS);
        }
        return config;
    }

    private void validateSite(Long siteId) {
        if (siteId != null) {
            siteService.validateSiteExists(siteId);
        }
    }
}
