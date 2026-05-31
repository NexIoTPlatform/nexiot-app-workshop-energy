package cn.iocoder.yudao.module.nexiot.energy.controller.admin.site;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySitePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.site.EnergySiteConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 站点")
@RestController
@RequestMapping("/nexiot-energy/site")
@Validated
public class NexiotEnergySiteController {

    @Resource
    private NexiotEnergySiteService siteService;

    @PostMapping("/create")
    @Operation(summary = "创建能源站点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:create')")
    public CommonResult<Long> createSite(@Valid @RequestBody EnergySiteSaveReqVO createReqVO) {
        return success(siteService.createSite(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源站点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:update')")
    public CommonResult<Boolean> updateSite(@Valid @RequestBody EnergySiteSaveReqVO updateReqVO) {
        siteService.updateSite(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源站点")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:delete')")
    public CommonResult<Boolean> deleteSite(@RequestParam("id") Long id) {
        siteService.deleteSite(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源站点")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:query')")
    public CommonResult<EnergySiteRespVO> getSite(@RequestParam("id") Long id) {
        EnergySiteDO site = siteService.getSite(id);
        return success(EnergySiteConvert.INSTANCE.convert(site));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源站点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:query')")
    public CommonResult<PageResult<EnergySiteRespVO>> getSitePage(@Valid EnergySitePageReqVO pageReqVO) {
        return success(EnergySiteConvert.INSTANCE.convertPage(siteService.getSitePage(pageReqVO)));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取能源站点简单列表")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:site:query')")
    public CommonResult<List<EnergySiteRespVO>> getSiteSimpleList(
            @RequestParam(value = "status", required = false) Integer status) {
        return success(EnergySiteConvert.INSTANCE.convertList(siteService.getSiteSimpleList(status)));
    }
}
