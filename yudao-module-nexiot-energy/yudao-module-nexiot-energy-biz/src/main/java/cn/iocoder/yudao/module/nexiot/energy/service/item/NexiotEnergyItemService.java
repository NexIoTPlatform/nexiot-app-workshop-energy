package cn.iocoder.yudao.module.nexiot.energy.service.item;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_HAS_CHILDREN;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_HAS_METERS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_PARENT_ENERGY_TYPE_MISMATCH;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_PARENT_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_PARENT_NOT_EXISTS;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.item.EnergyItemConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.item.EnergyItemMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyItemService {

    @Resource
    private EnergyItemMapper itemMapper;
    @Resource
    private EnergyMeterMapper meterMapper;

    public Long createItem(EnergyItemSaveReqVO createReqVO) {
        validateParent(createReqVO.getParentId(), createReqVO.getEnergyType(), null);
        createReqVO.setCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getCode(), "ITEM",
                createReqVO.getEnergyType(), createReqVO.getParentId(), createReqVO.getName()));
        validateItemCodeUnique(null, createReqVO.getCode());
        EnergyItemDO item = EnergyItemConvert.INSTANCE.convert(createReqVO);
        itemMapper.insert(item);
        return item.getId();
    }

    public void updateItem(EnergyItemSaveReqVO updateReqVO) {
        EnergyItemDO existItem = validateItemExists(updateReqVO.getId());
        validateParent(updateReqVO.getParentId(), updateReqVO.getEnergyType(), existItem);
        updateReqVO.setCode(StrUtil.blankToDefault(updateReqVO.getCode(), existItem.getCode()));
        validateItemCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        EnergyItemDO updateObj = EnergyItemConvert.INSTANCE.convert(updateReqVO);
        itemMapper.updateById(updateObj);
    }

    public void deleteItem(Long id) {
        validateItemExists(id);
        if (itemMapper.selectCountByParentId(id) > 0) {
            throw exception(ENERGY_ITEM_HAS_CHILDREN);
        }
        if (meterMapper.selectCountByItemId(id) > 0) {
            throw exception(ENERGY_ITEM_HAS_METERS);
        }
        itemMapper.deleteById(id);
    }

    public EnergyItemDO getItem(Long id) {
        return validateItemExists(id);
    }

    public List<EnergyItemDO> getItemList(String energyType, String name, Integer status) {
        return itemMapper.selectList(energyType, name, status);
    }

    public EnergyItemDO validateItemExists(Long id) {
        EnergyItemDO item = itemMapper.selectById(id);
        if (item == null) {
            throw exception(ENERGY_ITEM_NOT_EXISTS);
        }
        return item;
    }

    private void validateItemCodeUnique(Long id, String code) {
        EnergyItemDO item = itemMapper.selectByCode(code);
        if (item == null) {
            return;
        }
        if (id == null || !item.getId().equals(id)) {
            throw exception(ENERGY_ITEM_CODE_DUPLICATE);
        }
    }

    private void validateParent(Long parentId, String energyType, EnergyItemDO currentItem) {
        if (parentId == null || parentId.equals(0L)) {
            return;
        }
        EnergyItemDO parentItem = itemMapper.selectById(parentId);
        if (parentItem == null) {
            throw exception(ENERGY_ITEM_PARENT_NOT_EXISTS);
        }
        if (!parentItem.getEnergyType().equals(energyType)) {
            throw exception(ENERGY_ITEM_PARENT_ENERGY_TYPE_MISMATCH);
        }
        if (currentItem == null) {
            return;
        }
        if (currentItem.getId().equals(parentId) || isDescendant(parentId, currentItem.getId())) {
            throw exception(ENERGY_ITEM_PARENT_INVALID);
        }
    }

    private boolean isDescendant(Long parentId, Long currentId) {
        List<EnergyItemDO> children = itemMapper.selectListByParentId(currentId);
        for (EnergyItemDO child : children) {
            if (child.getId().equals(parentId) || isDescendant(parentId, child.getId())) {
                return true;
            }
        }
        return false;
    }
}
