package cn.iocoder.yudao.module.nexiot.energy.controller.admin.space;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.space.EnergySpaceConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.space.NexiotEnergySpaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Comparator;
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

@Tag(name = "管理后台 - Nexiot Energy 空间")
@RestController
@RequestMapping("/nexiot-energy/space")
@Validated
public class NexiotEnergySpaceController {

    @Resource
    private NexiotEnergySpaceService spaceService;

    @PostMapping("/create")
    @Operation(summary = "创建能源空间")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:space:create')")
    public CommonResult<Long> createSpace(@Valid @RequestBody EnergySpaceSaveReqVO createReqVO) {
        return success(spaceService.createSpace(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源空间")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:space:update')")
    public CommonResult<Boolean> updateSpace(@Valid @RequestBody EnergySpaceSaveReqVO updateReqVO) {
        spaceService.updateSpace(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源空间")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:space:delete')")
    public CommonResult<Boolean> deleteSpace(@RequestParam("id") Long id) {
        spaceService.deleteSpace(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源空间")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:space:query')")
    public CommonResult<EnergySpaceRespVO> getSpace(@RequestParam("id") Long id) {
        return success(EnergySpaceConvert.INSTANCE.convert(spaceService.getSpace(id)));
    }

    @GetMapping("/tree")
    @Operation(summary = "获取能源空间树")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:space:query')")
    public CommonResult<List<EnergySpaceRespVO>> getSpaceTree(
            @RequestParam(value = "siteId", required = false) Long siteId,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        List<EnergySpaceRespVO> list =
                EnergySpaceConvert.INSTANCE.convertList(spaceService.getSpaceList(siteId, name, status));
        return success(buildTree(list));
    }

    private List<EnergySpaceRespVO> buildTree(List<EnergySpaceRespVO> list) {
        return list.stream()
                .filter(item -> item.getParentId().equals(0L))
                .peek(item -> item.setChildren(getChildren(item.getId(), list)))
                .sorted(Comparator.comparing(EnergySpaceRespVO::getSort, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }

    private List<EnergySpaceRespVO> getChildren(Long parentId, List<EnergySpaceRespVO> allList) {
        return allList.stream()
                .filter(item -> item.getParentId().equals(parentId))
                .peek(item -> item.setChildren(getChildren(item.getId(), allList)))
                .sorted(Comparator.comparing(EnergySpaceRespVO::getSort, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }
}
