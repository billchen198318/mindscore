// Intl rounds decimal ties away from zero, matching BigDecimal HALF_UP.
// Number.toFixed(2) instead renders 77.725 as 77.72.
const scoreFormatter = new Intl.NumberFormat('en-US', {
    useGrouping: false,
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
});

export function formatReportScore(value: unknown, empty = '-'): string {
    if (value == null || value === '') return empty;
    const score = Number(value);
    return Number.isFinite(score) ? scoreFormatter.format(score) : String(value);
}
