package org.qifu.md.logic.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.qifu.md.entity.MdOkrCheckin;
import org.qifu.md.entity.MdOkrKeyResult;
import org.qifu.md.model.OkrSnapshotKeyResultDetail;

class OkrProgressTest {
    @Test
    void historicalRollupDoesNotBorrowFutureProgress() {
        var keys = List.of(key("a", 1, 20), key("b", 3, 80));
        var earlier = new MdOkrCheckin();
        earlier.setProgressValue(BigDecimal.valueOf(40));
        assertEquals(new BigDecimal("10.0000"), OkrCheckinLogicServiceImpl.progress(keys, Map.of("a", earlier)));
        assertEquals(new BigDecimal("65.0000"), OkrCheckinLogicServiceImpl.progress(keys, null));
    }

    @Test
    void zeroWeightsUseAverage() {
        var keys = List.of(key("a", 0, 20), key("b", 0, 80));
        assertEquals(new BigDecimal("50.0000"), OkrCheckinLogicServiceImpl.progress(keys, null));
    }

    @Test
    void detailUsesOnlyCheckinsThroughCutoff() {
        var detail = new OkrSnapshotKeyResultDetail();
        detail.setKeyResult(key("a", 1, 90));
        var previous = new MdOkrCheckin();
        previous.setProgressValue(BigDecimal.valueOf(25));
        previous.setCurrentValue(BigDecimal.valueOf(50));
        detail.setCheckinList(List.of(previous));
        detail.applyCheckinAtCutoff();
        assertEquals(BigDecimal.valueOf(25), detail.getKeyResult().getProgressValue());
        assertEquals(BigDecimal.valueOf(50), detail.getKeyResult().getCurrentValue());
        detail.setCheckinList(List.of());
        detail.applyCheckinAtCutoff();
        assertEquals(BigDecimal.ZERO, detail.getKeyResult().getProgressValue());
        assertEquals(null, detail.getKeyResult().getCurrentValue());
    }

    private MdOkrKeyResult key(String oid, int weight, int progress) {
        var key = new MdOkrKeyResult();
        key.setOid(oid);
        key.setWeightValue(BigDecimal.valueOf(weight));
        key.setProgressValue(BigDecimal.valueOf(progress));
        return key;
    }
}
