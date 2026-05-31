package cn.iocoder.yudao.module.nexiot.energy.job.aggregate;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 能源聚合重算 Job。
 */
@Component
public class NexiotEnergyAggregateJob implements JobHandler {

    @Resource
    private NexiotEnergyAggregateService aggregateService;

    @Override
    @TenantJob
    public String execute(String param) {
        param = ObjUtil.defaultIfBlank(param, "1");
        if (!NumberUtil.isInteger(param)) {
            throw new RuntimeException("能源聚合任务参数只能是正整数天数");
        }
        int days = Convert.toInt(param, 1);
        if (days < 1) {
            throw new RuntimeException("能源聚合任务参数只能是正整数天数");
        }
        NexiotEnergyAggregateService.AggregateRebuildResult result = aggregateService.rebuildRecentDays(days, null);
        return StrUtil.format("能源聚合重算:\n范围: {} ~ {}\n表计数: {}\n小时聚合: {}\n日聚合: {}",
                result.getStartDate(), result.getEndDate(), result.getMetersProcessed(),
                result.getHourRefreshCount(), result.getDayRefreshCount());
    }
}
