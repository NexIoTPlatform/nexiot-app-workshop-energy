package cn.iocoder.yudao.module.nexiot.energy.convert.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyBillConvertImpl implements EnergyBillConvert {

    @Override
    public EnergyBillRespVO convert(EnergyBillDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyBillRespVO energyBillRespVO = new EnergyBillRespVO();

        energyBillRespVO.setId( bean.getId() );
        energyBillRespVO.setSiteId( bean.getSiteId() );
        energyBillRespVO.setBillNo( bean.getBillNo() );
        energyBillRespVO.setBillName( bean.getBillName() );
        energyBillRespVO.setEnergyType( bean.getEnergyType() );
        energyBillRespVO.setBillMonth( bean.getBillMonth() );
        energyBillRespVO.setBillStatus( bean.getBillStatus() );
        energyBillRespVO.setBaseUsageValue( bean.getBaseUsageValue() );
        energyBillRespVO.setBaseCostValue( bean.getBaseCostValue() );
        energyBillRespVO.setBaseCarbonValue( bean.getBaseCarbonValue() );
        energyBillRespVO.setAllocationUsageValue( bean.getAllocationUsageValue() );
        energyBillRespVO.setAllocationCostValue( bean.getAllocationCostValue() );
        energyBillRespVO.setAllocationCarbonValue( bean.getAllocationCarbonValue() );
        energyBillRespVO.setAdjustmentCostValue( bean.getAdjustmentCostValue() );
        energyBillRespVO.setDemandCostValue( bean.getDemandCostValue() );
        energyBillRespVO.setCapacityCostValue( bean.getCapacityCostValue() );
        energyBillRespVO.setPowerFactorCostValue( bean.getPowerFactorCostValue() );
        energyBillRespVO.setLossCostValue( bean.getLossCostValue() );
        energyBillRespVO.setTotalUsageValue( bean.getTotalUsageValue() );
        energyBillRespVO.setTotalCostValue( bean.getTotalCostValue() );
        energyBillRespVO.setTotalCarbonValue( bean.getTotalCarbonValue() );
        energyBillRespVO.setDetailCount( bean.getDetailCount() );
        energyBillRespVO.setConfirmedTime( bean.getConfirmedTime() );
        energyBillRespVO.setConfirmedUserId( bean.getConfirmedUserId() );
        energyBillRespVO.setConfirmedUserName( bean.getConfirmedUserName() );
        energyBillRespVO.setRemark( bean.getRemark() );
        energyBillRespVO.setCreateTime( bean.getCreateTime() );

        return energyBillRespVO;
    }

    @Override
    public List<EnergyBillRespVO> convertList(List<EnergyBillDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyBillRespVO> list1 = new ArrayList<EnergyBillRespVO>( list.size() );
        for ( EnergyBillDO energyBillDO : list ) {
            list1.add( convert( energyBillDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyBillRespVO> convertPage(PageResult<EnergyBillDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyBillRespVO> pageResult = new PageResult<EnergyBillRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
