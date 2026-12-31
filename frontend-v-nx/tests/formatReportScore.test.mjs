import test from 'node:test';
import assert from 'node:assert/strict';
import { formatReportScore } from '../utils/formatReportScore.ts';

test('BSC snapshot and dashboard agree at decimal ties', () => {
    assert.equal(formatReportScore(77.725), '77.73');
    assert.equal(formatReportScore('77.7250'), formatReportScore(77.73));
    assert.equal(formatReportScore(77.7249), '77.72');
    assert.equal(formatReportScore(77.7251), '77.73');
    assert.equal(formatReportScore(-1.005), '-1.01');
    assert.equal(formatReportScore(99.995), '100.00');
});

test('preserves report placeholders and fixed precision without grouping', () => {
    for (const value of [null, undefined, '']) assert.equal(formatReportScore(value), '-');
    assert.equal(formatReportScore(null, '0'), '0');
    assert.equal(formatReportScore(0), '0.00');
    assert.equal(formatReportScore(1234.5), '1234.50');
    assert.equal(formatReportScore('N/A'), 'N/A');
});
