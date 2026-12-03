import { beforeEach, describe, expect, it, vi } from 'vitest';
import { CLIENT_TOKEN_HEADER } from './clientToken';
import { createReservation, getMyReservations } from './reservations';

const fetchMock = vi.fn();

function headersOf(callIndex: number): Record<string, string> {
  return fetchMock.mock.calls[callIndex][1].headers as Record<string, string>;
}

describe('reservations api', () => {
  beforeEach(() => {
    fetchMock.mockReset();
    fetchMock.mockImplementation(() => Promise.resolve(new Response('[]', { status: 200 })));
    vi.stubGlobal('fetch', fetchMock);
  });

  it('sends the reservation as JSON with the client token header', async () => {
    // given
    const body = { chargerId: 2, start: '2030-01-01T10:00:00Z', hours: 3 };

    // when
    await createReservation(body);

    // then
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toMatch(/\/api\/reservations$/);
    expect(init.method).toBe('POST');
    expect(JSON.parse(init.body)).toEqual(body);
    expect(headersOf(0)['Content-Type']).toBe('application/json');
    expect(headersOf(0)[CLIENT_TOKEN_HEADER]).toMatch(/^[0-9a-f-]{36}$/);
  });

  it('uses the same client token for every request from this browser', async () => {
    // given
    const body = { chargerId: 1, start: '2030-01-01T10:00:00Z', hours: 1 };

    // when
    await createReservation(body);
    await getMyReservations();

    // then
    expect(headersOf(1)[CLIENT_TOKEN_HEADER]).toBe(headersOf(0)[CLIENT_TOKEN_HEADER]);
  });
});
