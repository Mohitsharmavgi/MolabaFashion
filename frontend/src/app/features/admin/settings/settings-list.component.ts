import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { SettingsAdminService, SystemSetting } from '../../../core/services/admin/settings-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-settings-list',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, MatTableModule,
  ],
  templateUrl: './settings-list.component.html',
  styleUrl: './settings-list.component.scss',
})
export class SettingsListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly settingsService = inject(SettingsAdminService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly settings = signal<SystemSetting[]>([]);
  readonly loading = signal(true);
  readonly savingId = signal<number | null>(null);
  readonly displayedColumns = ['key', 'value', 'description', 'updatedAt', 'actions'];

  readonly newSettingForm: FormGroup = this.fb.group({
    settingKey: ['', [Validators.required, Validators.pattern(/^[A-Z0-9_.]+$/)]],
    settingValue: [''],
    description: [''],
  });

  private readonly editForms = new Map<number, FormGroup>();

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.settingsService.listAll().subscribe({
      next: (settings) => {
        this.settings.set(settings);
        this.editForms.clear();
        settings.forEach((setting) => {
          this.editForms.set(
            setting.id,
            this.fb.group({
              settingValue: [setting.settingValue ?? ''],
              description: [setting.description ?? ''],
            }),
          );
        });
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  formFor(setting: SystemSetting): FormGroup {
    return this.editForms.get(setting.id)!;
  }

  save(setting: SystemSetting): void {
    const form = this.formFor(setting);
    if (form.invalid) return;
    this.savingId.set(setting.id);
    this.settingsService.upsert({
      settingKey: setting.settingKey,
      settingValue: form.value.settingValue,
      description: form.value.description,
    }).subscribe({
      next: () => {
        this.toast.success('Setting saved successfully');
        this.savingId.set(null);
        this.load();
      },
      error: () => this.savingId.set(null),
    });
  }

  addSetting(): void {
    if (this.newSettingForm.invalid) return;
    const value = this.newSettingForm.value;
    this.settingsService.upsert({
      settingKey: value.settingKey.toUpperCase(),
      settingValue: value.settingValue,
      description: value.description,
    }).subscribe(() => {
      this.toast.success('Setting created successfully');
      this.newSettingForm.reset();
      this.load();
    });
  }

  delete(setting: SystemSetting): void {
    this.confirmDialog.confirm({
      title: 'Delete Setting',
      message: `Delete setting "${setting.settingKey}"? This may affect system behavior if it is referenced elsewhere.`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.settingsService.delete(setting.id).subscribe(() => {
        this.toast.info('Setting deleted');
        this.load();
      });
    });
  }
}
