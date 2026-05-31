package cn.iocoder.yudao.module.nexiot.energy.framework.web.config;

import cn.iocoder.yudao.framework.swagger.config.YudaoSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Nexiot Energy 模块 Web 配置。
 */
@Configuration(proxyBeanMethods = false)
public class NexiotEnergyWebConfiguration {

    @Bean
    public GroupedOpenApi nexiotEnergyGroupedOpenApi() {
        return YudaoSwaggerAutoConfiguration.buildGroupedOpenApi("nexiot-energy");
    }
}
