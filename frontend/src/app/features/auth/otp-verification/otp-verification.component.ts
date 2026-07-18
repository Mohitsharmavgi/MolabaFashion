import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { OtpType } from '../../../shared/models';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-otp-verification',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './otp-verification.component.html',
  styleUrl: './otp-verification.component.scss',
})
export class OtpVerificationComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly toast = inject(ToastService);

  readonly submitting = signal(false);
  readonly resending = signal(false);
  target = '';
  type: OtpType = 'EMAIL_VERIFICATION';

  readonly form = this.fb.group({
    otp: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(6)]],
  });

  ngOnInit(): void {
    this.target = this.route.snapshot.queryParamMap.get('target') || '';
    this.type = (this.route.snapshot.queryParamMap.get('type') as OtpType) || 'EMAIL_VERIFICATION';
  }

  get contextLabel(): string {
    return this.type === 'PHONE_VERIFICATION' ? 'phone number' : 'email address';
  }

  resend(): void {
    this.resending.set(true);
    this.authService.resendOtp(this.target, this.type).subscribe({
      next: (res) => {
        this.toast.success(res.message);
        this.resending.set(false);
      },
      error: () => this.resending.set(false),
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.authService.verifyOtp({
      target: this.target,
      otp: this.form.getRawValue().otp!,
      type: this.type,
    }).subscribe({
      next: () => {
        this.toast.success('Verified successfully!');
        this.router.navigate(['/account/profile']);
      },
      error: () => this.submitting.set(false),
    });
  }
}
