package cn.iocoder.yudao.module.nexiot.energy.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Nexiot Energy 模块错误码枚举。
 */
public interface ErrorCodeConstants {

    // ========== 站点 1-100-101-000 ==========
    ErrorCode ENERGY_SITE_NOT_EXISTS = new ErrorCode(1_100_101_000, "能源站点不存在");
    ErrorCode ENERGY_SITE_CODE_DUPLICATE = new ErrorCode(1_100_101_001, "能源站点编码已存在");
    ErrorCode ENERGY_SITE_HAS_SPACES = new ErrorCode(1_100_101_002, "站点下存在空间，无法删除");
    ErrorCode ENERGY_SITE_HAS_METERS = new ErrorCode(1_100_101_003, "站点下存在表计，无法删除");
    ErrorCode ENERGY_SITE_HAS_STORAGE_CONFIGS = new ErrorCode(1_100_101_004, "站点下存在存储配置，无法删除");
    ErrorCode ENERGY_SITE_HAS_TARIFF_POLICIES = new ErrorCode(1_100_101_005, "站点下存在费率策略，无法删除");
    ErrorCode ENERGY_SITE_HAS_CARBON_FACTORS = new ErrorCode(1_100_101_006, "站点下存在碳排系数，无法删除");
    ErrorCode ENERGY_SITE_HAS_TARIFF_PERIODS = new ErrorCode(1_100_101_007, "站点下存在峰平谷时段，无法删除");
    ErrorCode ENERGY_SITE_TIMEZONE_INVALID = new ErrorCode(1_100_101_008, "能源站点时区不合法");
    ErrorCode ENERGY_SITE_HAS_HOLIDAYS = new ErrorCode(1_100_101_010, "站点下存在节假日日历，无法删除");
    // ========== 空间 1-100-102-000 ==========
    ErrorCode ENERGY_SPACE_NOT_EXISTS = new ErrorCode(1_100_102_000, "能源空间不存在");
    ErrorCode ENERGY_SPACE_CODE_DUPLICATE = new ErrorCode(1_100_102_001, "同一站点下空间编码已存在");
    ErrorCode ENERGY_SPACE_PARENT_NOT_EXISTS = new ErrorCode(1_100_102_002, "父空间不存在");
    ErrorCode ENERGY_SPACE_PARENT_INVALID = new ErrorCode(1_100_102_003, "父空间不能是当前空间或其子空间");
    ErrorCode ENERGY_SPACE_SITE_MISMATCH = new ErrorCode(1_100_102_004, "父空间与当前空间不属于同一站点");
    ErrorCode ENERGY_SPACE_SITE_CHANGE_NOT_ALLOWED = new ErrorCode(1_100_102_005, "已创建空间不支持切换所属站点");
    ErrorCode ENERGY_SPACE_HAS_CHILDREN = new ErrorCode(1_100_102_006, "存在下级空间，无法删除");
    ErrorCode ENERGY_SPACE_HAS_METERS = new ErrorCode(1_100_102_007, "空间下存在表计，无法删除");
    ErrorCode ENERGY_SPACE_NAME_REQUIRED = new ErrorCode(1_100_102_008, "空间名称不能为空");

    // ========== 分项 1-100-103-000 ==========
    ErrorCode ENERGY_ITEM_NOT_EXISTS = new ErrorCode(1_100_103_000, "能源分项不存在");
    ErrorCode ENERGY_ITEM_CODE_DUPLICATE = new ErrorCode(1_100_103_001, "能源分项编码已存在");
    ErrorCode ENERGY_ITEM_PARENT_NOT_EXISTS = new ErrorCode(1_100_103_002, "父分项不存在");
    ErrorCode ENERGY_ITEM_PARENT_INVALID = new ErrorCode(1_100_103_003, "父分项不能是当前分项或其子分项");
    ErrorCode ENERGY_ITEM_PARENT_ENERGY_TYPE_MISMATCH = new ErrorCode(1_100_103_004, "父分项与当前分项的能源类型不一致");
    ErrorCode ENERGY_ITEM_HAS_CHILDREN = new ErrorCode(1_100_103_005, "存在下级分项，无法删除");
    ErrorCode ENERGY_ITEM_HAS_METERS = new ErrorCode(1_100_103_006, "分项下存在表计，无法删除");

    // ========== 表计 1-100-104-000 ==========
    ErrorCode ENERGY_METER_NOT_EXISTS = new ErrorCode(1_100_104_000, "能源表计不存在");
    ErrorCode ENERGY_METER_CODE_DUPLICATE = new ErrorCode(1_100_104_001, "同一站点下表计编码已存在");
    ErrorCode ENERGY_METER_SPACE_SITE_MISMATCH = new ErrorCode(1_100_104_002, "所属空间与站点不匹配");
    ErrorCode ENERGY_METER_HAS_POINTS = new ErrorCode(1_100_104_003, "表计下存在测点，无法删除");
    ErrorCode ENERGY_METER_PARENT_INVALID = new ErrorCode(1_100_104_004, "父表计不合法");
    ErrorCode ENERGY_METER_FORMULA_REQUIRED = new ErrorCode(1_100_104_005, "虚拟表必须配置公式表达式");
    ErrorCode ENERGY_METER_FORMULA_INVALID = new ErrorCode(1_100_104_006, "虚拟表公式表达式不合法");
    ErrorCode ENERGY_METER_FORMULA_SOURCE_INVALID = new ErrorCode(1_100_104_007, "虚拟表公式引用的表计不合法");
    ErrorCode ENERGY_METER_FORMULA_RANGE_INVALID = new ErrorCode(1_100_104_008, "虚拟表公式计算周期范围不合法");
    ErrorCode ENERGY_METER_TREND_RANGE_INVALID = new ErrorCode(1_100_104_009, "表计趋势范围不合法");
    ErrorCode ENERGY_METER_READING_POINT_INVALID = new ErrorCode(1_100_104_010, "表计累计量测点不合法");

