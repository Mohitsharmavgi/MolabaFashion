import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { NotificationAdminService } from '../../../core/services/admin/notification-admin.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-notification-broadcast',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  templateUrl: './notification-broadcast.component.html',
  styleUrl: './notification-broadcast.component.scss',
})
export class NotificationBroadcastComponent {
  private readonly fb = inject(FormBuilder);
  private readonly notificationService = inject(NotificationAdminService);
  private readonly toast = inject(ToastService);

  readonly sending = signal(false);

  readonly form = this.fb.group({
    title: ['', Validators.required],
    message: ['', Validators.required],
    type: ['OFFER', Validators.required],
  });

  send(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    const value = this.form.getRawValue();
    this.notificationService.broadcast({
      title: value.title!,
      message: value.message!,
      type: value.type!,
    }).subscribe({
      next: (message) => {
        this.toast.success(message);
        this.sending.set(false);
        this.form.reset({ type: 'OFFER' });
      },
      error: () => this.sending.set(false),
    });
  }
}
