package cn.iocoder.yudao.module.nexiot.energy.convert.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDetailDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyBillDetailConvertImpl implements EnergyBillDetailConvert {

    @Override
    public EnergyBillDetailRespVO convert(EnergyBillDetailDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyBillDetailRespVO energyBillDetailRespVO = new EnergyBillDetailRespVO();

        energyBillDetailRespVO.setId( bean.getId() );
        energyBillDetailRespVO.setBillId( bean.getBillId() );
        energyBillDetailRespVO.setSiteId( bean.getSiteId() );
        energyBillDetailRespVO.setEnergyType( bean.getEnergyType() );
        energyBillDetailRespVO.setBillMonth( bean.getBillMonth() );
        energyBillDetailRespVO.setSpaceId( bean.getSpaceId() );
        energyBillDetailRespVO.setLineType( bean.getLineType() );
        energyBillDetailRespVO.setSourceType( bean.getSourceType() );
        energyBillDetailRespVO.setSourceId( bean.getSourceId() );
        energyBillDetailRespVO.setUsageValue( bean.getUsageValue() );
        energyBillDetailRespVO.setCostValue( bean.getCostValue() );
        energyBillDetailRespVO.setCarbonValue( bean.getCarbonValue() );
        energyBillDetailRespVO.setQualityStatus( bean.getQualityStatus() );
        energyBillDetailRespVO.setRemark( bean.getRemark() );
        energyBillDetailRespVO.setCreateTime( bean.getCreateTime() );

        return energyBillDetailRespVO;
    }

    @Override
    public List<EnergyBillDetailRespVO> convertList(List<EnergyBillDetailDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyBillDetailRespVO> list1 = new ArrayList<EnergyBillDetailRespVO>( list.size() );
        for ( EnergyBillDetailDO energyBillDetailDO : list ) {
            list1.add( convert( energyBillDetailDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyBillDetailRespVO> convertPage(PageResult<EnergyBillDetailDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyBillDetailRespVO> pageResult = new PageResult<EnergyBillDetailRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
