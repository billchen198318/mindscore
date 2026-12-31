export function hasSessionFlags(value: any): boolean {
  return value?.accessToken === 'Y' && value.refreshToken === 'Y';
}

export function isValidAuthResponse(value: any): boolean {
  return hasSessionFlags(value) && value.onJob === 'Y'
    && typeof value.userId === 'string' && value.userId.trim().length > 0;
}

export function canRefreshSession(url: string): boolean {
  return !['/auth/signin', '/auth/logout', '/auth/validLogined',
    '/auth/refreshNewToken', '/auth/passwordReset/'].some(path => url.includes(path));
}

// Both HTTP clients must wait for the same browser session refresh.
export function createSessionRefresh() {
  let pending: Promise<void> | undefined;
  return (request: () => Promise<unknown>, onFailure: () => void) => {
    if (!pending) {
      pending = Promise.resolve().then(request).then(data => {
        if (!hasSessionFlags(data)) throw new Error('Invalid session refresh response');
      }).catch(error => {
        onFailure();
        throw error;
      }).finally(() => { pending = undefined; });
    }
    return pending;
  };
}
