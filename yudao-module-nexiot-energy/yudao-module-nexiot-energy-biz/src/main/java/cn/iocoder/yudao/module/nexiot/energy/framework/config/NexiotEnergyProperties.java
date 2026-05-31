package cn.iocoder.yudao.module.nexiot.energy.framework.config;

import cn.iocoder.yudao.module.nexiot.energy.enums.EnergyStoragePolicyEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Nexiot Energy 配置。
 *
 * <p>第一阶段先落统一存储路由与 MySQL 基线能力，后续再逐步补齐
 * InfluxDB / IoTDB / TimescaleDB / TDengine 的具体实现。
 */
@Data
@ConfigurationProperties(prefix = "yudao.nexiot.energy")
public class NexiotEnergyProperties {

    /**
     * 默认存储策略。
     */
    private String defaultStoragePolicy = EnergyStoragePolicyEnum.MYSQL.getCode();

    /**
     * 查询原始点位数据的默认条数限制。
     */
    private Integer queryDefaultLimit = 500;

    /**
     * 是否在使用其他时序库时双写 MySQL。
     */
    private Boolean doubleWriteMysql = Boolean.FALSE;

    private final InfluxDb influxdb = new InfluxDb();
    private final IoTDb iotdb = new IoTDb();
    private final TimescaleDb timescaledb = new TimescaleDb();
    private final Tdengine tdengine = new Tdengine();

    @Data
    public static class InfluxDb {
        private Boolean enabled = Boolean.FALSE;
        private String url = "http://127.0.0.1:8086";
        private String org = "nexiot";
        private String bucket = "nexiot_energy";
        private String token;
    }

    @Data
    public static class IoTDb {
        private Boolean enabled = Boolean.FALSE;
        private String host = "127.0.0.1";
        private Integer port = 6667;
        private String username = "root";
        private String password = "root";
        private String storageGroup = "root.nexiot_energy";
    }

    @Data
    public static class TimescaleDb {
        private Boolean enabled = Boolean.FALSE;
        private Boolean autoInit = Boolean.TRUE;
        private String chunkTimeInterval = "7 days";
    }

    @Data
    public static class Tdengine {
        private Boolean enabled = Boolean.FALSE;
        private String jdbcUrl;
        private String username = "root";
        private String password = "taosdata";
    }
}
