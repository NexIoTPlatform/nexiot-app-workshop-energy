package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRulePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationRuleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyAllocationRuleMapper extends BaseMapperX<EnergyAllocationRuleDO> {

    default PageResult<EnergyAllocationRuleDO> selectPage(EnergyAllocationRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyAllocationRuleDO>()
                .eqIfPresent(EnergyAllocationRuleDO::getSiteId, reqVO.getSiteId())
                .likeIfPresent(EnergyAllocationRuleDO::getRuleCode, reqVO.getRuleCode())
                .likeIfPresent(EnergyAllocationRuleDO::getRuleName, reqVO.getRuleName())
                .eqIfPresent(EnergyAllocationRuleDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyAllocationRuleDO::getStatGranularity, reqVO.getStatGranularity())
                .eqIfPresent(EnergyAllocationRuleDO::getAllocationMethod, reqVO.getAllocationMethod())
                .eqIfPresent(EnergyAllocationRuleDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyAllocationRuleDO::getId));
    }

    default EnergyAllocationRuleDO selectBySiteIdAndRuleCode(Long siteId, String ruleCode) {
        return selectOne(new LambdaQueryWrapperX<EnergyAllocationRuleDO>()
                .eq(EnergyAllocationRuleDO::getSiteId, siteId)
                .eq(EnergyAllocationRuleDO::getRuleCode, ruleCode));
    }
}
