import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { TicketPopup } from './ticket-popup/ticket-popup';

@Component({
  selector: 'tickets',
  standalone: true,
  templateUrl: './tickets.html',
  styleUrls: ['./tickets.css'],
  imports: [CommonModule, MatDialogModule],
})
export class Tickets {
  constructor(private dialog: MatDialog) {}

  openPopup(test: any) {
    this.dialog.open(TicketPopup, {
      width: '1000px',
      height: '100vh',
      position: {
        right: '0',
        top: '0',
      },
      panelClass: 'right-dialog',
      data: {
        title: 'Informations du ticket',
        message: 'Voici le contenu de la popup.',
        test: test,
      },
    });
  }

  liste = [
    {
      type: 'Modification créneau TD Algorithmique',
      date: '15/02/2025',
      ref: '#2025-048',
      status: 'En attente',
      creePar: 'Trotobas Quentin',
      dateRetour: '',
      motif:
        "Le changement d'horaire permet à l'élève d'avoir une après-midi de libre pour des activités extrascolaires importantes.",
    },
    {
      type: 'Modification créneau TD Algorithmique',
      date: '10/02/2025',
      ref: '#2025-045',
      status: 'Refusé',
      creePar: 'Doe John',
      dateRetour: '12/02/2025',
      motif:
        "Le créneau demandé entre en conflit avec un autre cours obligatoire pour l'élève, rendant la modification impossible.",
    },
    {
      type: 'Modification créneau TD Algorithmique',
      date: '05/02/2025',
      ref: '#2025-042',
      status: 'En attente',
      creePar: 'Smith Jane',
      dateRetour: '',
      motif:
        "L'élève a un rendez-vous médical important qui ne peut pas être reprogrammé, nécessitant un ajustement temporaire de son emploi du temps.",
    },
    {
      type: 'Modification multiple créneau TD Algorithmique',
      date: '01/02/2025',
      ref: '#2025-039',
      status: 'Refusé',
      creePar: 'Brown Alice',
      dateRetour: '12/01/2025',
      motif:
        'Les modifications demandées affecteraient négativement la dynamique de groupe et la progression pédagogique du TD, rendant leur acceptation impossible.',
    },
    {
      type: 'Reservation d’une salle',
      date: '28/01/2025',
      ref: '#2025-035',
      status: 'Accepté',
      creePar: 'Johnson Bob',
      dateRetour: '30/01/2025',
      motif:
        "La salle demandée est disponible et répond aux besoins spécifiques de l'activité prévue par l'élève.",
    },
  ];
}
