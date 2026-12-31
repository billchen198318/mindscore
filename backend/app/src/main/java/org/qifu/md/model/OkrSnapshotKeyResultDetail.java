package org.qifu.md.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.qifu.md.entity.MdOkrCheckin;
import org.qifu.md.entity.MdOkrKeyResult;

public class OkrSnapshotKeyResultDetail implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private MdOkrKeyResult keyResult;
    private List<MdOkrCheckin> checkinList = new ArrayList<>();

    /** The controller supplies check-ins newest first, limited to the requested day. */
    public void applyCheckinAtCutoff() {
        MdOkrCheckin last = checkinList.isEmpty() ? null : checkinList.get(0);
        keyResult.setCurrentValue(last == null ? null : last.getCurrentValue());
        keyResult.setProgressValue(last == null ? BigDecimal.ZERO : last.getProgressValue());
    }

    public MdOkrKeyResult getKeyResult() {
        return keyResult;
    }

    public void setKeyResult(MdOkrKeyResult keyResult) {
        this.keyResult = keyResult;
    }

    public List<MdOkrCheckin> getCheckinList() {
        return checkinList;
    }

    public void setCheckinList(List<MdOkrCheckin> checkinList) {
        this.checkinList = checkinList;
    }
}
