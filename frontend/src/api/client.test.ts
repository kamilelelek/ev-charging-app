import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, request } from './client';

const fetchMock = vi.fn();

function jsonResponse(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  });
}

describe('request', () => {
  beforeEach(() => {
    fetchMock.mockReset();
    vi.stubGlobal('fetch', fetchMock);
  });

  it('returns the parsed body of a successful response', async () => {
    // given
    fetchMock.mockResolvedValue(jsonResponse(200, [{ id: 1 }]));

    // when
    const result = await request<{ id: number }[]>('/api/chargers');

    // then
    expect(result).toEqual([{ id: 1 }]);
  });

  it('turns a problem detail into an ApiError with its status and detail', async () => {
    // given
    fetchMock.mockResolvedValue(
      jsonResponse(409, { status: 409, title: 'Conflict', detail: 'Charger 1 is already reserved' }),
    );

    // when & then
    await expect(request('/api/reservations', { method: 'POST', body: {} })).rejects.toEqual(
      new ApiError(409, 'Charger 1 is already reserved'),
    );
  });

  it('falls back to a generic message when a server error has no problem detail', async () => {
    // given
    fetchMock.mockResolvedValue(new Response('Bad Gateway', { status: 502 }));

    // when
    const error = await request('/api/energy-mix').catch((caught: unknown) => caught);

    // then
    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 502, message: expect.stringContaining('server is having trouble') });
  });

  it('reports a network failure as status 0 with a connection message', async () => {
    // given
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'));

    // when
    const error = await request('/api/chargers').catch((caught: unknown) => caught);

    // then
    expect(error).toMatchObject({ status: 0, message: expect.stringContaining('Cannot reach the server') });
  });
});
