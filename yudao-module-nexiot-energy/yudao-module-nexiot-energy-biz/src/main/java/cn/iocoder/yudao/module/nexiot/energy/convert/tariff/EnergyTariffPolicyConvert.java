package cn.iocoder.yudao.module.nexiot.energy.convert.tariff;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyTariffPolicyConvert {

    EnergyTariffPolicyConvert INSTANCE = Mappers.getMapper(EnergyTariffPolicyConvert.class);

    EnergyTariffPolicyDO convert(EnergyTariffPolicySaveReqVO bean);

    EnergyTariffPolicyRespVO convert(EnergyTariffPolicyDO bean);

    List<EnergyTariffPolicyRespVO> convertList(List<EnergyTariffPolicyDO> list);

    PageResult<EnergyTariffPolicyRespVO> convertPage(PageResult<EnergyTariffPolicyDO> page);
}
