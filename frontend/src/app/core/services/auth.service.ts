import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AuthResponse,
  ForgotPasswordRequest,
  LoginRequest,
  OtpVerifyRequest,
  RegisterRequest,
  ResetPasswordRequest,
  UserSummary,
} from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly baseUrl = `${environment.apiBaseUrl}/auth`;

  private readonly currentUserSignal = signal<UserSummary | null>(this.readStoredUser());

  readonly currentUser = this.currentUserSignal.asReadonly();
  readonly isAuthenticated = computed(() => !!this.currentUserSignal());
  readonly isAdmin = computed(() => this.currentUserSignal()?.role === 'ADMIN');
  readonly isEmployee = computed(() => this.currentUserSignal()?.role === 'EMPLOYEE');
  readonly isSeller = computed(() => this.currentUserSignal()?.role === 'SELLER');
  readonly isStaff = computed(() => this.isAdmin() || this.isEmployee() || this.isSeller());

  constructor(private readonly http: HttpClient, private readonly tokenStorage: TokenStorageService) {}

  register(request: RegisterRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.baseUrl}/register`, request)
      .pipe(tap((res) => this.persistSession(res.data, true)));
  }

  login(request: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.baseUrl}/login`, request)
      .pipe(tap((res) => this.persistSession(res.data, request.rememberMe)));
  }

  refreshToken(): Observable<ApiResponse<AuthResponse>> {
    const refreshToken = this.tokenStorage.getRefreshToken();
    return this.http.post<ApiResponse<AuthResponse>>(`${this.baseUrl}/refresh-token`, { refreshToken })
      .pipe(tap((res) => this.persistSession(res.data, true)));
  }

  logout(): Observable<ApiResponse<void>> {
    const refreshToken = this.tokenStorage.getRefreshToken();
    const request$ = this.http.post<ApiResponse<void>>(`${this.baseUrl}/logout`, { refreshToken });
    request$.subscribe({ next: () => this.clearSession(), error: () => this.clearSession() });
    return request$;
  }

  forgotPassword(request: ForgotPasswordRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/forgot-password`, request);
  }

  resetPassword(request: ResetPasswordRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/reset-password`, request);
  }

  verifyOtp(request: OtpVerifyRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/otp/verify`, request);
  }

  resendOtp(target: string, type: string): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/otp/resend`, { target, type });
  }

  private persistSession(auth: AuthResponse, rememberMe: boolean): void {
    this.tokenStorage.saveTokens(auth.accessToken, auth.refreshToken, rememberMe);
    localStorage.setItem('suvastra_current_user', JSON.stringify(auth.user));
    this.currentUserSignal.set(auth.user);
  }

  private clearSession(): void {
    this.tokenStorage.clear();
    localStorage.removeItem('suvastra_current_user');
    this.currentUserSignal.set(null);
  }

  private readStoredUser(): UserSummary | null {
    const raw = localStorage.getItem('suvastra_current_user');
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as UserSummary;
    } catch {
      return null;
    }
  }
}
