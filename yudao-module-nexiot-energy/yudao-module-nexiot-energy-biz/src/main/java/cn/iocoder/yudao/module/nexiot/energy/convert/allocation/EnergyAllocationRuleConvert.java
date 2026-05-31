package cn.iocoder.yudao.module.nexiot.energy.convert.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationRuleDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyAllocationRuleConvert {

    EnergyAllocationRuleConvert INSTANCE = Mappers.getMapper(EnergyAllocationRuleConvert.class);

    EnergyAllocationRuleDO convert(EnergyAllocationRuleSaveReqVO bean);

    EnergyAllocationRuleRespVO convert(EnergyAllocationRuleDO bean);

    List<EnergyAllocationRuleRespVO> convertList(List<EnergyAllocationRuleDO> list);

    PageResult<EnergyAllocationRuleRespVO> convertPage(PageResult<EnergyAllocationRuleDO> page);
}
