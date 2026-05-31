package cn.iocoder.yudao.module.nexiot.energy.convert.storage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.storage.EnergyStorageConfigDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergyStorageConfigConvertImpl implements EnergyStorageConfigConvert {

    @Override
    public EnergyStorageConfigDO convert(EnergyStorageConfigSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyStorageConfigDO.EnergyStorageConfigDOBuilder energyStorageConfigDO = EnergyStorageConfigDO.builder();

        energyStorageConfigDO.id( bean.getId() );
        energyStorageConfigDO.siteId( bean.getSiteId() );
        energyStorageConfigDO.policyCode( bean.getPolicyCode() );
        energyStorageConfigDO.configJson( bean.getConfigJson() );
        energyStorageConfigDO.isDefault( bean.getIsDefault() );
        energyStorageConfigDO.status( bean.getStatus() );
        energyStorageConfigDO.remark( bean.getRemark() );

        return energyStorageConfigDO.build();
    }

    @Override
    public EnergyStorageConfigRespVO convert(EnergyStorageConfigDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergyStorageConfigRespVO energyStorageConfigRespVO = new EnergyStorageConfigRespVO();

        energyStorageConfigRespVO.setId( bean.getId() );
        energyStorageConfigRespVO.setSiteId( bean.getSiteId() );
        energyStorageConfigRespVO.setPolicyCode( bean.getPolicyCode() );
        energyStorageConfigRespVO.setConfigJson( bean.getConfigJson() );
        energyStorageConfigRespVO.setIsDefault( bean.getIsDefault() );
        energyStorageConfigRespVO.setStatus( bean.getStatus() );
        energyStorageConfigRespVO.setRemark( bean.getRemark() );
        energyStorageConfigRespVO.setCreateTime( bean.getCreateTime() );

        return energyStorageConfigRespVO;
    }

    @Override
    public List<EnergyStorageConfigRespVO> convertList(List<EnergyStorageConfigDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergyStorageConfigRespVO> list1 = new ArrayList<EnergyStorageConfigRespVO>( list.size() );
        for ( EnergyStorageConfigDO energyStorageConfigDO : list ) {
            list1.add( convert( energyStorageConfigDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergyStorageConfigRespVO> convertPage(PageResult<EnergyStorageConfigDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergyStorageConfigRespVO> pageResult = new PageResult<EnergyStorageConfigRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
