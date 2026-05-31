package cn.iocoder.yudao.module.nexiot.energy.convert.space;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo.EnergySpaceSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergySpaceConvertImpl implements EnergySpaceConvert {

    @Override
    public EnergySpaceDO convert(EnergySpaceSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergySpaceDO.EnergySpaceDOBuilder energySpaceDO = EnergySpaceDO.builder();

        energySpaceDO.id( bean.getId() );
        energySpaceDO.siteId( bean.getSiteId() );
        energySpaceDO.parentId( bean.getParentId() );
        energySpaceDO.spaceType( bean.getSpaceType() );
        energySpaceDO.code( bean.getCode() );
        energySpaceDO.name( bean.getName() );
        energySpaceDO.sort( bean.getSort() );
        energySpaceDO.status( bean.getStatus() );
        energySpaceDO.remark( bean.getRemark() );

        return energySpaceDO.build();
    }

    @Override
    public EnergySpaceRespVO convert(EnergySpaceDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergySpaceRespVO energySpaceRespVO = new EnergySpaceRespVO();

        energySpaceRespVO.setId( bean.getId() );
        energySpaceRespVO.setSiteId( bean.getSiteId() );
        energySpaceRespVO.setParentId( bean.getParentId() );
        energySpaceRespVO.setSpaceType( bean.getSpaceType() );
        energySpaceRespVO.setCode( bean.getCode() );
        energySpaceRespVO.setName( bean.getName() );
        energySpaceRespVO.setPath( bean.getPath() );
        energySpaceRespVO.setSort( bean.getSort() );
        energySpaceRespVO.setStatus( bean.getStatus() );
        energySpaceRespVO.setRemark( bean.getRemark() );
        energySpaceRespVO.setCreateTime( bean.getCreateTime() );

        return energySpaceRespVO;
    }

    @Override
    public List<EnergySpaceRespVO> convertList(List<EnergySpaceDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergySpaceRespVO> list1 = new ArrayList<EnergySpaceRespVO>( list.size() );
        for ( EnergySpaceDO energySpaceDO : list ) {
            list1.add( convert( energySpaceDO ) );
        }

        return list1;
    }
}
