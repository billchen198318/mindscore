package org.qifu.md.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.qifu.base.mapper.IBaseMapper;
import org.qifu.md.entity.MdKpiMeasureData;

@Mapper
public interface MdKpiMeasureDataMapper extends IBaseMapper<MdKpiMeasureData, String> {
    int invalidateScores(MdKpiMeasureData measurement);
}