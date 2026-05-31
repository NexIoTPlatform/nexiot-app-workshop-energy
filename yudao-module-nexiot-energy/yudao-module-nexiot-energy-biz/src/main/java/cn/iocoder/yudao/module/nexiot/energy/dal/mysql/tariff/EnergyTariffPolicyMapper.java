package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariff;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyTariffPolicyMapper extends BaseMapperX<EnergyTariffPolicyDO> {

    default PageResult<EnergyTariffPolicyDO> selectPage(EnergyTariffPolicyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyTariffPolicyDO>()
                .eqIfPresent(EnergyTariffPolicyDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyTariffPolicyDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyTariffPolicyDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyTariffPolicyDO::getEffectiveStartTime)
                .orderByDesc(EnergyTariffPolicyDO::getId));
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyTariffPolicyDO::getSiteId, siteId);
    }

    default EnergyTariffPolicyDO selectActiveBySiteIdAndEnergyTypeAndTime(Long siteId, String energyType,
                                                                          LocalDateTime statTime) {
        LambdaQueryWrapperX<EnergyTariffPolicyDO> query = new LambdaQueryWrapperX<EnergyTariffPolicyDO>()
                .eq(EnergyTariffPolicyDO::getSiteId, siteId)
                .eq(EnergyTariffPolicyDO::getEnergyType, energyType)
                .eq(EnergyTariffPolicyDO::getStatus, 1);
        query.and(wrapper -> wrapper.isNull(EnergyTariffPolicyDO::getEffectiveStartTime)
                .or().le(EnergyTariffPolicyDO::getEffectiveStartTime, statTime));
        query.and(wrapper -> wrapper.isNull(EnergyTariffPolicyDO::getEffectiveEndTime)
                .or().ge(EnergyTariffPolicyDO::getEffectiveEndTime, statTime));
        return selectOne(query
                .orderByDesc(EnergyTariffPolicyDO::getEffectiveStartTime)
                .orderByDesc(EnergyTariffPolicyDO::getId)
                .last("LIMIT 1"));
    }

    default EnergyTariffPolicyDO selectActiveGlobal(String energyType, LocalDateTime statTime) {
        LambdaQueryWrapperX<EnergyTariffPolicyDO> query = new LambdaQueryWrapperX<EnergyTariffPolicyDO>()
                .eq(EnergyTariffPolicyDO::getEnergyType, energyType)
                .eq(EnergyTariffPolicyDO::getStatus, 1);
        query.isNull(EnergyTariffPolicyDO::getSiteId);
        query.and(wrapper -> wrapper.isNull(EnergyTariffPolicyDO::getEffectiveStartTime)
                .or().le(EnergyTariffPolicyDO::getEffectiveStartTime, statTime));
        query.and(wrapper -> wrapper.isNull(EnergyTariffPolicyDO::getEffectiveEndTime)
                .or().ge(EnergyTariffPolicyDO::getEffectiveEndTime, statTime));
        return selectOne(query
                .orderByDesc(EnergyTariffPolicyDO::getEffectiveStartTime)
                .orderByDesc(EnergyTariffPolicyDO::getId)
                .last("LIMIT 1"));
    }
}
