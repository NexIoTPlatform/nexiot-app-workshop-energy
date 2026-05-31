package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.item;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyItemMapper extends BaseMapperX<EnergyItemDO> {

    default List<EnergyItemDO> selectList(String energyType, String name, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyItemDO>()
                .eqIfPresent(EnergyItemDO::getEnergyType, energyType)
                .likeIfPresent(EnergyItemDO::getName, name)
                .eqIfPresent(EnergyItemDO::getStatus, status)
                .orderByAsc(EnergyItemDO::getSort)
                .orderByAsc(EnergyItemDO::getId));
    }

    default List<EnergyItemDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<EnergyItemDO>()
                .eq(EnergyItemDO::getParentId, parentId)
                .orderByAsc(EnergyItemDO::getSort)
                .orderByAsc(EnergyItemDO::getId));
    }

    default EnergyItemDO selectByCode(String code) {
        return selectOne(EnergyItemDO::getCode, code);
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(EnergyItemDO::getParentId, parentId);
    }
}
