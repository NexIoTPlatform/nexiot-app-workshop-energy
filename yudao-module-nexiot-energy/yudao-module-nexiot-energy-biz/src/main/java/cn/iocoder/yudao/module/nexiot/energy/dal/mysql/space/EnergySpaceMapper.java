package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergySpaceMapper extends BaseMapperX<EnergySpaceDO> {

    default List<EnergySpaceDO> selectList(Long siteId, String name, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceDO>()
                .eqIfPresent(EnergySpaceDO::getSiteId, siteId)
                .likeIfPresent(EnergySpaceDO::getName, name)
                .eqIfPresent(EnergySpaceDO::getStatus, status)
                .orderByAsc(EnergySpaceDO::getSort)
                .orderByAsc(EnergySpaceDO::getId));
    }

    default List<EnergySpaceDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceDO>()
                .eq(EnergySpaceDO::getParentId, parentId)
                .orderByAsc(EnergySpaceDO::getSort)
                .orderByAsc(EnergySpaceDO::getId));
    }

    default List<EnergySpaceDO> selectSubtreeList(Long siteId, String path) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceDO>()
                .eqIfPresent(EnergySpaceDO::getSiteId, siteId)
                .and(wrapper -> wrapper.eq(EnergySpaceDO::getPath, path)
                        .or()
                        .likeRight(EnergySpaceDO::getPath, path + "/"))
                .orderByAsc(EnergySpaceDO::getPath)
                .orderByAsc(EnergySpaceDO::getSort)
                .orderByAsc(EnergySpaceDO::getId));
    }

    default EnergySpaceDO selectBySiteIdAndCode(Long siteId, String code) {
        return selectOne(new LambdaQueryWrapperX<EnergySpaceDO>()
                .eq(EnergySpaceDO::getSiteId, siteId)
                .eq(EnergySpaceDO::getCode, code));
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(EnergySpaceDO::getParentId, parentId);
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergySpaceDO::getSiteId, siteId);
    }
}
