package cn.iocoder.yudao.module.nexiot.energy.convert.tariffperiod;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod.EnergyTariffPeriodDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyTariffPeriodConvert {

    EnergyTariffPeriodConvert INSTANCE = Mappers.getMapper(EnergyTariffPeriodConvert.class);

    EnergyTariffPeriodDO convert(EnergyTariffPeriodSaveReqVO bean);

    EnergyTariffPeriodRespVO convert(EnergyTariffPeriodDO bean);

    List<EnergyTariffPeriodRespVO> convertList(List<EnergyTariffPeriodDO> list);

    PageResult<EnergyTariffPeriodRespVO> convertPage(PageResult<EnergyTariffPeriodDO> page);
}
