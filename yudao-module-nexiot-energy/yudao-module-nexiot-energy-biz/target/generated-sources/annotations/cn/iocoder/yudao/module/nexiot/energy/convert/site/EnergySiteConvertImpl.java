package cn.iocoder.yudao.module.nexiot.energy.convert.site;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo.EnergySiteSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-31T09:08:50+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Homebrew)"
)
public class EnergySiteConvertImpl implements EnergySiteConvert {

    @Override
    public EnergySiteDO convert(EnergySiteSaveReqVO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergySiteDO.EnergySiteDOBuilder energySiteDO = EnergySiteDO.builder();

        energySiteDO.id( bean.getId() );
        energySiteDO.code( bean.getCode() );
        energySiteDO.name( bean.getName() );
        energySiteDO.siteType( bean.getSiteType() );
        energySiteDO.address( bean.getAddress() );
        energySiteDO.longitude( bean.getLongitude() );
        energySiteDO.latitude( bean.getLatitude() );
        energySiteDO.timezone( bean.getTimezone() );
        energySiteDO.status( bean.getStatus() );
        energySiteDO.remark( bean.getRemark() );

        return energySiteDO.build();
    }

    @Override
    public EnergySiteRespVO convert(EnergySiteDO bean) {
        if ( bean == null ) {
            return null;
        }

        EnergySiteRespVO energySiteRespVO = new EnergySiteRespVO();

        energySiteRespVO.setId( bean.getId() );
        energySiteRespVO.setCode( bean.getCode() );
        energySiteRespVO.setName( bean.getName() );
        energySiteRespVO.setSiteType( bean.getSiteType() );
        energySiteRespVO.setAddress( bean.getAddress() );
        energySiteRespVO.setLongitude( bean.getLongitude() );
        energySiteRespVO.setLatitude( bean.getLatitude() );
        energySiteRespVO.setTimezone( bean.getTimezone() );
        energySiteRespVO.setStatus( bean.getStatus() );
        energySiteRespVO.setRemark( bean.getRemark() );
        energySiteRespVO.setCreateTime( bean.getCreateTime() );

        return energySiteRespVO;
    }

    @Override
    public List<EnergySiteRespVO> convertList(List<EnergySiteDO> list) {
        if ( list == null ) {
            return null;
        }

        List<EnergySiteRespVO> list1 = new ArrayList<EnergySiteRespVO>( list.size() );
        for ( EnergySiteDO energySiteDO : list ) {
            list1.add( convert( energySiteDO ) );
        }

        return list1;
    }

    @Override
    public PageResult<EnergySiteRespVO> convertPage(PageResult<EnergySiteDO> page) {
        if ( page == null ) {
            return null;
        }

        PageResult<EnergySiteRespVO> pageResult = new PageResult<EnergySiteRespVO>();

        pageResult.setTotal( page.getTotal() );
        pageResult.setList( convertList( page.getList() ) );

        return pageResult;
    }
}
