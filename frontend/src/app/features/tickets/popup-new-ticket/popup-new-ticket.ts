import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { FormBuilder, FormGroup } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-popup-new-ticket',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatIconModule,
    HttpClientModule,
    ReactiveFormsModule
  ],
  templateUrl: './popup-new-ticket.html',
  styleUrl: './popup-new-ticket.css',
})
export class PopupNewTicket {

  private apiUrl = 'http://localhost:8080/api/test/tickets/add';

  form!: FormGroup;

  constructor(
    public dialogRef: MatDialogRef<PopupNewTicket>,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private http: HttpClient,
    private fb: FormBuilder
  )
  {
    this.form = this.fb.group
    ({
      status: ['PENDING'],
      type: [''],
      motif: [''],
      createDate: [new Date()],
      replyDate: [''],
      authorId: ['1'],
      courseId: ['1']
    });
  }

  close() {
    this.dialogRef.close();
  }

  selectCreneau(item: any) {
    item.selected = !item.selected;
  }

  loadTickets() {
    this.http.get<any[]>(this.apiUrl).subscribe({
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

  ajouterTicket() {

    if (this.form.invalid) {
      return;
    }

    const formValues = this.form.value;

    const ticket = {
      status: formValues.status,
      modification_type: formValues.type,
      description: formValues.description,
      request_reason: formValues.motif,
      createdAt: formValues.createDate,
      reply_date: formValues.replyDate,
      author: { id: formValues.authorId },
      course: { id: formValues.courseId }
    };

    this.http.post<any>('http://localhost:8080/api/test/tickets/add', ticket).subscribe({
      next: (response) => {
      console.log('Ticket ajouté :', response);
      this.dialogRef.close(true);
    },
      error: (err) => {
        console.error('Erreur lors de l\'ajout du ticket', err);
      }
    });
  }

  liste = [
    {jour: 'Lundi', debut: '08:00', fin: '10:00', nomCours: 'Algorithmique', salle: 'A101', groupe: ['Groupe 1', 'Groupe 2'], selected: false},
    {jour: 'Mardi', debut: '10:15', fin: '12:15', nomCours: 'Base de données', salle: 'B202', groupe: ['Groupe 1'], selected: false},
    {jour: 'Mercredi', debut: '13:00', fin: '15:00', nomCours: 'Réseaux', salle: 'C303', groupe: ['Groupe 2'], selected: false},
    {jour: 'Jeudi', debut: '15:15', fin: '17:15', nomCours: 'Systèmes d\'exploitation', salle: 'D404', groupe: ['Groupe 1', 'Groupe 2'], selected: false},
    {jour: 'Vendredi', debut: '08:00', fin: '10:00', nomCours: 'Sécurité informatique', salle: 'E505', groupe: ['Groupe 1'], selected: false},
  ];
}
