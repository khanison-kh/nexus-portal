import { CommonModule } from '@angular/common';
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ImportReport, RoomDto, RoomService } from '../../services/room.service';

@Component({
  selector: 'app-rooms',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rooms.component.html',
  styleUrls: ['./rooms.component.css'],
})
export class RoomsComponent implements OnInit {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  rooms: RoomDto[] = [];
  filteredRooms: RoomDto[] = [];
  searchTerm = '';
  typeFilter = '';

  isLoading = true;
  hasError = false;

  // Stats
  total = 0;
  totalStandard = 0;
  totalComputer = 0;
  totalAmphi = 0;

  // Import
  importLoading = false;
  importReport: ImportReport | null = null;
  importError: string | null = null;

  // Modal
  isModalOpen = false;
  isEditing = false;
  isCreating = false;
  showDeleteConfirm = false;
  selectedRoom: RoomDto | null = null;
  modalError: string | null = null;
  saveLoading = false;
  deleteLoading = false;
  editForm = { name: '', capacity: 0, type: 'STANDARD', adeResourceId: '' };

  readonly ROOM_TYPES = ['STANDARD', 'COMPUTER', 'AMPHI', 'OTHER'];

  constructor(private roomService: RoomService) {}

  ngOnInit() {
    this.loadRooms();
  }

  loadRooms() {
    this.isLoading = true;
    this.hasError = false;
    this.roomService.getRooms().subscribe({
      next: (data) => {
        this.rooms = data;
        this.updateStats();
        this.applyFilters();
        this.isLoading = false;
      },
      error: () => {
        this.hasError = true;
        this.isLoading = false;
      },
    });
  }

  updateStats() {
    this.total = this.rooms.length;
    this.totalStandard = this.rooms.filter((r) => r.type === 'STANDARD').length;
    this.totalComputer = this.rooms.filter((r) => r.type === 'COMPUTER').length;
    this.totalAmphi = this.rooms.filter((r) => r.type === 'AMPHI').length;
  }

  search() {
    this.applyFilters();
  }

  setTypeFilter(type: string) {
    this.typeFilter = this.typeFilter === type ? '' : type;
    this.applyFilters();
  }

  applyFilters() {
    let list = this.rooms;
    if (this.typeFilter) list = list.filter((r) => r.type === this.typeFilter);
    const q = this.searchTerm.trim().toLowerCase();
    if (q) list = list.filter((r) => r.name.toLowerCase().includes(q));
    this.filteredRooms = list;
  }

  getTypeLabel(type: string): string {
    return (
      (
        {
          STANDARD: 'Salle standard',
          COMPUTER: 'Salle info',
          AMPHI: 'Amphithéâtre',
          OTHER: 'Autre',
        } as any
      )[type] ?? type
    );
  }

  getTypeIcon(type: string): string {
    return (
      (
        {
          STANDARD: 'meeting_room',
          COMPUTER: 'computer',
          AMPHI: 'theater_comedy',
          OTHER: 'room',
        } as any
      )[type] ?? 'room'
    );
  }

  // ---- Import/Export ----
  onImportClick() {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: Event) {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.importLoading = true;
    this.importReport = null;
    this.importError = null;
    this.roomService.importRooms(file).subscribe({
      next: (r) => {
        this.importReport = r;
        this.importLoading = false;
        this.loadRooms();
      },
      error: () => {
        this.importError = "Erreur lors de l'import.";
        this.importLoading = false;
      },
    });
    (event.target as HTMLInputElement).value = '';
  }

  dismissImportReport() {
    this.importReport = null;
    this.importError = null;
  }

  onExportCsv() {
    this.roomService.exportRooms().subscribe((blob) => {
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'rooms_export.csv';
      a.click();
      URL.revokeObjectURL(url);
    });
  }

  // ---- Modal (view/edit) ----
  openModal(room: RoomDto) {
    this.selectedRoom = room;
    this.editForm = {
      name: room.name,
      capacity: room.capacity,
      type: room.type,
      adeResourceId: room.adeResourceId?.toString() ?? '',
    };
    this.isEditing = false;
    this.isCreating = false;
    this.showDeleteConfirm = false;
    this.modalError = null;
    this.isModalOpen = true;
  }

  openCreateModal() {
    this.selectedRoom = null;
    this.editForm = { name: '', capacity: 0, type: 'STANDARD', adeResourceId: '' };
    this.isCreating = true;
    this.isEditing = true;
    this.showDeleteConfirm = false;
    this.modalError = null;
    this.isModalOpen = true;
  }

  closeModal() {
    this.isModalOpen = false;
    this.selectedRoom = null;
    this.showDeleteConfirm = false;
    this.modalError = null;
  }

  startEditing() {
    this.isEditing = true;
    this.showDeleteConfirm = false;
  }
  cancelEditing() {
    this.isEditing = false;
    this.isCreating = false;
    this.modalError = null;
  }

  saveRoom() {
    this.saveLoading = true;
    this.modalError = null;
    const payload = {
      name: this.editForm.name,
      capacity: Number(this.editForm.capacity),
      type: this.editForm.type,
      adeResourceId: this.editForm.adeResourceId ? Number(this.editForm.adeResourceId) : null,
    };

    const req$ = this.isCreating
      ? this.roomService.createRoom(payload)
      : this.roomService.updateRoom(this.selectedRoom!.id, payload);

    req$.subscribe({
      next: () => {
        this.saveLoading = false;
        this.closeModal();
        this.loadRooms();
      },
      error: (err) => {
        this.saveLoading = false;
        this.modalError = err.error ?? "Erreur lors de l'enregistrement.";
      },
    });
  }

  confirmDelete() {
    this.showDeleteConfirm = true;
  }

  deleteRoom() {
    if (!this.selectedRoom) return;
    this.deleteLoading = true;
    this.roomService.deleteRoom(this.selectedRoom.id).subscribe({
      next: () => {
        this.deleteLoading = false;
        this.closeModal();
        this.loadRooms();
      },
      error: () => {
        this.deleteLoading = false;
        this.modalError = 'Erreur lors de la suppression.';
      },
    });
  }
}
