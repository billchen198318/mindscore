package org.qifu.md.logic.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qifu.base.exception.ServiceException;
import org.qifu.base.model.DefaultResult;
import org.qifu.md.entity.MdFormula;
import org.qifu.md.entity.MdKpi;
import org.qifu.md.entity.MdKpiMeasureData;
import org.qifu.md.service.IMdFormulaService;
import org.qifu.md.service.IMdKpiMeasureDataService;
import org.qifu.md.service.IMdKpiService;

@ExtendWith(MockitoExtension.class)
class KpiZeroTargetTest {
    @Mock IMdKpiMeasureDataService<MdKpiMeasureData, String> measures;
    @Mock IMdKpiService<MdKpi, String> kpis;
    @Mock IMdFormulaService<MdFormula, String> formulas;
    private final MdKpiMeasureData row = new MdKpiMeasureData();
    private final MdFormula formula = new MdFormula();
    private KpiMeasureDataLogicServiceImpl service;

    @BeforeEach
    void prepare() throws ServiceException {
        service = new KpiMeasureDataLogicServiceImpl(measures, null, formulas, kpis, null, null);
        MdKpi kpi = new MdKpi();
        kpi.setEnabled("Y");
        kpi.setPeriodType("ALL");
        kpi.setKpiCode("AUD01");
        kpi.setFormulaOid("DIV");
        kpi.setTargetValue(BigDecimal.TEN);
        row.setKpiOid("AUD01");
        row.setPeriodType("MONTH");
        row.setPeriodKey("2026-07");
        row.setDataForType("GLOBAL");
        row.setActualValue(BigDecimal.ONE);
        row.setTargetValue(BigDecimal.ZERO);
        formula.setScriptType("GROOVY");
        when(measures.selectListByParams(anyMap())).thenReturn(result(List.of()));
        when(kpis.selectByEntityPrimaryKey(any())).thenReturn(result(kpi));
        when(formulas.selectByEntityPrimaryKey(any())).thenReturn(result(formula));
    }

    @Test
    void explicitZeroOverridesMasterTargetAndRejectsDivisionBeforeInsert() throws ServiceException {
        formula.setExpression("$P{actual} / $P{target} * 100");
        ServiceException error = assertThrows(ServiceException.class, () -> service.saveOrUpdate(row));
        assertTrue(error.getMessage().contains("Division by zero"));
        verify(measures, never()).insert(any());
    }

    @Test
    void formulaWithZeroGuardCanStillSave() throws ServiceException {
        formula.setExpression("$P{target} == 0 ? 0 : $P{actual} / $P{target} * 100");
        service.saveOrUpdate(row);
        verify(measures).insert(any());
    }

    private static <T> DefaultResult<T> result(T value) {
        DefaultResult<T> result = new DefaultResult<>();
        result.setValue(value);
        return result;
    }
}
