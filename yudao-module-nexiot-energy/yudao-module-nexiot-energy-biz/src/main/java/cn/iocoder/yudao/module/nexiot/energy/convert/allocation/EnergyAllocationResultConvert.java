package cn.iocoder.yudao.module.nexiot.energy.convert.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyAllocationResultConvert {

    EnergyAllocationResultConvert INSTANCE = Mappers.getMapper(EnergyAllocationResultConvert.class);

    EnergyAllocationResultRespVO convert(EnergyAllocationResultDO bean);

    List<EnergyAllocationResultRespVO> convertList(List<EnergyAllocationResultDO> list);

    PageResult<EnergyAllocationResultRespVO> convertPage(PageResult<EnergyAllocationResultDO> page);
}
