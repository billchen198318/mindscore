import test from 'node:test';
import assert from 'node:assert/strict';
import { canRefreshSession, createSessionRefresh, isValidAuthResponse } from '../utils/authSession.ts';

const flags = { accessToken: 'Y', refreshToken: 'Y' };
const active = { ...flags, userId: 'demo', onJob: 'Y' };

test('only accept an active login with both token flags and a user ID', () => {
  assert.equal(isValidAuthResponse(active), true);
  for (const invalid of [null, {}, flags, { ...active, onJob: 'N' }, { ...active, userId: ' ' },
    { ...active, accessToken: '' }, { ...active, refreshToken: '' }]) {
    assert.equal(isValidAuthResponse(invalid), false);
  }
});

test('exclude session endpoints and MindScore password reset', () => {
  for (const route of ['signin', 'logout', 'refreshNewToken', 'validLogined', 'passwordReset/start']) {
    assert.equal(canRefreshSession('/api/auth/' + route), false);
  }
  assert.equal(canRefreshSession('/api/report'), true);
});

test('concurrent callers share a refresh and later calls can refresh again', async () => {
  const refresh = createSessionRefresh();
  let calls = 0;
  const run = () => refresh(async () => { calls++; return flags; }, assert.fail);
  await Promise.all([run(), run(), run()]);
  assert.equal(calls, 1);
  await run();
  assert.equal(calls, 2);
});

test('invalid and failed refresh reject all callers and trigger one logout per attempt', async () => {
  const refresh = createSessionRefresh();
  let failures = 0;
  for (const request of [async () => ({}), async () => { throw new Error('expired'); }]) {
    const run = () => refresh(request, () => failures++);
    const results = await Promise.allSettled([run(), run()]);
    assert.deepEqual(results.map(r => r.status), ['rejected', 'rejected']);
  }
  assert.equal(failures, 2);
  await refresh(async () => flags, assert.fail);
});
