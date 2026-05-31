package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.holiday;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.holiday.EnergyHolidayDO;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyHolidayMapper extends BaseMapperX<EnergyHolidayDO> {

    default PageResult<EnergyHolidayDO> selectPage(EnergyHolidayPageReqVO reqVO) {
        LambdaQueryWrapperX<EnergyHolidayDO> query = new LambdaQueryWrapperX<EnergyHolidayDO>()
                .eqIfPresent(EnergyHolidayDO::getDayType, reqVO.getDayType())
                .eqIfPresent(EnergyHolidayDO::getHolidayDate, reqVO.getHolidayDate())
                .geIfPresent(EnergyHolidayDO::getHolidayDate, reqVO.getStartDate())
                .leIfPresent(EnergyHolidayDO::getHolidayDate, reqVO.getEndDate())
                .eqIfPresent(EnergyHolidayDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyHolidayDO::getHolidayDate)
                .orderByDesc(EnergyHolidayDO::getSiteId)
                .orderByAsc(EnergyHolidayDO::getId);
        if (Boolean.TRUE.equals(reqVO.getGlobalOnly())) {
            query.isNull(EnergyHolidayDO::getSiteId);
        } else {
            query.eqIfPresent(EnergyHolidayDO::getSiteId, reqVO.getSiteId());
        }
        return selectPage(reqVO, query);
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyHolidayDO::getSiteId, siteId);
    }

    default List<EnergyHolidayDO> selectListBySiteIdAndDate(Long siteId, LocalDate holidayDate) {
        LambdaQueryWrapperX<EnergyHolidayDO> query = new LambdaQueryWrapperX<EnergyHolidayDO>()
                .eq(EnergyHolidayDO::getHolidayDate, holidayDate)
                .orderByAsc(EnergyHolidayDO::getId);
        if (siteId != null) {
            query.eq(EnergyHolidayDO::getSiteId, siteId);
        } else {
            query.isNull(EnergyHolidayDO::getSiteId);
        }
        return selectList(query);
    }

    default EnergyHolidayDO selectActiveBySiteIdAndDate(Long siteId, LocalDate holidayDate) {
        return selectList(new LambdaQueryWrapperX<EnergyHolidayDO>()
                .eq(EnergyHolidayDO::getSiteId, siteId)
                .eq(EnergyHolidayDO::getHolidayDate, holidayDate)
                .eq(EnergyHolidayDO::getStatus, 1)
                .orderByAsc(EnergyHolidayDO::getId)).stream().findFirst().orElse(null);
    }

    default EnergyHolidayDO selectActiveGlobalByDate(LocalDate holidayDate) {
        return selectList(new LambdaQueryWrapperX<EnergyHolidayDO>()
                .isNull(EnergyHolidayDO::getSiteId)
                .eq(EnergyHolidayDO::getHolidayDate, holidayDate)
                .eq(EnergyHolidayDO::getStatus, 1)
                .orderByAsc(EnergyHolidayDO::getId)).stream().findFirst().orElse(null);
    }
}
