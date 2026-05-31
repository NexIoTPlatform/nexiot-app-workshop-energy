package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariffperiod;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod.EnergyTariffPeriodDO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyTariffPeriodMapper extends BaseMapperX<EnergyTariffPeriodDO> {

    default PageResult<EnergyTariffPeriodDO> selectPage(EnergyTariffPeriodPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyTariffPeriodDO>()
                .eqIfPresent(EnergyTariffPeriodDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyTariffPeriodDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyTariffPeriodDO::getDayType, reqVO.getDayType())
                .eqIfPresent(EnergyTariffPeriodDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyTariffPeriodDO::getEffectiveStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getId));
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyTariffPeriodDO::getSiteId, siteId);
    }

    default List<EnergyTariffPeriodDO> selectListBySiteIdAndEnergyType(Long siteId, String energyType) {
        LambdaQueryWrapperX<EnergyTariffPeriodDO> query = new LambdaQueryWrapperX<EnergyTariffPeriodDO>()
                .eq(EnergyTariffPeriodDO::getEnergyType, energyType)
                .orderByDesc(EnergyTariffPeriodDO::getEffectiveStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getId);
        if (siteId != null) {
            query.eq(EnergyTariffPeriodDO::getSiteId, siteId);
        } else {
            query.isNull(EnergyTariffPeriodDO::getSiteId);
        }
        return selectList(query);
    }

    default int deleteByTemplateScope(Long siteId, String energyType, String dayType,
                                      Integer seasonStartMonth, Integer seasonEndMonth) {
        LambdaQueryWrapperX<EnergyTariffPeriodDO> query = new LambdaQueryWrapperX<>();
        query.eq(EnergyTariffPeriodDO::getEnergyType, energyType);
        query.and(wrapper -> wrapper.eq(EnergyTariffPeriodDO::getDayType, dayType)
                .or().isNull(EnergyTariffPeriodDO::getDayType));
        query.and(wrapper -> wrapper.eq(EnergyTariffPeriodDO::getSeasonStartMonth, seasonStartMonth)
                .or().isNull(EnergyTariffPeriodDO::getSeasonStartMonth));
        query.and(wrapper -> wrapper.eq(EnergyTariffPeriodDO::getSeasonEndMonth, seasonEndMonth)
                .or().isNull(EnergyTariffPeriodDO::getSeasonEndMonth));
        if (siteId != null) {
            query.eq(EnergyTariffPeriodDO::getSiteId, siteId);
        } else {
            query.isNull(EnergyTariffPeriodDO::getSiteId);
        }
        return delete(query);
    }

    default List<EnergyTariffPeriodDO> selectActiveBySiteIdAndEnergyType(Long siteId, String energyType,
                                                                         LocalDateTime statTime) {
        LambdaQueryWrapperX<EnergyTariffPeriodDO> query = new LambdaQueryWrapperX<EnergyTariffPeriodDO>()
                .eq(EnergyTariffPeriodDO::getSiteId, siteId)
                .eq(EnergyTariffPeriodDO::getEnergyType, energyType)
                .eq(EnergyTariffPeriodDO::getStatus, 1);
        query.and(wrapper -> wrapper.isNull(EnergyTariffPeriodDO::getEffectiveStartTime)
                .or().le(EnergyTariffPeriodDO::getEffectiveStartTime, statTime));
        query.and(wrapper -> wrapper.isNull(EnergyTariffPeriodDO::getEffectiveEndTime)
                .or().ge(EnergyTariffPeriodDO::getEffectiveEndTime, statTime));
        return selectList(query
                .orderByAsc(EnergyTariffPeriodDO::getStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getId));
    }

    default List<EnergyTariffPeriodDO> selectActiveGlobal(String energyType, LocalDateTime statTime) {
        LambdaQueryWrapperX<EnergyTariffPeriodDO> query = new LambdaQueryWrapperX<EnergyTariffPeriodDO>()
                .eq(EnergyTariffPeriodDO::getEnergyType, energyType)
                .eq(EnergyTariffPeriodDO::getStatus, 1);
        query.isNull(EnergyTariffPeriodDO::getSiteId);
        query.and(wrapper -> wrapper.isNull(EnergyTariffPeriodDO::getEffectiveStartTime)
                .or().le(EnergyTariffPeriodDO::getEffectiveStartTime, statTime));
        query.and(wrapper -> wrapper.isNull(EnergyTariffPeriodDO::getEffectiveEndTime)
                .or().ge(EnergyTariffPeriodDO::getEffectiveEndTime, statTime));
        return selectList(query
                .orderByAsc(EnergyTariffPeriodDO::getStartTime)
                .orderByAsc(EnergyTariffPeriodDO::getId));
    }
}
