package cn.iocoder.yudao.module.nexiot.energy.convert.carbon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.carbon.EnergyCarbonFactorDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergyCarbonFactorConvert {

    EnergyCarbonFactorConvert INSTANCE = Mappers.getMapper(EnergyCarbonFactorConvert.class);

    EnergyCarbonFactorDO convert(EnergyCarbonFactorSaveReqVO bean);

    EnergyCarbonFactorRespVO convert(EnergyCarbonFactorDO bean);

    List<EnergyCarbonFactorRespVO> convertList(List<EnergyCarbonFactorDO> list);

    PageResult<EnergyCarbonFactorRespVO> convertPage(PageResult<EnergyCarbonFactorDO> page);
}
