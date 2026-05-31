package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillSettlementDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyBillSettlementMapper extends BaseMapperX<EnergyBillSettlementDO> {

    default EnergyBillSettlementDO selectByBillId(Long billId) {
        return selectOne(new LambdaQueryWrapperX<EnergyBillSettlementDO>()
                .eq(EnergyBillSettlementDO::getBillId, billId)
                .orderByDesc(EnergyBillSettlementDO::getId)
                .last("LIMIT 1"));
    }
}
