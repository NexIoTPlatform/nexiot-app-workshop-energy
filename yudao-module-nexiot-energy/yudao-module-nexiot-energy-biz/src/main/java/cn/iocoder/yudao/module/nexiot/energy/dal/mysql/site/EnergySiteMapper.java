package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySitePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergySiteMapper extends BaseMapperX<EnergySiteDO> {

    default PageResult<EnergySiteDO> selectPage(EnergySitePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergySiteDO>()
                .likeIfPresent(EnergySiteDO::getCode, reqVO.getCode())
                .likeIfPresent(EnergySiteDO::getName, reqVO.getName())
                .eqIfPresent(EnergySiteDO::getSiteType, reqVO.getSiteType())
                .eqIfPresent(EnergySiteDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergySiteDO::getId));
    }

    default List<EnergySiteDO> selectSimpleList(Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergySiteDO>()
                .eqIfPresent(EnergySiteDO::getStatus, status)
                .orderByAsc(EnergySiteDO::getName)
                .orderByDesc(EnergySiteDO::getId));
    }

    default EnergySiteDO selectByCode(String code) {
        return selectOne(EnergySiteDO::getCode, code);
    }
}
