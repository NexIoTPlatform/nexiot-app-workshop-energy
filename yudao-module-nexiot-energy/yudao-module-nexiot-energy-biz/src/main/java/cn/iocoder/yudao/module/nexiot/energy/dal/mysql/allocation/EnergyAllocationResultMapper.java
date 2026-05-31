package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyAllocationResultMapper extends BaseMapperX<EnergyAllocationResultDO> {

    default PageResult<EnergyAllocationResultDO> selectPage(EnergyAllocationResultPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyAllocationResultDO>()
                .eqIfPresent(EnergyAllocationResultDO::getRuleId, reqVO.getRuleId())
                .eqIfPresent(EnergyAllocationResultDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyAllocationResultDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyAllocationResultDO::getTargetSpaceId, reqVO.getTargetSpaceId())
                .betweenIfPresent(EnergyAllocationResultDO::getPeriodDate, reqVO.getPeriodDate())
                .orderByDesc(EnergyAllocationResultDO::getPeriodDate)
                .orderByAsc(EnergyAllocationResultDO::getTargetSpaceId)
                .orderByDesc(EnergyAllocationResultDO::getId));
    }

    default int deleteByRuleIdAndPeriodRange(Long ruleId, LocalDate startDate, LocalDate endDate) {
        return delete(new LambdaQueryWrapperX<EnergyAllocationResultDO>()
                .eq(EnergyAllocationResultDO::getRuleId, ruleId)
                .ge(EnergyAllocationResultDO::getPeriodDate, startDate)
                .le(EnergyAllocationResultDO::getPeriodDate, endDate));
    }

    default List<EnergyAllocationResultDO> selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
            Long siteId, String energyType, String statGranularity, LocalDate periodDate) {
        return selectList(new LambdaQueryWrapperX<EnergyAllocationResultDO>()
                .eq(EnergyAllocationResultDO::getSiteId, siteId)
                .eq(EnergyAllocationResultDO::getEnergyType, energyType)
                .eq(EnergyAllocationResultDO::getStatGranularity, statGranularity)
                .eq(EnergyAllocationResultDO::getPeriodDate, periodDate)
                .orderByAsc(EnergyAllocationResultDO::getTargetSpaceId)
                .orderByAsc(EnergyAllocationResultDO::getId));
    }
}
