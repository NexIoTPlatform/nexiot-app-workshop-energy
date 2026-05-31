package cn.iocoder.yudao.module.nexiot.energy.framework.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Nexiot Energy 模块配置。
 */
@Configuration
@EnableConfigurationProperties(NexiotEnergyProperties.class)
public class NexiotEnergyConfiguration {
}
