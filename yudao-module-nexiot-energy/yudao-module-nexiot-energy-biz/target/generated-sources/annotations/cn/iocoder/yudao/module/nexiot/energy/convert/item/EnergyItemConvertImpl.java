package cn.iocoder.yudao.module.nexiot.energy.convert.item;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo.EnergyItemSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyItemConvertImpl implements EnergyItemConvert {

    @Override
    public EnergyItemDO convert(EnergyItemSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyItemDO.EnergyItemDOBuilder energyItemDO = EnergyItemDO.builder();

        energyItemDO.id( bean.getId() );
        energyItemDO.parentId( bean.getParentId() );
        energyItemDO.energyType( bean.getEnergyType() );
        energyItemDO.code( bean.getCode() );
        energyItemDO.name( bean.getName() );
        energyItemDO.sort( bean.getSort() );
        energyItemDO.status( bean.getStatus() );
        energyItemDO.remark( bean.getRemark() );

        return energyItemDO.build();
    }

    @Override
    public EnergyItemRespVO convert(EnergyItemDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyItemRespVO energyItemRespVO = new EnergyItemRespVO();

        energyItemRespVO.setId( bean.getId() );
        energyItemRespVO.setParentId( bean.getParentId() );
        energyItemRespVO.setEnergyType( bean.getEnergyType() );
        energyItemRespVO.setCode( bean.getCode() );
        energyItemRespVO.setName( bean.getName() );
        energyItemRespVO.setSort( bean.getSort() );
        energyItemRespVO.setStatus( bean.getStatus() );
        energyItemRespVO.setRemark( bean.getRemark() );
        energyItemRespVO.setCreateTime( bean.getCreateTime() );

        return energyItemRespVO;
    }

    @Override
    public List<EnergyItemRespVO> convertList(List<EnergyItemDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyItemRespVO> list1 = new ArrayList<EnergyItemRespVO>( list.size() );
        for ( EnergyItemDO energyItemDO : list ) {
            list1.add( convert( energyItemDO ) );
        }

        return list1;
    }
}
