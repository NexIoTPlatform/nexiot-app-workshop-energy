package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.storage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.storage.EnergyStorageConfigDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyStorageConfigMapper extends BaseMapperX<EnergyStorageConfigDO> {

    default PageResult<EnergyStorageConfigDO> selectPage(EnergyStorageConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyStorageConfigDO>()
                .eqIfPresent(EnergyStorageConfigDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyStorageConfigDO::getPolicyCode, reqVO.getPolicyCode())
                .eqIfPresent(EnergyStorageConfigDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyStorageConfigDO::getIsDefault)
                .orderByDesc(EnergyStorageConfigDO::getId));
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyStorageConfigDO::getSiteId, siteId);
    }

    default List<EnergyStorageConfigDO> selectListBySiteId(Long siteId) {
        return selectList(new LambdaQueryWrapperX<EnergyStorageConfigDO>()
                .eqIfPresent(EnergyStorageConfigDO::getSiteId, siteId)
                .orderByDesc(EnergyStorageConfigDO::getIsDefault)
                .orderByDesc(EnergyStorageConfigDO::getId));
    }

    default EnergyStorageConfigDO selectDefaultBySiteId(Long siteId) {
        LambdaQueryWrapperX<EnergyStorageConfigDO> queryWrapper = new LambdaQueryWrapperX<EnergyStorageConfigDO>()
                .eq(EnergyStorageConfigDO::getIsDefault, true)
                .eq(EnergyStorageConfigDO::getStatus, 1)
                .orderByDesc(EnergyStorageConfigDO::getId)
                .last("LIMIT 1");
        if (siteId == null) {
            queryWrapper.isNull(EnergyStorageConfigDO::getSiteId);
        } else {
            queryWrapper.eq(EnergyStorageConfigDO::getSiteId, siteId);
        }
        return selectOne(queryWrapper);
    }

    default void clearDefaultBySiteId(Long siteId) {
        LambdaUpdateWrapper<EnergyStorageConfigDO> wrapper = new LambdaUpdateWrapper<EnergyStorageConfigDO>()
                .eq(EnergyStorageConfigDO::getIsDefault, true)
                .set(EnergyStorageConfigDO::getIsDefault, false);
        if (siteId == null) {
            wrapper.isNull(EnergyStorageConfigDO::getSiteId);
        } else {
            wrapper.eq(EnergyStorageConfigDO::getSiteId, siteId);
        }
        update(null, wrapper);
    }

    @Select("""
            SELECT policy_code AS policyCode, COUNT(*) AS totalCount
            FROM nexiot_energy_storage_config
            WHERE deleted = b'0'
            GROUP BY policy_code
            ORDER BY totalCount DESC
            """)
    List<StoragePolicyStatDTO> selectPolicyStats();

    @Data
    class StoragePolicyStatDTO {

        private String policyCode;

        private Long totalCount;
    }
}
