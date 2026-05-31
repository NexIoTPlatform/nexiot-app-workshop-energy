package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.carbon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.carbon.EnergyCarbonFactorDO;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyCarbonFactorMapper extends BaseMapperX<EnergyCarbonFactorDO> {

    default PageResult<EnergyCarbonFactorDO> selectPage(EnergyCarbonFactorPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyCarbonFactorDO>()
                .eqIfPresent(EnergyCarbonFactorDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyCarbonFactorDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyCarbonFactorDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyCarbonFactorDO::getEffectiveDate)
                .orderByDesc(EnergyCarbonFactorDO::getId));
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyCarbonFactorDO::getSiteId, siteId);
    }

    default EnergyCarbonFactorDO selectActiveBySiteIdAndEnergyTypeAndDate(Long siteId, String energyType,
                                                                          LocalDate statDate) {
        return selectOne(new LambdaQueryWrapperX<EnergyCarbonFactorDO>()
                .eq(EnergyCarbonFactorDO::getSiteId, siteId)
                .eq(EnergyCarbonFactorDO::getEnergyType, energyType)
                .eq(EnergyCarbonFactorDO::getStatus, 1)
                .le(EnergyCarbonFactorDO::getEffectiveDate, statDate)
                .orderByDesc(EnergyCarbonFactorDO::getEffectiveDate)
                .orderByDesc(EnergyCarbonFactorDO::getId)
                .last("LIMIT 1"));
    }

    default EnergyCarbonFactorDO selectActiveGlobal(String energyType, LocalDate statDate) {
        return selectOne(new LambdaQueryWrapperX<EnergyCarbonFactorDO>()
                .isNull(EnergyCarbonFactorDO::getSiteId)
                .eq(EnergyCarbonFactorDO::getEnergyType, energyType)
                .eq(EnergyCarbonFactorDO::getStatus, 1)
                .le(EnergyCarbonFactorDO::getEffectiveDate, statDate)
                .orderByDesc(EnergyCarbonFactorDO::getEffectiveDate)
                .orderByDesc(EnergyCarbonFactorDO::getId)
                .last("LIMIT 1"));
    }
}
