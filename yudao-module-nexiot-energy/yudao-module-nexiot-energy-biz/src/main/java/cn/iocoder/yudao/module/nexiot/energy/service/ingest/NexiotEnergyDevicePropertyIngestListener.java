package cn.iocoder.yudao.module.nexiot.energy.service.ingest;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import cn.iocoder.yudao.module.nexiot.energy.service.storage.NexiotEnergyStorageConfigService;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.EnergyPointDataIngestService;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import cn.iocoder.yudao.module.nexiot.service.callback.model.NexiotDevicePropertyReportedEvent;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.expression.MapAccessor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 将 Nexiot 底座属性上报桥接为能源测点原始数据。
 */
@Component
@Slf4j
public class NexiotEnergyDevicePropertyIngestListener {

    private static final String SOURCE_TYPE = "nexiot-push";

    @Resource
    private EnergyMeterPointMapper meterPointMapper;
    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergySiteMapper siteMapper;
    @Resource
    private NexiotEnergyStorageConfigService storageConfigService;
    @Resource
    private EnergyPointDataIngestService pointDataIngestService;
    @Resource
    private NexiotEnergyAggregateService aggregateService;

    @EventListener
    public void onDevicePropertyReported(NexiotDevicePropertyReportedEvent event) {
        if (event == null || event.getTenantId() == null || StrUtil.isBlank(event.getProductKey())
                || StrUtil.isBlank(event.getDeviceId()) || event.getProperties() == null
                || event.getProperties().isEmpty()) {
            return;
        }
        TenantUtils.execute(event.getTenantId(), () -> handleEvent(event));
    }

