package cn.iocoder.yudao.module.nexiot.energy.convert.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationRuleDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyAllocationRuleConvertImpl implements EnergyAllocationRuleConvert {

    @Override
    public EnergyAllocationRuleDO convert(EnergyAllocationRuleSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyAllocationRuleDO.EnergyAllocationRuleDOBuilder energyAllocationRuleDO = EnergyAllocationRuleDO.builder();

        energyAllocationRuleDO.id( bean.getId() );
        energyAllocationRuleDO.siteId( bean.getSiteId() );
        energyAllocationRuleDO.ruleCode( bean.getRuleCode() );
        energyAllocationRuleDO.ruleName( bean.getRuleName() );
        energyAllocationRuleDO.energyType( bean.getEnergyType() );
        energyAllocationRuleDO.statGranularity( bean.getStatGranularity() );
        energyAllocationRuleDO.sourceType( bean.getSourceType() );
        energyAllocationRuleDO.sourceId( bean.getSourceId() );
        energyAllocationRuleDO.allocationMethod( bean.getAllocationMethod() );
        energyAllocationRuleDO.targetConfigJson( bean.getTargetConfigJson() );
        energyAllocationRuleDO.effectiveStartDate( bean.getEffectiveStartDate() );
        energyAllocationRuleDO.effectiveEndDate( bean.getEffectiveEndDate() );
        energyAllocationRuleDO.status( bean.getStatus() );
        energyAllocationRuleDO.remark( bean.getRemark() );

        return energyAllocationRuleDO.build();
    }

    @Override
    public EnergyAllocationRuleRespVO convert(EnergyAllocationRuleDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyAllocationRuleRespVO energyAllocationRuleRespVO = new EnergyAllocationRuleRespVO();

        energyAllocationRuleRespVO.setId( bean.getId() );
        energyAllocationRuleRespVO.setSiteId( bean.getSiteId() );
        energyAllocationRuleRespVO.setRuleCode( bean.getRuleCode() );
        energyAllocationRuleRespVO.setRuleName( bean.getRuleName() );
        energyAllocationRuleRespVO.setEnergyType( bean.getEnergyType() );
        energyAllocationRuleRespVO.setStatGranularity( bean.getStatGranularity() );
        energyAllocationRuleRespVO.setSourceType( bean.getSourceType() );
        energyAllocationRuleRespVO.setSourceId( bean.getSourceId() );
        energyAllocationRuleRespVO.setAllocationMethod( bean.getAllocationMethod() );
        energyAllocationRuleRespVO.setTargetConfigJson( bean.getTargetConfigJson() );
        energyAllocationRuleRespVO.setEffectiveStartDate( bean.getEffectiveStartDate() );
        energyAllocationRuleRespVO.setEffectiveEndDate( bean.getEffectiveEndDate() );
        energyAllocationRuleRespVO.setStatus( bean.getStatus() );
        energyAllocationRuleRespVO.setRemark( bean.getRemark() );
        energyAllocationRuleRespVO.setCreateTime( bean.getCreateTime() );

        return energyAllocationRuleRespVO;
    }

    @Override
    public List<EnergyAllocationRuleRespVO> convertList(List<EnergyAllocationRuleDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyAllocationRuleRespVO> list1 = new ArrayList<EnergyAllocationRuleRespVO>( list.size() );
        for ( EnergyAllocationRuleDO energyAllocationRuleDO : list ) {
            list1.add( convert( energyAllocationRuleDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyAllocationRuleRespVO> convertPage(PageResult<EnergyAllocationRuleDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyAllocationRuleRespVO> pageResult = new PageResult<EnergyAllocationRuleRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
