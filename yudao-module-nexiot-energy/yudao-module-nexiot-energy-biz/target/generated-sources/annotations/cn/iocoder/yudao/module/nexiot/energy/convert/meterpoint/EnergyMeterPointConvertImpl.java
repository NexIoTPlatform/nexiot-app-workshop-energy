package cn.iocoder.yudao.module.nexiot.energy.convert.meterpoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyMeterPointConvertImpl implements EnergyMeterPointConvert {

    @Override
    public EnergyMeterPointDO convert(EnergyMeterPointSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyMeterPointDO.EnergyMeterPointDOBuilder energyMeterPointDO = EnergyMeterPointDO.builder();

        energyMeterPointDO.id( bean.getId() );
        energyMeterPointDO.meterId( bean.getMeterId() );
        energyMeterPointDO.configId( bean.getConfigId() );
        energyMeterPointDO.productKey( bean.getProductKey() );
        energyMeterPointDO.deviceId( bean.getDeviceId() );
        energyMeterPointDO.propertyCode( bean.getPropertyCode() );
        energyMeterPointDO.metricCode( bean.getMetricCode() );
        energyMeterPointDO.metricName( bean.getMetricName() );
        energyMeterPointDO.sourceUnit( bean.getSourceUnit() );
        energyMeterPointDO.targetUnit( bean.getTargetUnit() );
        energyMeterPointDO.coefficient( bean.getCoefficient() );
        energyMeterPointDO.expression( bean.getExpression() );
        energyMeterPointDO.pointRole( bean.getPointRole() );
        energyMeterPointDO.isTotalizer( bean.getIsTotalizer() );
        energyMeterPointDO.status( bean.getStatus() );
        energyMeterPointDO.remark( bean.getRemark() );

        return energyMeterPointDO.build();
    }

    @Override
    public EnergyMeterPointRespVO convert(EnergyMeterPointDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyMeterPointRespVO energyMeterPointRespVO = new EnergyMeterPointRespVO();

        energyMeterPointRespVO.setId( bean.getId() );
        energyMeterPointRespVO.setMeterId( bean.getMeterId() );
        energyMeterPointRespVO.setConfigId( bean.getConfigId() );
        energyMeterPointRespVO.setProductKey( bean.getProductKey() );
        energyMeterPointRespVO.setDeviceId( bean.getDeviceId() );
        energyMeterPointRespVO.setPropertyCode( bean.getPropertyCode() );
        energyMeterPointRespVO.setMetricCode( bean.getMetricCode() );
        energyMeterPointRespVO.setMetricName( bean.getMetricName() );
        energyMeterPointRespVO.setSourceUnit( bean.getSourceUnit() );
        energyMeterPointRespVO.setTargetUnit( bean.getTargetUnit() );
        energyMeterPointRespVO.setCoefficient( bean.getCoefficient() );
        energyMeterPointRespVO.setExpression( bean.getExpression() );
        energyMeterPointRespVO.setPointRole( bean.getPointRole() );
        energyMeterPointRespVO.setIsTotalizer( bean.getIsTotalizer() );
        energyMeterPointRespVO.setStatus( bean.getStatus() );
        energyMeterPointRespVO.setRemark( bean.getRemark() );
        energyMeterPointRespVO.setCreateTime( bean.getCreateTime() );

        return energyMeterPointRespVO;
    }

    @Override
    public List<EnergyMeterPointRespVO> convertList(List<EnergyMeterPointDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyMeterPointRespVO> list1 = new ArrayList<EnergyMeterPointRespVO>( list.size() );
        for ( EnergyMeterPointDO energyMeterPointDO : list ) {
            list1.add( convert( energyMeterPointDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyMeterPointRespVO> convertPage(PageResult<EnergyMeterPointDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyMeterPointRespVO> pageResult = new PageResult<EnergyMeterPointRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
