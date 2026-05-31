package cn.iocoder.yudao.module.nexiot.energy.convert.carbon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.carbon.EnergyCarbonFactorDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyCarbonFactorConvertImpl implements EnergyCarbonFactorConvert {

    @Override
    public EnergyCarbonFactorDO convert(EnergyCarbonFactorSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyCarbonFactorDO.EnergyCarbonFactorDOBuilder energyCarbonFactorDO = EnergyCarbonFactorDO.builder();

        energyCarbonFactorDO.id( bean.getId() );
        energyCarbonFactorDO.siteId( bean.getSiteId() );
        energyCarbonFactorDO.energyType( bean.getEnergyType() );
        energyCarbonFactorDO.factorValue( bean.getFactorValue() );
        energyCarbonFactorDO.factorUnit( bean.getFactorUnit() );
        energyCarbonFactorDO.effectiveDate( bean.getEffectiveDate() );
        energyCarbonFactorDO.status( bean.getStatus() );
        energyCarbonFactorDO.remark( bean.getRemark() );

        return energyCarbonFactorDO.build();
    }

    @Override
    public EnergyCarbonFactorRespVO convert(EnergyCarbonFactorDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyCarbonFactorRespVO energyCarbonFactorRespVO = new EnergyCarbonFactorRespVO();

        energyCarbonFactorRespVO.setId( bean.getId() );
        energyCarbonFactorRespVO.setSiteId( bean.getSiteId() );
        energyCarbonFactorRespVO.setEnergyType( bean.getEnergyType() );
        energyCarbonFactorRespVO.setFactorValue( bean.getFactorValue() );
        energyCarbonFactorRespVO.setFactorUnit( bean.getFactorUnit() );
        energyCarbonFactorRespVO.setEffectiveDate( bean.getEffectiveDate() );
        energyCarbonFactorRespVO.setStatus( bean.getStatus() );
        energyCarbonFactorRespVO.setRemark( bean.getRemark() );
        energyCarbonFactorRespVO.setCreateTime( bean.getCreateTime() );

        return energyCarbonFactorRespVO;
    }

    @Override
    public List<EnergyCarbonFactorRespVO> convertList(List<EnergyCarbonFactorDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyCarbonFactorRespVO> list1 = new ArrayList<EnergyCarbonFactorRespVO>( list.size() );
        for ( EnergyCarbonFactorDO energyCarbonFactorDO : list ) {
            list1.add( convert( energyCarbonFactorDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyCarbonFactorRespVO> convertPage(PageResult<EnergyCarbonFactorDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyCarbonFactorRespVO> pageResult = new PageResult<EnergyCarbonFactorRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
