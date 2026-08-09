import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { ImageUploadComponent } from '../../../shared/components/image-upload/image-upload.component';
import { BrandSummary } from '../../../shared/models';

@Component({
  selector: 'app-brand-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSlideToggleModule, ImageUploadComponent],
  templateUrl: './brand-form-dialog.component.html',
})
export class BrandFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<BrandFormDialogComponent>);
  readonly data = inject<BrandSummary | null>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    name: [this.data?.name ?? '', Validators.required],
    logoUrl: [this.data?.logoUrl ?? ''],
    description: [this.data?.description ?? ''],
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
