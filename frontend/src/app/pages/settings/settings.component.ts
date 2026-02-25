import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SettingsService, AppSetting } from '../../core/auth/services/settings.service';
import { Header } from '../../header/header';
import { SideBar } from '../../side-bar/side-bar';

interface SettingsForm {
  default_password: string;
  schedule_start_hour: string;
  schedule_end_hour: string;
  max_teacher_constraints: string;
}

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, Header, SideBar, FormsModule],
  templateUrl: './settings.component.html',
  styleUrls: ['./settings.component.css']
})
export class SettingsComponent implements OnInit {
  settings: AppSetting[] = [];
  isLoading = true;
  hasError = false;
  saveLoading = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;

  form: SettingsForm = {
    default_password: '',
    schedule_start_hour: '8',
    schedule_end_hour: '20',
    max_teacher_constraints: '5'
  };

  showPassword = false;

  readonly hours = Array.from({ length: 24 }, (_, i) => i);

  constructor(private settingsService: SettingsService) {}

  ngOnInit() { this.load(); }

  load() {
    this.isLoading = true;
    this.settingsService.getAll().subscribe({
      next: (data) => {
        this.settings = data;
        data.forEach(s => {
          if (s.key in this.form) {
            (this.form as any)[s.key] = s.value;
          }
        });
        this.isLoading = false;
      },
      error: () => { this.hasError = true; this.isLoading = false; }
    });
  }

  save() {
    this.saveLoading = true;
    this.successMessage = null;
    this.errorMessage = null;

    // Validations côté client
    const start = parseInt(this.form.schedule_start_hour);
    const end   = parseInt(this.form.schedule_end_hour);
    if (start >= end) {
      this.errorMessage = "L'heure de début doit être inférieure à l'heure de fin.";
      this.saveLoading = false;
      return;
    }
    const maxC = parseInt(this.form.max_teacher_constraints);
    if (isNaN(maxC) || maxC < 0) {
      this.errorMessage = 'Le nombre max de contraintes doit être un entier positif.';
      this.saveLoading = false;
      return;
    }
    if (!this.form.default_password || this.form.default_password.length < 4) {
      this.errorMessage = 'Le mot de passe par défaut doit faire au moins 4 caractères.';
      this.saveLoading = false;
      return;
    }

    const updates: Record<string, string> = {
      default_password:       this.form.default_password,
      schedule_start_hour:    this.form.schedule_start_hour,
      schedule_end_hour:      this.form.schedule_end_hour,
      max_teacher_constraints: this.form.max_teacher_constraints
    };

    this.settingsService.updateBulk(updates).subscribe({
      next: () => {
        this.saveLoading = false;
        this.successMessage = 'Paramètres enregistrés avec succès.';
        setTimeout(() => this.successMessage = null, 4000);
      },
      error: (err) => {
        this.saveLoading = false;
        this.errorMessage = err.error ?? 'Erreur lors de la sauvegarde.';
      }
    });
  }

  getDescription(key: string): string {
    return this.settings.find(s => s.key === key)?.description ?? '';
  }

  formatHour(h: number): string {
    return h.toString().padStart(2, '0') + 'h00';
  }
}
