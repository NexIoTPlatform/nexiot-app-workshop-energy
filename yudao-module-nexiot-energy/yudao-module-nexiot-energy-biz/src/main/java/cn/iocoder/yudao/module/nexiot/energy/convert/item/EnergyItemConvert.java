package cn.iocoder.yudao.module.nexiot.energy.convert.item;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyItemConvert {

    EnergyItemConvert INSTANCE = Mappers.getMapper(EnergyItemConvert.class);

    EnergyItemDO convert(EnergyItemSaveReqVO bean);

    EnergyItemRespVO convert(EnergyItemDO bean);

    List<EnergyItemRespVO> convertList(List<EnergyItemDO> list);
}
