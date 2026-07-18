import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { EmailTemplate } from '../../../core/services/admin/email-template-admin.service';

@Component({
  selector: 'app-email-template-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSlideToggleModule],
  templateUrl: './email-template-form-dialog.component.html',
})
export class EmailTemplateFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<EmailTemplateFormDialogComponent>);
  readonly data = inject<EmailTemplate | null>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    code: [this.data?.code ?? '', Validators.required],
    subject: [this.data?.subject ?? '', Validators.required],
    bodyHtml: [this.data?.bodyHtml ?? '', Validators.required],
    active: [this.data?.active ?? true],
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue());
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
