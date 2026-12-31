-- Apply upgrade_md_performance_signal.sql first on installations without the signal table.
ALTER TABLE md_kpi_score_snapshot ADD COLUMN IF NOT EXISTS IS_VALID CHAR(1) NOT NULL DEFAULT 'Y';
UPDATE md_kpi_score_snapshot s
SET s.IS_VALID = 'N'
WHERE s.IS_VALID = 'Y' AND NOT EXISTS (
    SELECT 1 FROM md_kpi_measure_data m
    WHERE m.KPI_OID = s.KPI_OID AND m.PERIOD_TYPE = s.PERIOD_TYPE
      AND m.PERIOD_KEY = s.PERIOD_KEY AND m.DATA_FOR_TYPE = s.DATA_FOR_TYPE
      AND m.ORG_OID <=> s.ORG_OID AND m.ACCOUNT <=> s.ACCOUNT
);
UPDATE md_performance_signal p JOIN md_kpi_score_snapshot s ON s.OID = p.SNAPSHOT_OID
SET p.SIGNAL_STATUS = 'RESOLVED', p.RESOLVED_AT = NOW()
WHERE p.SOURCE_TYPE = 'KPI' AND p.SIGNAL_STATUS = 'OPEN' AND s.IS_VALID = 'N';

-- Old strategy traces do not identify their owner. Keep them separate.
ALTER TABLE md_strategy_snapshot
  ADD COLUMN IF NOT EXISTS SCOPE_KEY VARCHAR(64) NOT NULL DEFAULT 'LEGACY',
  DROP INDEX IF EXISTS UK_MD_STRATEGY_SNAPSHOT,
  ADD UNIQUE KEY UK_MD_STRATEGY_SNAPSHOT (WORKSPACE_OID, PERIOD_TYPE, PERIOD_KEY, SCOPE_KEY);
