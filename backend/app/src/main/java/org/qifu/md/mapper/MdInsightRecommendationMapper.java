package org.qifu.md.mapper;

import org.qifu.base.mapper.IBaseMapper;
import org.qifu.md.entity.MdInsightRecommendation;

public interface MdInsightRecommendationMapper extends IBaseMapper<MdInsightRecommendation, String> {
    MdInsightRecommendation selectForAction(String oid);
}
