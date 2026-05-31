package cn.iocoder.yudao.module.nexiot.energy.convert.tariff;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyTariffPolicyConvertImpl implements EnergyTariffPolicyConvert {

    @Override
    public EnergyTariffPolicyDO convert(EnergyTariffPolicySaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyTariffPolicyDO.EnergyTariffPolicyDOBuilder energyTariffPolicyDO = EnergyTariffPolicyDO.builder();

        energyTariffPolicyDO.id( bean.getId() );
        energyTariffPolicyDO.siteId( bean.getSiteId() );
        energyTariffPolicyDO.energyType( bean.getEnergyType() );
        energyTariffPolicyDO.policyName( bean.getPolicyName() );
        energyTariffPolicyDO.pricingMode( bean.getPricingMode() );
        energyTariffPolicyDO.priceValue( bean.getPriceValue() );
        energyTariffPolicyDO.ladderConfigJson( bean.getLadderConfigJson() );
        energyTariffPolicyDO.demandPrice( bean.getDemandPrice() );
        energyTariffPolicyDO.capacityPrice( bean.getCapacityPrice() );
        energyTariffPolicyDO.taxRate( bean.getTaxRate() );
        energyTariffPolicyDO.billingCycle( bean.getBillingCycle() );
        energyTariffPolicyDO.currencyCode( bean.getCurrencyCode() );
        energyTariffPolicyDO.effectiveStartTime( bean.getEffectiveStartTime() );
        energyTariffPolicyDO.effectiveEndTime( bean.getEffectiveEndTime() );
        energyTariffPolicyDO.status( bean.getStatus() );
        energyTariffPolicyDO.remark( bean.getRemark() );

        return energyTariffPolicyDO.build();
    }

    @Override
    public EnergyTariffPolicyRespVO convert(EnergyTariffPolicyDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyTariffPolicyRespVO energyTariffPolicyRespVO = new EnergyTariffPolicyRespVO();

        energyTariffPolicyRespVO.setId( bean.getId() );
        energyTariffPolicyRespVO.setSiteId( bean.getSiteId() );
        energyTariffPolicyRespVO.setEnergyType( bean.getEnergyType() );
        energyTariffPolicyRespVO.setPolicyName( bean.getPolicyName() );
        energyTariffPolicyRespVO.setPricingMode( bean.getPricingMode() );
        energyTariffPolicyRespVO.setPriceValue( bean.getPriceValue() );
        energyTariffPolicyRespVO.setLadderConfigJson( bean.getLadderConfigJson() );
        energyTariffPolicyRespVO.setDemandPrice( bean.getDemandPrice() );
        energyTariffPolicyRespVO.setCapacityPrice( bean.getCapacityPrice() );
        energyTariffPolicyRespVO.setTaxRate( bean.getTaxRate() );
        energyTariffPolicyRespVO.setBillingCycle( bean.getBillingCycle() );
        energyTariffPolicyRespVO.setCurrencyCode( bean.getCurrencyCode() );
        energyTariffPolicyRespVO.setEffectiveStartTime( bean.getEffectiveStartTime() );
        energyTariffPolicyRespVO.setEffectiveEndTime( bean.getEffectiveEndTime() );
        energyTariffPolicyRespVO.setStatus( bean.getStatus() );
        energyTariffPolicyRespVO.setRemark( bean.getRemark() );
        energyTariffPolicyRespVO.setCreateTime( bean.getCreateTime() );

        return energyTariffPolicyRespVO;
    }

    @Override
    public List<EnergyTariffPolicyRespVO> convertList(List<EnergyTariffPolicyDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyTariffPolicyRespVO> list1 = new ArrayList<EnergyTariffPolicyRespVO>( list.size() );
        for ( EnergyTariffPolicyDO energyTariffPolicyDO : list ) {
            list1.add( convert( energyTariffPolicyDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyTariffPolicyRespVO> convertPage(PageResult<EnergyTariffPolicyDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyTariffPolicyRespVO> pageResult = new PageResult<EnergyTariffPolicyRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
