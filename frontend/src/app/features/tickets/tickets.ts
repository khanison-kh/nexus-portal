import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { TicketPopup } from './ticket-popup/ticket-popup';
import { PopupNewTicket } from './popup-new-ticket/popup-new-ticket';
import { HttpClient, HttpParams } from '@angular/common/http';

@Component({
  selector: 'gestion-ticket',
  standalone: true,
  templateUrl: './tickets.html',
  styleUrls: ['./tickets.css'],
  imports: [CommonModule, MatDialogModule]
})
export class GestionTicket implements OnInit {
  private readonly apiUrl = 'http://localhost:8080/api/test/tickets/all';
  liste: any[] = [];


  constructor(
    private dialog: MatDialog,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(filtre: 'total' | 'PENDING' | 'APPROVED' | 'REJECTED' = 'total') {
    let params = {};
    if (filtre !== 'total') {
      params = { status: filtre };
    }

    this.http.get<any[]>(this.apiUrl, { params }).subscribe({
      next: (data) => {
        this.liste = data.map(ticket => ({
          ...ticket,
          visible: true
        }));
        console.log('Tickets récupérés :', this.liste);
      },
      error: (err) => {
        console.error('Erreur lors de la récupération des tickets', err);
      }
    });
  }

  get totalCount(): number {
    return this.liste.length;
  }

  get pendingCount(): number {
    return this.liste.filter(t => t.status === 'PENDING').length;
  }

  get approvedCount(): number {
    return this.liste.filter(t => t.status === 'APPROVED').length;
  }

  get rejectedCount(): number {
    return this.liste.filter(t => t.status === 'REJECTED').length;
  }

  openPopupTicket(value: any) {
    console.log('Ouverture de la popup pour le ticket :', value);
    const dialogRef = this.dialog.open(TicketPopup, {
      width: '1000px',
      height: '100vh',
      position: {
        right: '0',
        top: '0'
      },
      panelClass: 'right-dialog',
      data: { value }
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result === true) {
        this.loadTickets();
      }
    });
  }

  filtreActif: 'total' | 'PENDING' | 'APPROVED' | 'REJECTED' = 'total';

  changerFiltre(filtre: 'total' | 'PENDING' | 'APPROVED' | 'REJECTED') {
    this.filtreActif = filtre;
    this.loadTickets(filtre);
  }

  openPopupNewTicket() {
    const dialogRef = this.dialog.open(PopupNewTicket, {
      width: '75%',
      maxWidth: 'none',
      height: '85%',
      data: {
        title: 'Informations du ticket',
        message: 'Voici le contenu de la popup.'
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        console.log('Popup fermée avec succès, on recharge les tickets', result);
        this.loadTickets();
      }
    });
  }

  get hasVisibleTickets(): boolean {
    return this.liste?.some(item => item.visible);
  }
}
