package cn.iocoder.yudao.module.nexiot.energy.controller.admin.item;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.item.EnergyItemConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.item.NexiotEnergyItemService;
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

@Tag(name = "管理后台 - Nexiot Energy 分项")
@RestController
@RequestMapping("/nexiot-energy/item")
@Validated
public class NexiotEnergyItemController {

    @Resource
    private NexiotEnergyItemService itemService;

    @PostMapping("/create")
    @Operation(summary = "创建能源分项")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:item:create')")
    public CommonResult<Long> createItem(@Valid @RequestBody EnergyItemSaveReqVO createReqVO) {
        return success(itemService.createItem(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源分项")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:item:update')")
    public CommonResult<Boolean> updateItem(@Valid @RequestBody EnergyItemSaveReqVO updateReqVO) {
        itemService.updateItem(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源分项")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:item:delete')")
    public CommonResult<Boolean> deleteItem(@RequestParam("id") Long id) {
        itemService.deleteItem(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源分项")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:item:query')")
    public CommonResult<EnergyItemRespVO> getItem(@RequestParam("id") Long id) {
        return success(EnergyItemConvert.INSTANCE.convert(itemService.getItem(id)));
    }

    @GetMapping("/tree")
    @Operation(summary = "获取能源分项树")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:item:query')")
    public CommonResult<List<EnergyItemRespVO>> getItemTree(
            @RequestParam(value = "energyType", required = false) String energyType,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        List<EnergyItemRespVO> list =
                EnergyItemConvert.INSTANCE.convertList(itemService.getItemList(energyType, name, status));
        return success(buildTree(list));
    }

    private List<EnergyItemRespVO> buildTree(List<EnergyItemRespVO> list) {
        return list.stream()
                .filter(item -> item.getParentId().equals(0L))
                .peek(item -> item.setChildren(getChildren(item.getId(), list)))
                .sorted(Comparator.comparing(EnergyItemRespVO::getSort, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }

    private List<EnergyItemRespVO> getChildren(Long parentId, List<EnergyItemRespVO> allList) {
        return allList.stream()
                .filter(item -> item.getParentId().equals(parentId))
                .peek(item -> item.setChildren(getChildren(item.getId(), allList)))
                .sorted(Comparator.comparing(EnergyItemRespVO::getSort, Comparator.nullsLast(Integer::compareTo)))
                .toList();
    }
}
