package cn.iocoder.yudao.module.nexiot.energy.convert.meterpoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyMeterPointConvert {

    EnergyMeterPointConvert INSTANCE = Mappers.getMapper(EnergyMeterPointConvert.class);

    EnergyMeterPointDO convert(EnergyMeterPointSaveReqVO bean);

    EnergyMeterPointRespVO convert(EnergyMeterPointDO bean);

    List<EnergyMeterPointRespVO> convertList(List<EnergyMeterPointDO> list);

    PageResult<EnergyMeterPointRespVO> convertPage(PageResult<EnergyMeterPointDO> page);
}
