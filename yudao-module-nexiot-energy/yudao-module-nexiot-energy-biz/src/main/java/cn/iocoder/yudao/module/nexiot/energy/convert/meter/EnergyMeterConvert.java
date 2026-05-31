package cn.iocoder.yudao.module.nexiot.energy.convert.meter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyMeterConvert {

    EnergyMeterConvert INSTANCE = Mappers.getMapper(EnergyMeterConvert.class);

    EnergyMeterDO convert(EnergyMeterSaveReqVO bean);

    EnergyMeterRespVO convert(EnergyMeterDO bean);

    List<EnergyMeterRespVO> convertList(List<EnergyMeterDO> list);

    PageResult<EnergyMeterRespVO> convertPage(PageResult<EnergyMeterDO> page);
}
