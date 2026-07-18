import { Injectable } from '@angular/core';

const ACCESS_TOKEN_KEY = 'suvastra_access_token';
const REFRESH_TOKEN_KEY = 'suvastra_refresh_token';
const REMEMBER_KEY = 'suvastra_remember_me';

/**
 * Persists tokens in localStorage when "remember me" is checked, sessionStorage otherwise.
 * Both storages are checked on read so an existing session survives a page reload either way.
 */
@Injectable({ providedIn: 'root' })
export class TokenStorageService {

  saveTokens(accessToken: string, refreshToken: string, rememberMe: boolean): void {
    const storage = rememberMe ? localStorage : sessionStorage;
    this.clear();
    storage.setItem(ACCESS_TOKEN_KEY, accessToken);
    storage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    localStorage.setItem(REMEMBER_KEY, rememberMe ? '1' : '0');
  }

  getAccessToken(): string | null {
    return localStorage.getItem(ACCESS_TOKEN_KEY) ?? sessionStorage.getItem(ACCESS_TOKEN_KEY);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(REFRESH_TOKEN_KEY) ?? sessionStorage.getItem(REFRESH_TOKEN_KEY);
  }

  updateAccessToken(accessToken: string): void {
    const rememberMe = localStorage.getItem(REMEMBER_KEY) === '1';
    const storage = rememberMe ? localStorage : sessionStorage;
    storage.setItem(ACCESS_TOKEN_KEY, accessToken);
  }

  clear(): void {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(REMEMBER_KEY);
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
    sessionStorage.removeItem(REFRESH_TOKEN_KEY);
  }

  hasSession(): boolean {
    return !!this.getAccessToken();
  }
}
