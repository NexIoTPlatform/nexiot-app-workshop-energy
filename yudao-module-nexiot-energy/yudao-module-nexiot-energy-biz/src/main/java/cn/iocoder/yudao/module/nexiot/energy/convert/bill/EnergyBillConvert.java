package cn.iocoder.yudao.module.nexiot.energy.convert.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyBillConvert {

    EnergyBillConvert INSTANCE = Mappers.getMapper(EnergyBillConvert.class);

    EnergyBillRespVO convert(EnergyBillDO bean);

    List<EnergyBillRespVO> convertList(List<EnergyBillDO> list);

    PageResult<EnergyBillRespVO> convertPage(PageResult<EnergyBillDO> page);
}
