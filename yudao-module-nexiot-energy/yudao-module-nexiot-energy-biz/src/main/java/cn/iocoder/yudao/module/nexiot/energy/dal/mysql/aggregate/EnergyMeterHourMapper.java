package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterHourDO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EnergyMeterHourMapper extends BaseMapperX<EnergyMeterHourDO> {

    default EnergyMeterHourDO selectByMeterIdAndStatTime(Long meterId, LocalDateTime statTime) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterHourDO>()
                .eq(EnergyMeterHourDO::getMeterId, meterId)
                .eq(EnergyMeterHourDO::getStatTime, statTime));
    }

    default EnergyMeterHourDO selectLatestByMeterId(Long meterId) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterHourDO>()
                .eq(EnergyMeterHourDO::getMeterId, meterId)
                .orderByDesc(EnergyMeterHourDO::getStatTime)
                .orderByDesc(EnergyMeterHourDO::getId)
                .last("LIMIT 1"));
    }

    @Delete("""
            DELETE FROM nexiot_energy_meter_hour
            WHERE meter_id = #{meterId}
              AND stat_time = #{statTime}
            """)
    int deleteByMeterIdAndStatTime(@Param("meterId") Long meterId, @Param("statTime") LocalDateTime statTime);

    default List<EnergyMeterHourDO> selectListByMeterIdAndTimeRange(Long meterId, LocalDateTime startTime,
                                                                    LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterHourDO>()
                .eq(EnergyMeterHourDO::getMeterId, meterId)
                .ge(EnergyMeterHourDO::getStatTime, startTime)
                .lt(EnergyMeterHourDO::getStatTime, endTime)
                .orderByAsc(EnergyMeterHourDO::getStatTime));
    }

    default Long countWarnByMeterIdAndTimeRange(Long meterId, LocalDateTime startTime, LocalDateTime endTime) {
        return selectCount(new LambdaQueryWrapperX<EnergyMeterHourDO>()
                .eq(EnergyMeterHourDO::getMeterId, meterId)
                .geIfPresent(EnergyMeterHourDO::getStatTime, startTime)
                .ltIfPresent(EnergyMeterHourDO::getStatTime, endTime)
                .ne(EnergyMeterHourDO::getQualityStatus, 0));
    }
}
