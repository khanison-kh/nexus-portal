import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TicketService, TicketDto } from '../../core/auth/services/ticket.service';
import { Header } from '../../header/header';
import { SideBar } from '../../side-bar/side-bar';

@Component({
  selector: 'app-tickets',
  standalone: true,
  imports: [CommonModule, Header, SideBar, FormsModule],
  templateUrl: './tickets.component.html',
  styleUrls: ['./tickets.component.css']
})
export class TicketsComponent implements OnInit {
  tickets: TicketDto[] = [];
  filteredTickets: TicketDto[] = [];
  searchTerm = '';
  statusFilter = '';

  isLoading = true;
  hasError = false;

  // Stats
  total = 0;
  totalPending = 0;
  totalApproved = 0;
  totalRejected = 0;

  // New ticket form
  showNewForm = false;
  newTicket = { description: '', type: 'OTHER', status: 'PENDING' };
  createLoading = false;
  createError: string | null = null;

  // Modal
  isModalOpen = false;
  isEditing = false;
  showDeleteConfirm = false;
  selectedTicket: TicketDto | null = null;
  editForm = { description: '', type: 'OTHER', status: 'PENDING' };
  saveLoading = false;
  deleteLoading = false;
  modalError: string | null = null;

  constructor(private ticketService: TicketService) {}

  ngOnInit() { this.loadTickets(); }

  loadTickets() {
    this.isLoading = true; this.hasError = false;
    this.ticketService.getTickets().subscribe({
      next: (data) => { this.tickets = data; this.updateStats(); this.applyFilters(); this.isLoading = false; },
      error: () => { this.hasError = true; this.isLoading = false; }
    });
  }

  updateStats() {
    this.total = this.tickets.length;
    this.totalPending  = this.tickets.filter(t => t.status === 'PENDING').length;
    this.totalApproved = this.tickets.filter(t => t.status === 'APPROVED').length;
    this.totalRejected = this.tickets.filter(t => t.status === 'REJECTED').length;
  }

  search() { this.applyFilters(); }
  setStatusFilter(s: string) { this.statusFilter = this.statusFilter === s ? '' : s; this.applyFilters(); }

  applyFilters() {
    let list = this.tickets;
    if (this.statusFilter) list = list.filter(t => t.status === this.statusFilter);
    const q = this.searchTerm.trim().toLowerCase();
    if (q) list = list.filter(t => t.description.toLowerCase().includes(q) || (t.author?.email ?? '').toLowerCase().includes(q));
    this.filteredTickets = list;
  }

  getStatusLabel(s: string): string {
    return ({ PENDING: 'En attente', APPROVED: 'Approuvé', REJECTED: 'Rejeté', ARCHIVED: 'Archivé' } as any)[s] ?? s;
  }
  getStatusIcon(s: string): string {
    return ({ PENDING: 'hourglass_empty', APPROVED: 'check_circle', REJECTED: 'cancel', ARCHIVED: 'archive' } as any)[s] ?? 'confirmation_number';
  }
  getTypeLabel(t: string): string {
    return ({ MODIFICATION: 'Modification', CANCELLATION: 'Annulation', OTHER: 'Autre' } as any)[t] ?? t;
  }

  // ---- Create ----
  toggleNewForm() { this.showNewForm = !this.showNewForm; this.createError = null; }

  submitNewTicket() {
    if (!this.newTicket.description.trim()) { this.createError = 'La description est obligatoire.'; return; }
    this.createLoading = true; this.createError = null;
    this.ticketService.createTicket(this.newTicket).subscribe({
      next: () => { this.createLoading = false; this.showNewForm = false; this.newTicket = { description: '', type: 'OTHER', status: 'PENDING' }; this.loadTickets(); },
      error: () => { this.createLoading = false; this.createError = 'Erreur lors de la création.'; }
    });
  }

  // ---- Modal ----
  openModal(ticket: TicketDto) {
    this.selectedTicket = ticket;
    this.editForm = { description: ticket.description, type: ticket.type, status: ticket.status };
    this.isEditing = false; this.showDeleteConfirm = false; this.modalError = null;
    this.isModalOpen = true;
  }
  closeModal() { this.isModalOpen = false; this.selectedTicket = null; this.showDeleteConfirm = false; this.modalError = null; }
  startEditing() { this.isEditing = true; this.showDeleteConfirm = false; }
  cancelEditing() { this.isEditing = false; this.modalError = null; }

  saveTicket() {
    if (!this.selectedTicket) return;
    this.saveLoading = true; this.modalError = null;
    this.ticketService.updateTicket(this.selectedTicket.id, this.editForm).subscribe({
      next: () => { this.saveLoading = false; this.closeModal(); this.loadTickets(); },
      error: () => { this.saveLoading = false; this.modalError = 'Erreur lors de la modification.'; }
    });
  }

  confirmDelete() { this.showDeleteConfirm = true; }

  deleteTicket() {
    if (!this.selectedTicket) return;
    this.deleteLoading = true;
    this.ticketService.deleteTicket(this.selectedTicket.id).subscribe({
      next: () => { this.deleteLoading = false; this.closeModal(); this.loadTickets(); },
      error: () => { this.deleteLoading = false; this.modalError = 'Erreur lors de la suppression.'; }
    });
  }
}
