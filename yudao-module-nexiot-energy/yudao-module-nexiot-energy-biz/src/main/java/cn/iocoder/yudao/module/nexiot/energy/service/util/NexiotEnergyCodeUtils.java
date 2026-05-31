package cn.iocoder.yudao.module.nexiot.energy.service.util;

import cn.hutool.core.util.StrUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class NexiotEnergyCodeUtils {

    private static final int MAX_LENGTH = 64;
    private static final DateTimeFormatter SUFFIX_FORMATTER =
            DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");

    private NexiotEnergyCodeUtils() {
    }

    public static String ensureCode(String value, String prefix, Object... parts) {
        String current = normalize(value);
        if (StrUtil.isNotBlank(current)) {
            return current;
        }
        return buildAutoCode(prefix, parts);
    }

    public static String buildStableCode(String prefix, Object... parts) {
        String normalizedPrefix = StrUtil.blankToDefault(normalize(prefix), "ENERGY");
        String body = buildBody(parts);
        if (StrUtil.isBlank(body)) {
            return buildAutoCode(prefix, parts);
        }
        return StrUtil.sub(String.join("_", normalizedPrefix, body), 0, MAX_LENGTH);
    }

    public static String buildAutoCode(String prefix, Object... parts) {
        String normalizedPrefix = StrUtil.blankToDefault(normalize(prefix), "ENERGY");
        String body = buildBody(parts);
        String suffix = LocalDateTime.now().format(SUFFIX_FORMATTER);
        String value = StrUtil.isBlank(body)
                ? String.join("_", normalizedPrefix, suffix)
                : String.join("_", normalizedPrefix, body, suffix);
        return StrUtil.sub(value, 0, MAX_LENGTH);
    }

    private static String buildBody(Object... parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (Object part : parts) {
            String rawValue = String.valueOf(part == null ? "" : part).trim();
            String normalized = normalize(rawValue);
            if (StrUtil.isBlank(normalized) && StrUtil.isNotBlank(rawValue)) {
                normalized = "H" + Integer.toUnsignedString(rawValue.hashCode(), 36).toUpperCase();
            }
            if (StrUtil.isBlank(normalized)) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append('_');
            }
            builder.append(normalized);
        }
        return builder.toString();
    }

    private static String normalize(Object value) {
        return String.valueOf(value == null ? "" : value)
                .trim()
                .replaceAll("\\s+", "_")
                .replaceAll("[^0-9A-Za-z_-]", "")
                .replaceAll("_+", "_")
                .replaceAll("^_+|_+$", "")
                .toUpperCase();
    }
}
