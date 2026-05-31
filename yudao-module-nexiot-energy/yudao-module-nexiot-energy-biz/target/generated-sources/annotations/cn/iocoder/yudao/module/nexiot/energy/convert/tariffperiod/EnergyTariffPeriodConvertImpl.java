package cn.iocoder.yudao.module.nexiot.energy.convert.tariffperiod;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod.EnergyTariffPeriodDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyTariffPeriodConvertImpl implements EnergyTariffPeriodConvert {

    @Override
    public EnergyTariffPeriodDO convert(EnergyTariffPeriodSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyTariffPeriodDO.EnergyTariffPeriodDOBuilder energyTariffPeriodDO = EnergyTariffPeriodDO.builder();

        energyTariffPeriodDO.id( bean.getId() );
        energyTariffPeriodDO.siteId( bean.getSiteId() );
        energyTariffPeriodDO.energyType( bean.getEnergyType() );
        energyTariffPeriodDO.periodType( bean.getPeriodType() );
        energyTariffPeriodDO.periodName( bean.getPeriodName() );
        energyTariffPeriodDO.dayType( bean.getDayType() );
        energyTariffPeriodDO.seasonStartMonth( bean.getSeasonStartMonth() );
        energyTariffPeriodDO.seasonEndMonth( bean.getSeasonEndMonth() );
        energyTariffPeriodDO.startTime( bean.getStartTime() );
        energyTariffPeriodDO.endTime( bean.getEndTime() );
        energyTariffPeriodDO.priceValue( bean.getPriceValue() );
        energyTariffPeriodDO.currencyCode( bean.getCurrencyCode() );
        energyTariffPeriodDO.effectiveStartTime( bean.getEffectiveStartTime() );
        energyTariffPeriodDO.effectiveEndTime( bean.getEffectiveEndTime() );
        energyTariffPeriodDO.status( bean.getStatus() );
        energyTariffPeriodDO.remark( bean.getRemark() );

        return energyTariffPeriodDO.build();
    }

    @Override
    public EnergyTariffPeriodRespVO convert(EnergyTariffPeriodDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyTariffPeriodRespVO energyTariffPeriodRespVO = new EnergyTariffPeriodRespVO();

        energyTariffPeriodRespVO.setId( bean.getId() );
        energyTariffPeriodRespVO.setSiteId( bean.getSiteId() );
        energyTariffPeriodRespVO.setEnergyType( bean.getEnergyType() );
        energyTariffPeriodRespVO.setPeriodType( bean.getPeriodType() );
        energyTariffPeriodRespVO.setPeriodName( bean.getPeriodName() );
        energyTariffPeriodRespVO.setDayType( bean.getDayType() );
        energyTariffPeriodRespVO.setSeasonStartMonth( bean.getSeasonStartMonth() );
        energyTariffPeriodRespVO.setSeasonEndMonth( bean.getSeasonEndMonth() );
        energyTariffPeriodRespVO.setStartTime( bean.getStartTime() );
        energyTariffPeriodRespVO.setEndTime( bean.getEndTime() );
        energyTariffPeriodRespVO.setPriceValue( bean.getPriceValue() );
        energyTariffPeriodRespVO.setCurrencyCode( bean.getCurrencyCode() );
        energyTariffPeriodRespVO.setEffectiveStartTime( bean.getEffectiveStartTime() );
        energyTariffPeriodRespVO.setEffectiveEndTime( bean.getEffectiveEndTime() );
        energyTariffPeriodRespVO.setStatus( bean.getStatus() );
        energyTariffPeriodRespVO.setRemark( bean.getRemark() );
        energyTariffPeriodRespVO.setCreateTime( bean.getCreateTime() );

        return energyTariffPeriodRespVO;
    }

    @Override
    public List<EnergyTariffPeriodRespVO> convertList(List<EnergyTariffPeriodDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyTariffPeriodRespVO> list1 = new ArrayList<EnergyTariffPeriodRespVO>( list.size() );
        for ( EnergyTariffPeriodDO energyTariffPeriodDO : list ) {
            list1.add( convert( energyTariffPeriodDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyTariffPeriodRespVO> convertPage(PageResult<EnergyTariffPeriodDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyTariffPeriodRespVO> pageResult = new PageResult<EnergyTariffPeriodRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
