package cn.iocoder.yudao.module.nexiot.energy.convert.storage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.storage.EnergyStorageConfigDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyStorageConfigConvert {

    EnergyStorageConfigConvert INSTANCE = Mappers.getMapper(EnergyStorageConfigConvert.class);

    EnergyStorageConfigDO convert(EnergyStorageConfigSaveReqVO bean);

    EnergyStorageConfigRespVO convert(EnergyStorageConfigDO bean);

    List<EnergyStorageConfigRespVO> convertList(List<EnergyStorageConfigDO> list);

    PageResult<EnergyStorageConfigRespVO> convertPage(PageResult<EnergyStorageConfigDO> page);
}
