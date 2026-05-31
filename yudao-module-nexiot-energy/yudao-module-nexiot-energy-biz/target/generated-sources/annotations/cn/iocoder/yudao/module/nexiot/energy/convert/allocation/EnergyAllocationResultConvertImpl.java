package cn.iocoder.yudao.module.nexiot.energy.convert.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyAllocationResultConvertImpl implements EnergyAllocationResultConvert {

    @Override
    public EnergyAllocationResultRespVO convert(EnergyAllocationResultDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyAllocationResultRespVO energyAllocationResultRespVO = new EnergyAllocationResultRespVO();

        energyAllocationResultRespVO.setId( bean.getId() );
        energyAllocationResultRespVO.setRuleId( bean.getRuleId() );
        energyAllocationResultRespVO.setSiteId( bean.getSiteId() );
        energyAllocationResultRespVO.setRuleCode( bean.getRuleCode() );
        energyAllocationResultRespVO.setRuleName( bean.getRuleName() );
        energyAllocationResultRespVO.setEnergyType( bean.getEnergyType() );
        energyAllocationResultRespVO.setStatGranularity( bean.getStatGranularity() );
        energyAllocationResultRespVO.setPeriodDate( bean.getPeriodDate() );
        energyAllocationResultRespVO.setSourceType( bean.getSourceType() );
        energyAllocationResultRespVO.setSourceId( bean.getSourceId() );
        energyAllocationResultRespVO.setTargetSpaceId( bean.getTargetSpaceId() );
        energyAllocationResultRespVO.setAllocationMethod( bean.getAllocationMethod() );
        energyAllocationResultRespVO.setAllocationRatio( bean.getAllocationRatio() );
        energyAllocationResultRespVO.setSourceUsageValue( bean.getSourceUsageValue() );
        energyAllocationResultRespVO.setAllocatedUsageValue( bean.getAllocatedUsageValue() );
        energyAllocationResultRespVO.setAllocatedCostValue( bean.getAllocatedCostValue() );
        energyAllocationResultRespVO.setAllocatedCarbonValue( bean.getAllocatedCarbonValue() );
        energyAllocationResultRespVO.setQualityStatus( bean.getQualityStatus() );
        energyAllocationResultRespVO.setRemark( bean.getRemark() );
        energyAllocationResultRespVO.setCreateTime( bean.getCreateTime() );

        return energyAllocationResultRespVO;
    }

    @Override
    public List<EnergyAllocationResultRespVO> convertList(List<EnergyAllocationResultDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyAllocationResultRespVO> list1 = new ArrayList<EnergyAllocationResultRespVO>( list.size() );
        for ( EnergyAllocationResultDO energyAllocationResultDO : list ) {
            list1.add( convert( energyAllocationResultDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyAllocationResultRespVO> convertPage(PageResult<EnergyAllocationResultDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyAllocationResultRespVO> pageResult = new PageResult<EnergyAllocationResultRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
