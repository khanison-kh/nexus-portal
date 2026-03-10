import { CommonModule } from '@angular/common';
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StudentGroupDto, StudentGroupService } from '../edt/services/student-group';
import { ImportReport, UserDto, UserService } from '../../services/user.service';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.css'],
})
export class UsersComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  users: UserDto[] = [];
  filteredUsers: UserDto[] = [];
  searchTerm: string = '';
  activeRoleFilter: string = '';

  totalUsers = 0;
  totalStudents = 0;
  totalTeachers = 0;
  totalAdmins = 0;
  totalOthers = 0;

  isLoading = true;
  hasError = false;

  importLoading = false;
  importReport: ImportReport | null = null;
  importError: string | null = null;

  selectedUser: UserDto | null = null;
  isModalOpen = false;
  isEditing = false;
  isCreating = false;
  showDeleteConfirm = false;
  saveLoading = false;
  deleteLoading = false;
  modalError: string | null = null;
  editForm = { firstName: '', lastName: '', email: '', role: 'STUDENT', password: '', groupCode: '' };

  studentGroups: StudentGroupDto[] = [];

  constructor(
    private userService: UserService,
    private studentGroupService: StudentGroupService
  ) { }

  ngOnInit() {
    this.loadUsers();
    this.loadGroups();
  }

  loadGroups() {
    this.studentGroupService.getAllStudentGroups().subscribe({
      next: (groups) => (this.studentGroups = groups),
      error: (err) => console.error('Error loading groups:', err),
    });
  }

  loadUsers() {
    this.isLoading = true;
    this.hasError = false;
    this.userService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.applyFilters();
        this.calculateStats();
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error loading users', err);
        this.isLoading = false;
        this.hasError = true;
      },
    });
  }

  calculateStats() {
    this.totalUsers = this.users.length;
    this.totalStudents = this.users.filter((u) => u.role === 'STUDENT').length;
    this.totalTeachers = this.users.filter((u) => u.role === 'TEACHER').length;
    this.totalAdmins = this.users.filter((u) => u.role === 'ADMINISTRATOR').length;
    this.totalOthers = this.users.filter(
      (u) => !['STUDENT', 'TEACHER', 'ADMINISTRATOR'].includes(u.role),
    ).length;
  }

  search() {
    this.applyFilters();
  }

  setRoleFilter(role: string) {
    this.activeRoleFilter = this.activeRoleFilter === role ? '' : role;
    this.applyFilters();
  }

  applyFilters() {
    let result = this.users;

    if (this.activeRoleFilter) {
      result = result.filter((u) => u.role === this.activeRoleFilter);
    }

    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase().trim();
      result = result.filter(
        (u) =>
          (u.firstName ?? '').toLowerCase().includes(term) ||
          (u.lastName ?? '').toLowerCase().includes(term) ||
          u.email.toLowerCase().includes(term),
      );
    }

    this.filteredUsers = result;
  }

  getRoleLabel(role: string): string {
    switch (role) {
      case 'STUDENT':
        return 'Étudiant';
      case 'TEACHER':
        return 'Enseignant';
      case 'ADMINISTRATOR':
        return 'Administrateur';
      case 'SECRETARY':
        return 'Secrétaire';
      case 'EDT_SUPERVISOR':
        return 'Responsable EDT';
      default:
        return role;
    }
  }

  getRoleIcon(role: string): string {
    switch (role) {
      case 'STUDENT':
        return 'face';
      case 'TEACHER':
        return 'cast_for_education';
      case 'ADMINISTRATOR':
        return 'admin_panel_settings';
      case 'SECRETARY':
        return 'assignment_ind';
      case 'EDT_SUPERVISOR':
        return 'manage_accounts';
      default:
        return 'person';
    }
  }

  // -----------------------------------------------------------------------
  // Import
  // -----------------------------------------------------------------------
  onImportClick() {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files?.length) return;
    const file = input.files[0];
    input.value = '';
    this.importLoading = true;
    this.importReport = null;
    this.importError = null;

    this.userService.importUsers(file).subscribe({
      next: (report) => {
        this.importReport = report;
        this.importLoading = false;
        this.loadUsers();
      },
      error: (err) => {
        this.importError = "Erreur lors de l'import : " + (err.message ?? 'inconnue');
        this.importLoading = false;
      },
    });
  }

  dismissImportReport() {
    this.importReport = null;
    this.importError = null;
  }

  // -----------------------------------------------------------------------
  // Export
  // -----------------------------------------------------------------------
  onExportCsv() {
    this.userService.exportUsers().subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'users_export.csv';
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (err) => console.error('Export error', err),
    });
  }

  // -----------------------------------------------------------------------
  // Modal
  // -----------------------------------------------------------------------
  openCreateUserModal() {
    this.selectedUser = null;
    this.editForm = { firstName: '', lastName: '', email: '', role: 'STUDENT', password: '', groupCode: '' };
    this.isCreating = true;
    this.isEditing = true;
    this.showDeleteConfirm = false;
    this.modalError = null;
    this.isModalOpen = true;
  }

  openModal(user: UserDto) {
    this.selectedUser = user;
    this.editForm = {
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      role: user.role,
      password: '',
      groupCode: user.groupCode || ''
    };
    this.isCreating = false;
    this.isEditing = false;
    this.showDeleteConfirm = false;
    this.modalError = null;
    this.isModalOpen = true;
  }

  closeModal() {
    this.isModalOpen = false;
    this.selectedUser = null;
    this.showDeleteConfirm = false;
    this.modalError = null;
  }

  startEditing() {
    this.isEditing = true;
    this.showDeleteConfirm = false;
  }

  cancelEditing() {
    if (this.isCreating) {
      this.closeModal();
    } else {
      this.isEditing = false;
      this.modalError = null;
    }
    this.isCreating = false;
  }

  saveUser() {
    this.saveLoading = true;
    this.modalError = null;

    if (this.isCreating) {
      this.userService
        .createUser({
          firstName: this.editForm.firstName,
          lastName: this.editForm.lastName,
          email: this.editForm.email,
          role: this.editForm.role,
          password: this.editForm.password || 'changeme',
          groupCode: this.editForm.role === 'STUDENT' ? this.editForm.groupCode : undefined
        })
        .subscribe({
          next: () => {
            this.saveLoading = false;
            this.closeModal();
            this.loadUsers();
          },
          error: (err) => {
            this.saveLoading = false;
            this.modalError = err.error ?? 'Erreur lors de la création.';
          },
        });
    } else {
      if (!this.selectedUser) return;
      this.userService
        .updateUser(this.selectedUser.id, {
          firstName: this.editForm.firstName,
          lastName: this.editForm.lastName,
          email: this.editForm.email,
          role: this.editForm.role,
          password: this.editForm.password || undefined,
          groupCode: this.editForm.role === 'STUDENT' ? this.editForm.groupCode : ''
        })
        .subscribe({
          next: () => {
            this.saveLoading = false;
            this.isEditing = false;
            this.loadUsers();
            this.selectedUser = { ...this.selectedUser!, ...this.editForm };
          },
          error: (err) => {
            this.saveLoading = false;
            this.modalError = err.error ?? 'Erreur lors de la modification.';
          },
        });
    }
  }

  confirmDelete() {
    this.showDeleteConfirm = true;
  }

  deleteUser() {
    if (!this.selectedUser) return;
    this.deleteLoading = true;
    this.userService.deleteUser(this.selectedUser.id).subscribe({
      next: () => {
        this.deleteLoading = false;
        this.closeModal();
        this.loadUsers();
      },
      error: () => {
        this.deleteLoading = false;
        this.modalError = 'Erreur lors de la suppression.';
      },
    });
  }
}
