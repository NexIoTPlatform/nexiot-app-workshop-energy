package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDetailDO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyBillDetailMapper extends BaseMapperX<EnergyBillDetailDO> {

    default PageResult<EnergyBillDetailDO> selectPage(EnergyBillDetailPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyBillDetailDO>()
                .eq(EnergyBillDetailDO::getBillId, reqVO.getBillId())
                .eqIfPresent(EnergyBillDetailDO::getSpaceId, reqVO.getSpaceId())
                .eqIfPresent(EnergyBillDetailDO::getLineType, reqVO.getLineType())
                .orderByAsc(EnergyBillDetailDO::getSpaceId)
                .orderByAsc(EnergyBillDetailDO::getLineType)
                .orderByAsc(EnergyBillDetailDO::getId));
    }

    default List<EnergyBillDetailDO> selectListByBillId(Long billId) {
        return selectList(new LambdaQueryWrapperX<EnergyBillDetailDO>()
                .eq(EnergyBillDetailDO::getBillId, billId)
                .orderByAsc(EnergyBillDetailDO::getSpaceId)
                .orderByAsc(EnergyBillDetailDO::getLineType)
                .orderByAsc(EnergyBillDetailDO::getId));
    }

    default int deleteByBillId(Long billId) {
        return delete(new LambdaQueryWrapperX<EnergyBillDetailDO>()
                .eq(EnergyBillDetailDO::getBillId, billId));
    }
}
