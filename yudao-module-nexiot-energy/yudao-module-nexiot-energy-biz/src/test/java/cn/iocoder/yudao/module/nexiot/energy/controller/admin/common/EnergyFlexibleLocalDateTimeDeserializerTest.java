package cn.iocoder.yudao.module.nexiot.energy.controller.admin.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterReadingCorrectionReqVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class EnergyFlexibleLocalDateTimeDeserializerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void deserialize_whenSpaceSeparatedText_shouldParseLocalDateTime() throws Exception {
        EnergyMeterReadingCorrectionReqVO reqVO = read("{\"meterId\":1,\"readingValue\":12.34,"
                + "\"sampleTime\":\"2026-05-30 09:02:43\"}");

        assertEquals(LocalDateTime.of(2026, 5, 30, 9, 2, 43), reqVO.getSampleTime());
    }

    @Test
    void deserialize_whenEpochMillis_shouldKeepFrameworkTimestampCompatibility() throws Exception {
        long epochMillis = Instant.parse("2026-05-30T01:02:43Z").toEpochMilli();

        EnergyMeterReadingCorrectionReqVO reqVO = read("{\"meterId\":1,\"readingValue\":12.34,"
                + "\"sampleTime\":" + epochMillis + "}");

        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault()),
                reqVO.getSampleTime());
    }

    @Test
    void deserialize_whenIsoOffsetText_shouldParseByInstant() throws Exception {
        EnergyMeterReadingCorrectionReqVO reqVO = read("{\"meterId\":1,\"readingValue\":12.34,"
                + "\"sampleTime\":\"2026-05-30T01:02:43Z\"}");

        assertEquals(LocalDateTime.ofInstant(Instant.parse("2026-05-30T01:02:43Z"), ZoneId.systemDefault()),
                reqVO.getSampleTime());
    }

    private EnergyMeterReadingCorrectionReqVO read(String json) throws Exception {
        return objectMapper.readValue(json, EnergyMeterReadingCorrectionReqVO.class);
    }
}