    // ========== 测点 1-100-105-000 ==========
    ErrorCode ENERGY_METER_POINT_NOT_EXISTS = new ErrorCode(1_100_105_000, "能源测点不存在");
    ErrorCode ENERGY_METER_POINT_DEVICE_MAPPING_DUPLICATE = new ErrorCode(1_100_105_001, "设备属性映射已存在");
    ErrorCode ENERGY_METER_POINT_METRIC_CODE_DUPLICATE = new ErrorCode(1_100_105_002, "同一表计下指标编码已存在");

    // ========== 存储配置 1-100-106-000 ==========
    ErrorCode ENERGY_STORAGE_CONFIG_NOT_EXISTS = new ErrorCode(1_100_106_000, "能源存储配置不存在");

    // ========== 费率策略 1-100-107-000 ==========
    ErrorCode ENERGY_TARIFF_POLICY_NOT_EXISTS = new ErrorCode(1_100_107_000, "能源费率策略不存在");
    ErrorCode ENERGY_TARIFF_POLICY_TIME_RANGE_INVALID = new ErrorCode(1_100_107_001, "费率策略生效时间范围不合法");
    ErrorCode ENERGY_TARIFF_POLICY_PRICING_MODE_INVALID = new ErrorCode(1_100_107_002, "能源费率定价模式不合法");

    // ========== 碳排系数 1-100-108-000 ==========
    ErrorCode ENERGY_CARBON_FACTOR_NOT_EXISTS = new ErrorCode(1_100_108_000, "能源碳排系数不存在");

    // ========== 峰平谷时段 1-100-109-000 ==========
    ErrorCode ENERGY_TARIFF_PERIOD_NOT_EXISTS = new ErrorCode(1_100_109_000, "能源峰平谷时段不存在");
    ErrorCode ENERGY_TARIFF_PERIOD_TIME_RANGE_INVALID = new ErrorCode(1_100_109_001, "峰平谷时段范围不合法");
    ErrorCode ENERGY_TARIFF_PERIOD_EFFECTIVE_RANGE_INVALID = new ErrorCode(1_100_109_002, "峰平谷生效时间范围不合法");
    ErrorCode ENERGY_TARIFF_PERIOD_OVERLAP = new ErrorCode(1_100_109_003, "同一优先级下存在重叠的峰平谷时段");
    ErrorCode ENERGY_TARIFF_PERIOD_DAY_TYPE_INVALID = new ErrorCode(1_100_109_004, "峰平谷适用日类型不合法");
    ErrorCode ENERGY_TARIFF_PERIOD_SEASON_INVALID = new ErrorCode(1_100_109_005, "峰平谷季节月份范围不合法");

    // ========== 节假日日历 1-100-112-000 ==========
    ErrorCode ENERGY_HOLIDAY_NOT_EXISTS = new ErrorCode(1_100_112_000, "能源节假日日历不存在");
    ErrorCode ENERGY_HOLIDAY_DAY_TYPE_INVALID = new ErrorCode(1_100_112_001, "节假日日历类型不合法");
    ErrorCode ENERGY_HOLIDAY_DATE_DUPLICATE = new ErrorCode(1_100_112_002, "同一站点和日期的节假日日历已存在");

    // ========== 分摊规则 1-100-116-000 ==========
    ErrorCode ENERGY_ALLOCATION_RULE_NOT_EXISTS = new ErrorCode(1_100_116_000, "能源分摊规则不存在");
    ErrorCode ENERGY_ALLOCATION_RULE_CODE_DUPLICATE = new ErrorCode(1_100_116_001, "同一站点下分摊规则编码已存在");
    ErrorCode ENERGY_ALLOCATION_RULE_SOURCE_INVALID = new ErrorCode(1_100_116_002, "能源分摊来源不合法");
    ErrorCode ENERGY_ALLOCATION_RULE_METHOD_INVALID = new ErrorCode(1_100_116_003, "能源分摊方式不合法");
    ErrorCode ENERGY_ALLOCATION_RULE_TARGET_REQUIRED = new ErrorCode(1_100_116_004, "能源分摊目标不能为空");
    ErrorCode ENERGY_ALLOCATION_RULE_TARGET_INVALID = new ErrorCode(1_100_116_005, "能源分摊目标不合法");
    ErrorCode ENERGY_ALLOCATION_RULE_PERIOD_INVALID = new ErrorCode(1_100_116_006, "能源分摊周期范围不合法");

    // ========== 能源账单 1-100-117-000 ==========
    ErrorCode ENERGY_BILL_NOT_EXISTS = new ErrorCode(1_100_117_000, "能源账单不存在");
    ErrorCode ENERGY_BILL_CONFIRMED_NOT_REGENERATE = new ErrorCode(1_100_117_001, "已确认账单不允许重新生成");
    ErrorCode ENERGY_BILL_STATUS_INVALID = new ErrorCode(1_100_117_002, "当前账单状态不允许执行该操作");
    ErrorCode ENERGY_BILL_SOURCE_DATA_EMPTY = new ErrorCode(1_100_117_003, "当前月份没有可生成账单的能源数据");

    // ========== 用量主线 1-100-119-000 ==========
    ErrorCode ENERGY_USAGE_RANGE_INVALID = new ErrorCode(1_100_119_000, "能源用量查询范围不合法");
}
