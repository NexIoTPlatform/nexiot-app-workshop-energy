package cn.iocoder.yudao.module.nexiot.energy.service.holiday;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_HOLIDAY_DATE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_HOLIDAY_DAY_TYPE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_HOLIDAY_NOT_EXISTS;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidaySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayTemplateImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.holiday.EnergyHolidayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.holiday.EnergyHolidayMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod.NexiotEnergyTariffPeriodService;
import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyHolidayService {

    private static final int ENABLED_STATUS = 1;
    private static final String CHINA_2026_SOURCE_NAME = "国务院办公厅2026年部分节假日安排";
    private static final String USER_TEMPLATE_SOURCE_NAME = "用户导入模板";
    private static final List<HolidayTemplateItem> CHINA_2026_HOLIDAY_TEMPLATE = buildChina2026HolidayTemplate();

    @Resource
    private EnergyHolidayMapper holidayMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createHoliday(EnergyHolidaySaveReqVO createReqVO) {
        validateSite(createReqVO.getSiteId());
        validateDayType(createReqVO.getDayType());
        validateDuplicate(null, createReqVO.getSiteId(), createReqVO.getHolidayDate());
        EnergyHolidayDO holiday = toDO(createReqVO);
        holidayMapper.insert(holiday);
        return holiday.getId();
    }

    public EnergyHolidayImportRespVO importChinaHolidayTemplate(EnergyHolidayImportReqVO importReqVO) {
        validateSite(importReqVO.getSiteId());

        List<HolidayTemplateItem> templateRows = getChinaHolidayTemplate(importReqVO.getYear());
        return importTemplateRows(importReqVO.getSiteId(), importReqVO.getYear(), CHINA_2026_SOURCE_NAME,
                importReqVO.getOverwrite(), templateRows);
    }

    public EnergyHolidayImportRespVO importHolidayTemplate(EnergyHolidayTemplateImportReqVO importReqVO) {
        validateSite(importReqVO.getSiteId());
        List<HolidayTemplateItem> templateRows = importReqVO.getRows().stream()
                .map(row -> {
                    validateDayType(row.getDayType());
                    return new HolidayTemplateItem(
                            row.getHolidayDate(), row.getDayType(), row.getHolidayName(), row.getRemark());
                })
                .toList();
        return importTemplateRows(importReqVO.getSiteId(), importReqVO.getYear(), USER_TEMPLATE_SOURCE_NAME,
                importReqVO.getOverwrite(), templateRows);
    }

    private EnergyHolidayImportRespVO importTemplateRows(Long siteId, Integer year, String sourceName,
                                                         Boolean overwrite, List<HolidayTemplateItem> templateRows) {
        EnergyHolidayImportRespVO respVO = new EnergyHolidayImportRespVO();
        respVO.setSiteId(siteId);
        respVO.setYear(year);
        respVO.setSourceName(templateRows.isEmpty() ? null : sourceName);
        respVO.setTotalCount(templateRows.size());
        respVO.setCreatedCount(0);
        respVO.setUpdatedCount(0);
        respVO.setSkippedCount(0);
        if (templateRows.isEmpty()) {
            return respVO;
        }

        boolean overwriteEnabled = Boolean.TRUE.equals(overwrite);
        for (HolidayTemplateItem item : templateRows) {
            List<EnergyHolidayDO> existedList = holidayMapper.selectListBySiteIdAndDate(siteId, item.getDate());
            EnergyHolidayDO existed = existedList.isEmpty() ? null : existedList.get(0);
            if (existed == null) {
                holidayMapper.insert(toDO(siteId, item, sourceName));
                respVO.setCreatedCount(respVO.getCreatedCount() + 1);
                continue;
            }
            if (!overwriteEnabled) {
                respVO.setSkippedCount(respVO.getSkippedCount() + 1);
                continue;
            }
            EnergyHolidayDO updateObj = toDO(siteId, item, sourceName);
            updateObj.setId(existed.getId());
            holidayMapper.updateById(updateObj);
            respVO.setUpdatedCount(respVO.getUpdatedCount() + 1);
        }
        return respVO;
    }

    public void updateHoliday(EnergyHolidaySaveReqVO updateReqVO) {
        EnergyHolidayDO existed = validateHolidayExists(updateReqVO.getId());
        validateSite(updateReqVO.getSiteId());
        validateDayType(updateReqVO.getDayType());
        validateDuplicate(existed.getId(), updateReqVO.getSiteId(), updateReqVO.getHolidayDate());
        EnergyHolidayDO updateObj = toDO(updateReqVO);
        updateObj.setId(existed.getId());
        holidayMapper.updateById(updateObj);
    }

    public void deleteHoliday(Long id) {
        validateHolidayExists(id);
        holidayMapper.deleteById(id);
    }

    public EnergyHolidayRespVO getHoliday(Long id) {
        return toRespVO(validateHolidayExists(id));
    }

    public PageResult<EnergyHolidayRespVO> getHolidayPage(EnergyHolidayPageReqVO pageReqVO) {
        PageResult<EnergyHolidayDO> page = holidayMapper.selectPage(pageReqVO);
        return new PageResult<>(page.getList().stream().map(this::toRespVO).toList(), page.getTotal());
    }

    public String resolveDayType(Long siteId, LocalDate holidayDate) {
        if (holidayDate == null) {
            return null;
        }
        if (siteId != null) {
            EnergyHolidayDO siteHoliday = holidayMapper.selectActiveBySiteIdAndDate(siteId, holidayDate);
            if (siteHoliday != null) {
                return siteHoliday.getDayType();
            }
        }
        EnergyHolidayDO globalHoliday = holidayMapper.selectActiveGlobalByDate(holidayDate);
        if (globalHoliday != null) {
            return globalHoliday.getDayType();
        }
        return holidayDate.getDayOfWeek().getValue() >= 6
                ? NexiotEnergyTariffPeriodService.DAY_TYPE_WEEKEND
                : NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY;
    }

    public EnergyHolidayDO validateHolidayExists(Long id) {
        EnergyHolidayDO holiday = holidayMapper.selectById(id);
        if (holiday == null) {
            throw exception(ENERGY_HOLIDAY_NOT_EXISTS);
        }
        return holiday;
    }

    private void validateSite(Long siteId) {
        if (siteId != null) {
            siteService.validateSiteExists(siteId);
        }
    }

    private void validateDayType(String dayType) {
        if (!NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY.equals(dayType)
                && !NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY.equals(dayType)) {
            throw exception(ENERGY_HOLIDAY_DAY_TYPE_INVALID);
        }
    }

    private void validateDuplicate(Long currentId, Long siteId, LocalDate holidayDate) {
        List<EnergyHolidayDO> existedList = holidayMapper.selectListBySiteIdAndDate(siteId, holidayDate);
        for (EnergyHolidayDO existed : existedList) {
            if (currentId == null || !Objects.equals(currentId, existed.getId())) {
                throw exception(ENERGY_HOLIDAY_DATE_DUPLICATE);
            }
        }
    }

    private EnergyHolidayDO toDO(EnergyHolidaySaveReqVO reqVO) {
        return EnergyHolidayDO.builder()
                .siteId(reqVO.getSiteId())
                .holidayDate(reqVO.getHolidayDate())
                .dayType(reqVO.getDayType())
                .holidayName(reqVO.getHolidayName())
                .status(reqVO.getStatus())
                .remark(reqVO.getRemark())
                .build();
    }

    private EnergyHolidayDO toDO(Long siteId, HolidayTemplateItem item, String sourceName) {
        return EnergyHolidayDO.builder()
                .siteId(siteId)
                .holidayDate(item.getDate())
                .dayType(item.getDayType())
                .holidayName(item.getName())
                .status(ENABLED_STATUS)
                .remark(item.getRemark() == null || item.getRemark().isBlank() ? sourceName : item.getRemark())
                .build();
    }

    private EnergyHolidayRespVO toRespVO(EnergyHolidayDO holiday) {
        EnergyHolidayRespVO vo = new EnergyHolidayRespVO();
        vo.setId(holiday.getId());
        vo.setSiteId(holiday.getSiteId());
        vo.setHolidayDate(holiday.getHolidayDate());
        vo.setDayType(holiday.getDayType());
        vo.setHolidayName(holiday.getHolidayName());
        vo.setStatus(holiday.getStatus());
        vo.setRemark(holiday.getRemark());
        vo.setCreateTime(holiday.getCreateTime());
        return vo;
    }

    private static List<HolidayTemplateItem> getChinaHolidayTemplate(Integer year) {
        if (Objects.equals(year, 2026)) {
            return CHINA_2026_HOLIDAY_TEMPLATE;
        }
        return List.of();
    }

    private static List<HolidayTemplateItem> buildChina2026HolidayTemplate() {
        List<HolidayTemplateItem> rows = new ArrayList<>();
        addHolidayRange(rows, "元旦", 2026, 1, 1, 3);
        addWorkday(rows, "元旦补班", 2026, 1, 4);
        addHolidayRange(rows, "春节", 2026, 2, 15, 9);
        addWorkday(rows, "春节补班", 2026, 2, 14);
        addWorkday(rows, "春节补班", 2026, 2, 28);
        addHolidayRange(rows, "清明节", 2026, 4, 4, 3);
        addHolidayRange(rows, "劳动节", 2026, 5, 1, 5);
        addWorkday(rows, "劳动节补班", 2026, 5, 9);
        addHolidayRange(rows, "端午节", 2026, 6, 19, 3);
        addHolidayRange(rows, "中秋节", 2026, 9, 25, 3);
        addHolidayRange(rows, "国庆节", 2026, 10, 1, 7);
        addWorkday(rows, "国庆节补班", 2026, 9, 20);
        addWorkday(rows, "国庆节补班", 2026, 10, 10);
        return List.copyOf(rows);
    }

    private static void addHolidayRange(List<HolidayTemplateItem> rows, String name,
                                        int year, int month, int day, int days) {
        LocalDate startDate = LocalDate.of(year, month, day);
        for (int index = 0; index < days; index++) {
            rows.add(new HolidayTemplateItem(
                    startDate.plusDays(index), NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY, name, null));
        }
    }

    private static void addWorkday(List<HolidayTemplateItem> rows, String name, int year, int month, int day) {
        rows.add(new HolidayTemplateItem(
                LocalDate.of(year, month, day), NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY, name, null));
    }

    @Data
    @AllArgsConstructor
    private static class HolidayTemplateItem {

        private LocalDate date;
        private String dayType;
        private String name;
        private String remark;
    }
}
