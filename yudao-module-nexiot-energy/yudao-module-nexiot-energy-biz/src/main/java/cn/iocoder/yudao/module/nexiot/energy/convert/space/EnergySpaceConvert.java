package cn.iocoder.yudao.module.nexiot.energy.convert.space;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergySpaceConvert {

    EnergySpaceConvert INSTANCE = Mappers.getMapper(EnergySpaceConvert.class);

    EnergySpaceDO convert(EnergySpaceSaveReqVO bean);

    EnergySpaceRespVO convert(EnergySpaceDO bean);

    List<EnergySpaceRespVO> convertList(List<EnergySpaceDO> list);
}
