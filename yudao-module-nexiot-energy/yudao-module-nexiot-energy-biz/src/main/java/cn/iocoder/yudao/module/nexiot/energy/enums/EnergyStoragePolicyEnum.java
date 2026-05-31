package cn.iocoder.yudao.module.nexiot.energy.enums;

import java.util.Arrays;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 能源时序存储策略枚举。
 */
@Getter
@AllArgsConstructor
public enum EnergyStoragePolicyEnum {

    NONE("none", "不存储"),
    MYSQL("mysql", "MySQL"),
    INFLUXDB("influxdb", "InfluxDB"),
    IOTDB("iotdb", "IoTDB"),
    TIMESCALEDB("timescaledb", "TimescaleDB"),
    TDENGINE("tdengine", "TDengine");

    private final String code;
    private final String description;

    public static String normalize(String code) {
        return code == null ? null : code.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean contains(String code) {
        String normalized = normalize(code);
        return Arrays.stream(values()).anyMatch(item -> item.code.equals(normalized));
    }
}
