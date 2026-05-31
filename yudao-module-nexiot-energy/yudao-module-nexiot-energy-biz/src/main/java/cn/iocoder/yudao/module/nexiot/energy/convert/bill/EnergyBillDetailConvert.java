package cn.iocoder.yudao.module.nexiot.energy.convert.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDetailDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyBillDetailConvert {

    EnergyBillDetailConvert INSTANCE = Mappers.getMapper(EnergyBillDetailConvert.class);

    EnergyBillDetailRespVO convert(EnergyBillDetailDO bean);

    List<EnergyBillDetailRespVO> convertList(List<EnergyBillDetailDO> list);

    PageResult<EnergyBillDetailRespVO> convertPage(PageResult<EnergyBillDetailDO> page);
}
