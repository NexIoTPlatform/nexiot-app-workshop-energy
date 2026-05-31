package cn.iocoder.yudao.module.nexiot.energy.convert.meter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyMeterConvertImpl implements EnergyMeterConvert {

    @Override
    public EnergyMeterDO convert(EnergyMeterSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyMeterDO.EnergyMeterDOBuilder energyMeterDO = EnergyMeterDO.builder();

        energyMeterDO.id( bean.getId() );
        energyMeterDO.siteId( bean.getSiteId() );
        energyMeterDO.spaceId( bean.getSpaceId() );
        energyMeterDO.itemId( bean.getItemId() );
        energyMeterDO.meterCode( bean.getMeterCode() );
        energyMeterDO.meterName( bean.getMeterName() );
        energyMeterDO.meterType( bean.getMeterType() );
        energyMeterDO.energyType( bean.getEnergyType() );
        energyMeterDO.brand( bean.getBrand() );
        energyMeterDO.model( bean.getModel() );
        energyMeterDO.serialNo( bean.getSerialNo() );
        energyMeterDO.meterRole( bean.getMeterRole() );
        energyMeterDO.parentMeterId( bean.getParentMeterId() );
        energyMeterDO.formulaExpression( bean.getFormulaExpression() );
        energyMeterDO.lossRateWarnThreshold( bean.getLossRateWarnThreshold() );
        energyMeterDO.collectMode( bean.getCollectMode() );
        energyMeterDO.calcMode( bean.getCalcMode() );
        energyMeterDO.unit( bean.getUnit() );
        energyMeterDO.multiplier( bean.getMultiplier() );
        energyMeterDO.rolloverMaxValue( bean.getRolloverMaxValue() );
        energyMeterDO.hourlyUsageWarnThreshold( bean.getHourlyUsageWarnThreshold() );
        energyMeterDO.installTime( bean.getInstallTime() );
        energyMeterDO.status( bean.getStatus() );
        energyMeterDO.remark( bean.getRemark() );

        return energyMeterDO.build();
    }

    @Override
    public EnergyMeterRespVO convert(EnergyMeterDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyMeterRespVO energyMeterRespVO = new EnergyMeterRespVO();

        energyMeterRespVO.setId( bean.getId() );
        energyMeterRespVO.setSiteId( bean.getSiteId() );
        energyMeterRespVO.setSpaceId( bean.getSpaceId() );
        energyMeterRespVO.setItemId( bean.getItemId() );
        energyMeterRespVO.setMeterCode( bean.getMeterCode() );
        energyMeterRespVO.setMeterName( bean.getMeterName() );
        energyMeterRespVO.setMeterType( bean.getMeterType() );
        energyMeterRespVO.setEnergyType( bean.getEnergyType() );
        energyMeterRespVO.setBrand( bean.getBrand() );
        energyMeterRespVO.setModel( bean.getModel() );
        energyMeterRespVO.setSerialNo( bean.getSerialNo() );
        energyMeterRespVO.setMeterRole( bean.getMeterRole() );
        energyMeterRespVO.setParentMeterId( bean.getParentMeterId() );
        energyMeterRespVO.setFormulaExpression( bean.getFormulaExpression() );
        energyMeterRespVO.setLossRateWarnThreshold( bean.getLossRateWarnThreshold() );
        energyMeterRespVO.setCollectMode( bean.getCollectMode() );
        energyMeterRespVO.setCalcMode( bean.getCalcMode() );
        energyMeterRespVO.setUnit( bean.getUnit() );
        energyMeterRespVO.setMultiplier( bean.getMultiplier() );
        energyMeterRespVO.setRolloverMaxValue( bean.getRolloverMaxValue() );
        energyMeterRespVO.setHourlyUsageWarnThreshold( bean.getHourlyUsageWarnThreshold() );
        energyMeterRespVO.setInstallTime( bean.getInstallTime() );
        energyMeterRespVO.setStatus( bean.getStatus() );
        energyMeterRespVO.setRemark( bean.getRemark() );
        energyMeterRespVO.setCreateTime( bean.getCreateTime() );

        return energyMeterRespVO;
    }

    @Override
    public List<EnergyMeterRespVO> convertList(List<EnergyMeterDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyMeterRespVO> list1 = new ArrayList<EnergyMeterRespVO>( list.size() );
        for ( EnergyMeterDO energyMeterDO : list ) {
            list1.add( convert( energyMeterDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyMeterRespVO> convertPage(PageResult<EnergyMeterDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyMeterRespVO> pageResult = new PageResult<EnergyMeterRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