    private void handleEvent(NexiotDevicePropertyReportedEvent event) {
        List<EnergyMeterPointDO> mappings = normalizeMappings(meterPointMapper.selectListByDeviceMappings(
                event.getConfigId(),
                event.getProductKey(),
                event.getDeviceId(),
                event.getProperties().keySet(),
                1));
        if (mappings.isEmpty()) {
            return;
        }

        List<Long> meterIds = mappings.stream()
                .map(EnergyMeterPointDO::getMeterId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, EnergyMeterDO> meterMap = meterIds.isEmpty() ? Map.of() : meterMapper.selectBatchIds(meterIds).stream()
                .collect(Collectors.toMap(EnergyMeterDO::getId, Function.identity(), (left, right) -> left));
        List<Long> siteIds = meterMap.values().stream()
                .map(EnergyMeterDO::getSiteId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, EnergySiteDO> siteMap = siteIds.isEmpty() ? Map.of() : siteMapper.selectBatchIds(siteIds).stream()
                .collect(Collectors.toMap(EnergySiteDO::getId, Function.identity(), (left, right) -> left));

        int successCount = 0;
        Map<Long, LocalDateTime> affectedSampleMap = new LinkedHashMap<>();
        for (EnergyMeterPointDO point : mappings) {
            EnergyMeterDO meter = meterMap.get(point.getMeterId());
            if (meter == null || meter.getStatus() == null || meter.getStatus() != 1) {
                continue;
            }
            SampleTimeResolution sampleTime = resolveSampleTime(event.getTime(), siteMap.get(meter.getSiteId()));
            Object rawPropertyValue = event.getProperties().get(point.getPropertyCode());
            BigDecimal rawValue = parseNumericValue(rawPropertyValue);
            if (rawValue == null) {
                log.debug("[onDevicePropertyReported] 能源测点值非数值，跳过入库, deviceId={}, propertyCode={}, raw={}",
                        event.getDeviceId(), point.getPropertyCode(), rawPropertyValue);
                continue;
            }
            try {
                pointDataIngestService.savePointData(EnergyPointDataSaveReq.builder()
                        .storagePolicy(storageConfigService.resolveStoragePolicy(meter.getSiteId()))
                        .tenantId(event.getTenantId())
                        .siteId(meter.getSiteId())
                        .meterId(point.getMeterId())
                        .pointId(point.getId())
                        .configId(event.getConfigId())
                        .productKey(event.getProductKey())
                        .deviceId(event.getDeviceId())
                        .propertyCode(point.getPropertyCode())
                        .metricCode(point.getMetricCode())
                        .sampleTime(sampleTime.getSampleTime())
                        .sampleTimeUtc(sampleTime.getSampleTimeUtc())
                        .utcOffsetMinutes(sampleTime.getUtcOffsetMinutes())
                        .rawValue(rawValue)
                        .normalizedValue(normalizeValue(rawValue, point, meter))
                        .qualityStatus(0)
                        .sourceType(SOURCE_TYPE)
                        .sourceTraceId(buildSourceTraceId(event, point))
                        .extraJson(buildExtraJson(event, point, meter, rawPropertyValue))
                        .build());
                successCount++;
                affectedSampleMap.put(meter.getId(), sampleTime.getSampleTime());
            } catch (Exception e) {
                log.error("[onDevicePropertyReported] 能源测点入库失败, tenantId={}, configId={}, productKey={}, " +
                                "deviceId={}, pointId={}",
                        event.getTenantId(), event.getConfigId(), event.getProductKey(),
                        event.getDeviceId(), point.getId(), e);
            }
        }

        affectedSampleMap.forEach(aggregateService::refreshBySample);

        if (successCount > 0) {
            log.debug("[onDevicePropertyReported] 能源测点入库完成, tenantId={}, deviceId={}, matchedPoints={}, saved={}",
                    event.getTenantId(), event.getDeviceId(), mappings.size(), successCount);
        }
    }

    private List<EnergyMeterPointDO> normalizeMappings(List<EnergyMeterPointDO> mappings) {
        if (mappings == null || mappings.isEmpty()) {
            return List.of();
        }
        Map<String, EnergyMeterPointDO> resolved = new LinkedHashMap<>();
        for (EnergyMeterPointDO mapping : mappings) {
            String key = mapping.getMeterId() + "#" + mapping.getMetricCode() + "#" + mapping.getPropertyCode();
            EnergyMeterPointDO existed = resolved.get(key);
            if (existed == null || (existed.getConfigId() == null && mapping.getConfigId() != null)) {
                resolved.put(key, mapping);
            }
        }
        return new ArrayList<>(resolved.values());
    }

    private BigDecimal normalizeValue(BigDecimal rawValue, EnergyMeterPointDO point, EnergyMeterDO meter) {
        BigDecimal pointCoefficient = point.getCoefficient() != null ? point.getCoefficient() : BigDecimal.ONE;
        BigDecimal meterMultiplier = meter.getMultiplier() != null ? meter.getMultiplier() : BigDecimal.ONE;
        BigDecimal coefficientValue = rawValue.multiply(pointCoefficient);
        BigDecimal expressionValue = evaluateExpression(
                point.getExpression(), rawValue, coefficientValue, pointCoefficient);
        return expressionValue.multiply(meterMultiplier);
    }

    private BigDecimal parseNumericValue(Object rawPropertyValue) {
        if (rawPropertyValue == null) {
            return null;
        }
        if (rawPropertyValue instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        if (rawPropertyValue instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        String rawText = String.valueOf(rawPropertyValue).trim();
        if (StrUtil.isBlank(rawText)) {
            return null;
        }
        try {
            return new BigDecimal(rawText);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private SampleTimeResolution resolveSampleTime(Long timestamp, EnergySiteDO site) {
        long value = timestamp != null ? timestamp : System.currentTimeMillis();
        ZoneId zoneId = resolveZoneId(site);
        ZonedDateTime zonedDateTime = Instant.ofEpochMilli(value).atZone(zoneId);
        LocalDateTime sampleTimeUtc = LocalDateTime.ofInstant(Instant.ofEpochMilli(value), ZoneOffset.UTC);
        return new SampleTimeResolution(
                zonedDateTime.toLocalDateTime(),
                sampleTimeUtc,
                zonedDateTime.getOffset().getTotalSeconds() / 60);
    }

    private ZoneId resolveZoneId(EnergySiteDO site) {
        if (site == null || StrUtil.isBlank(site.getTimezone())) {
            return ZoneId.systemDefault();
        }
        try {
            return ZoneId.of(site.getTimezone());
        } catch (Exception ex) {
            log.warn("[resolveZoneId] 站点时区非法，回退系统时区, siteId={}, timezone={}",
                    site.getId(), site.getTimezone());
            return ZoneId.systemDefault();
        }
    }

    private BigDecimal evaluateExpression(String expression, BigDecimal rawValue,
                                          BigDecimal coefficientValue, BigDecimal pointCoefficient) {
        if (StrUtil.isBlank(expression)) {
            return coefficientValue;
        }
        try {
            org.springframework.expression.ExpressionParser parser =
                    new org.springframework.expression.spel.standard.SpelExpressionParser();
            Map<String, Object> rootObject = new LinkedHashMap<>();
            rootObject.put("x", coefficientValue);
            rootObject.put("raw", rawValue);
            rootObject.put("coefficient", pointCoefficient);
            org.springframework.expression.spel.support.StandardEvaluationContext context =
                    new org.springframework.expression.spel.support.StandardEvaluationContext(rootObject);
            context.addPropertyAccessor(new MapAccessor());
            context.setVariable("x", coefficientValue);
            context.setVariable("raw", rawValue);
            context.setVariable("coefficient", pointCoefficient);
            context.setTypeLocator(typeName -> {
                throw new IllegalStateException("Type access is not allowed");
            });
            BigDecimal result = parser.parseExpression(expression).getValue(context, BigDecimal.class);
            return result != null ? result : coefficientValue;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid point expression: " + expression, ex);
        }
    }

    private String buildSourceTraceId(NexiotDevicePropertyReportedEvent event, EnergyMeterPointDO point) {
        return StrUtil.join(":",
                StrUtil.blankToDefault(String.valueOf(event.getConfigId()), "null"),
                event.getProductKey(),
                event.getDeviceId(),
                point.getPropertyCode(),
                StrUtil.blankToDefault(String.valueOf(event.getTime()), "0"),
                point.getId());
    }

    private String buildExtraJson(NexiotDevicePropertyReportedEvent event, EnergyMeterPointDO point,
                                  EnergyMeterDO meter, Object rawPropertyValue) {
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("configCode", event.getConfigCode());
        extra.put("deviceName", event.getDeviceName());
        extra.put("meterName", meter.getMeterName());
        extra.put("metricName", point.getMetricName());
        extra.put("sourceUnit", point.getSourceUnit());
        extra.put("targetUnit", point.getTargetUnit());
        extra.put("pointRole", point.getPointRole());
        extra.put("expression", point.getExpression());
        extra.put("isTotalizer", point.getIsTotalizer());
        extra.put("propertyRawValue", rawPropertyValue);
        return JSONUtil.toJsonStr(extra);
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    private static class SampleTimeResolution {

        private LocalDateTime sampleTime;
        private LocalDateTime sampleTimeUtc;
        private Integer utcOffsetMinutes;
    }
}
