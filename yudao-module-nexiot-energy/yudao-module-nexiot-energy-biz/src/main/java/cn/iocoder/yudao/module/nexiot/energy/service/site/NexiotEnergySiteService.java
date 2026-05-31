package cn.iocoder.yudao.module.nexiot.energy.service.site;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_CARBON_FACTORS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_HOLIDAYS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_METERS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_SPACES;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_STORAGE_CONFIGS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_TARIFF_PERIODS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_HAS_TARIFF_POLICIES;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_SITE_TIMEZONE_INVALID;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.carbon.EnergyCarbonFactorMapper;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySitePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.site.EnergySiteConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.holiday.EnergyHolidayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.storage.EnergyStorageConfigMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariff.EnergyTariffPolicyMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariffperiod.EnergyTariffPeriodMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import java.util.List;
import java.time.ZoneId;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergySiteService {

    private static final String DEFAULT_TIMEZONE = ZoneId.systemDefault().getId();

    @Resource
    private EnergySiteMapper siteMapper;
    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergyStorageConfigMapper storageConfigMapper;
    @Resource
    private EnergyTariffPolicyMapper tariffPolicyMapper;
    @Resource
    private EnergyCarbonFactorMapper carbonFactorMapper;
    @Resource
    private EnergyTariffPeriodMapper tariffPeriodMapper;
    @Resource
    private EnergyHolidayMapper holidayMapper;

    public Long createSite(EnergySiteSaveReqVO createReqVO) {
        createReqVO.setCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getCode(), "SITE", createReqVO.getName()));
        validateSiteCodeUnique(null, createReqVO.getCode());
        EnergySiteDO site = EnergySiteConvert.INSTANCE.convert(createReqVO);
        site.setTimezone(normalizeTimezone(createReqVO.getTimezone()));
        siteMapper.insert(site);
        return site.getId();
    }

    public void updateSite(EnergySiteSaveReqVO updateReqVO) {
        EnergySiteDO existing = validateSiteExists(updateReqVO.getId());
        updateReqVO.setCode(StrUtil.blankToDefault(updateReqVO.getCode(), existing.getCode()));
        validateSiteCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        EnergySiteDO updateObj = EnergySiteConvert.INSTANCE.convert(updateReqVO);
        updateObj.setTimezone(normalizeTimezone(updateReqVO.getTimezone()));
        siteMapper.updateById(updateObj);
    }

    public void deleteSite(Long id) {
        validateSiteExists(id);
        if (spaceMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_SPACES);
        }
        if (meterMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_METERS);
        }
        if (storageConfigMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_STORAGE_CONFIGS);
        }
        if (tariffPolicyMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_TARIFF_POLICIES);
        }
        if (carbonFactorMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_CARBON_FACTORS);
        }
        if (tariffPeriodMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_TARIFF_PERIODS);
        }
        if (holidayMapper.selectCountBySiteId(id) > 0) {
            throw exception(ENERGY_SITE_HAS_HOLIDAYS);
        }
        siteMapper.deleteById(id);
    }

    public EnergySiteDO getSite(Long id) {
        return validateSiteExists(id);
    }

    public PageResult<EnergySiteDO> getSitePage(EnergySitePageReqVO pageReqVO) {
        return siteMapper.selectPage(pageReqVO);
    }

    public List<EnergySiteDO> getSiteSimpleList(Integer status) {
        return siteMapper.selectSimpleList(status);
    }

    public EnergySiteDO validateSiteExists(Long id) {
        EnergySiteDO site = siteMapper.selectById(id);
        if (site == null) {
            throw exception(ENERGY_SITE_NOT_EXISTS);
        }
        return site;
    }

    private void validateSiteCodeUnique(Long id, String code) {
        EnergySiteDO site = siteMapper.selectByCode(code);
        if (site == null) {
            return;
        }
        if (id == null || !site.getId().equals(id)) {
            throw exception(ENERGY_SITE_CODE_DUPLICATE);
        }
    }

    public String normalizeTimezone(String timezone) {
        String normalized = StrUtil.blankToDefault(StrUtil.trim(timezone), DEFAULT_TIMEZONE);
        try {
            return ZoneId.of(normalized).getId();
        } catch (Exception ex) {
            throw exception(ENERGY_SITE_TIMEZONE_INVALID);
        }
    }
}
