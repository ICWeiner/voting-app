import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

// axios_helper sets defaults on the axios default export at import time,
// so the mock needs to provide a defaults object as well as a callable.
vi.mock('axios', () => ({
  default: Object.assign(
    vi.fn(() => Promise.resolve({ status: 200, data: {} })),
    { defaults: { baseURL: '', headers: { post: {} } } }
  ),
}));

import axios from 'axios';
import { getAuthToken, request, setAuthHeader } from './axios_helper';

describe('axios_helper', () => {
  beforeEach(() => {
    window.localStorage.clear();
    axios.mockClear();
  });

  afterEach(() => {
    window.localStorage.clear();
  });

  it('attaches the Bearer token when the user is logged in', async () => {
    setAuthHeader('my-token');

    await request('get', '/contests');

    expect(axios).toHaveBeenCalledWith(
      expect.objectContaining({
        method: 'get',
        url: '/contests',
        headers: { Authorization: 'Bearer my-token' },
      })
    );
  });

  it('sends no Authorization header when there is no token', async () => {
    await request('get', '/contests');

    expect(axios).toHaveBeenCalledWith(
      expect.objectContaining({ headers: {} })
    );
  });

  it('treats a stored "null" token as logged out', async () => {
    window.localStorage.setItem('auth_token', 'null');

    await request('post', '/vote', { contestId: 1, contestantId: 2 });

    expect(axios).toHaveBeenCalledWith(
      expect.objectContaining({ headers: {}, data: { contestId: 1, contestantId: 2 } })
    );
  });

  it('setAuthHeader(null) removes the stored token', () => {
    setAuthHeader('some-token');
    expect(getAuthToken()).toBe('some-token');

    setAuthHeader(null);
    expect(getAuthToken()).toBeNull();
  });
});
