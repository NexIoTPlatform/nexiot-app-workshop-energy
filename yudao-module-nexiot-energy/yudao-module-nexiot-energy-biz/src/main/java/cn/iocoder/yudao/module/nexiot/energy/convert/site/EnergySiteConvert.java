package cn.iocoder.yudao.module.nexiot.energy.convert.site;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EnergySiteConvert {

    EnergySiteConvert INSTANCE = Mappers.getMapper(EnergySiteConvert.class);

    EnergySiteDO convert(EnergySiteSaveReqVO bean);

    EnergySiteRespVO convert(EnergySiteDO bean);

    List<EnergySiteRespVO> convertList(List<EnergySiteDO> list);

    PageResult<EnergySiteRespVO> convertPage(PageResult<EnergySiteDO> page);
}
