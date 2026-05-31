package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDO;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyBillMapper extends BaseMapperX<EnergyBillDO> {

    default PageResult<EnergyBillDO> selectPage(EnergyBillPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyBillDO>()
                .eqIfPresent(EnergyBillDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyBillDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyBillDO::getBillStatus, reqVO.getBillStatus())
                .betweenIfPresent(EnergyBillDO::getBillMonth, reqVO.getBillMonth())
                .orderByDesc(EnergyBillDO::getBillMonth)
                .orderByDesc(EnergyBillDO::getId));
    }

    default EnergyBillDO selectBySiteIdAndEnergyTypeAndBillMonth(Long siteId, String energyType, LocalDate billMonth) {
        return selectOne(new LambdaQueryWrapperX<EnergyBillDO>()
                .eq(EnergyBillDO::getSiteId, siteId)
                .eq(EnergyBillDO::getEnergyType, energyType)
                .eq(EnergyBillDO::getBillMonth, billMonth));
    }
}
