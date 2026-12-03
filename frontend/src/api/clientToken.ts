const STORAGE_KEY = 'ev-app.client-token';

export const CLIENT_TOKEN_HEADER = 'X-Client-Token';

// Use crypto.randomUUID() to generate a unique token because we dont have login or user acc. i decide to geerate a random token :)
export function getClientToken(): string {
  const existing = localStorage.getItem(STORAGE_KEY);
  if (existing) {
    return existing;
  }
  const token = crypto.randomUUID();
  localStorage.setItem(STORAGE_KEY, token);
  return token;
}

export function clientTokenHeader(): Record<string, string> {
  return { [CLIENT_TOKEN_HEADER]: getClientToken() };
}
