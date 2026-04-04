import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { FormBuilder, FormGroup } from '@angular/forms';
import { ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../../services/auth.service';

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
    private fb: FormBuilder,
    private authService: AuthService
  )
  {
    const currentUserId = this.authService.getUserId();
    this.form = this.fb.group
    ({
      status: ['PENDING'],
      type: [''],
      motif: [''],
      createDate: [new Date()],
      replyDate: [''],
      authorId: [currentUserId ? currentUserId.toString() : ''],
      courseId: ['1'],
      date: [''],
      creneau: [''],
      dateDebut: [''],
      dateFin: ['']
    });
  }

  ngOnInit(): void {
    this.form.get('type')?.valueChanges.subscribe(() => {
      this.resetListes();
    });
  }

  resetListes(): void {
    this.listeToMove = [];
    this.listeMoveTo = [];

    this.form.patchValue({
      date: null,
      creneau: null,
      dateDebut: null,
      dateFin: null
    }, { emitEvent: false });
  }

  close() {
    this.dialogRef.close();
  }

  shouldShowCreneauAModifier(): boolean {
    const t = this.form.value.type;
    return t === 'RESCHEDULING' || t === 'DESCHEDULING' || t === 'ROOM_CHANGE';
  }

  shouldShowHorraireDisponible(): boolean {
    return this.form.value.type === 'RESCHEDULING' || this.form.value.type === 'SCHEDULING' || this.form.value.type === 'ROOM_CHANGE';
  }

  selectCreneau(item: any) {
    this.listeToMove.forEach(el => el.selected = false);

    item.selected = true;
  }

  selectSlot(item: any) {
    this.listeMoveTo.forEach(el => el.selected = false);

    item.selected = true;
  }

  loadTickets() {
    this.http.get<any[]>(this.apiUrl).subscribe({
      next: (data) => {
        this.listeToMove = data.map(ticket => ({
          ...ticket,
          visible: true
        }));
        console.log('Tickets récupérés :', this.listeToMove);
      },
      error: (err) => {
        console.error('Erreur lors de la récupération des tickets', err);
      }
    });
  }

  ajouterTicket() {
    if (this.form.invalid) return;

    const formValues = this.form.value;

    const selectedFrom = this.listeToMove.find(item => item.selected);
    const selectedTo = this.listeMoveTo.find(item => item.selected);

    const ticket: any = {
      status: formValues.status,
      modificationType: formValues.type,
      request_reason: formValues.motif,
      createdAt: formValues.createDate,
      reply_date: formValues.replyDate,
      author: { id: formValues.authorId },
      courseFrom: null,
      courseToDelete: null,
      courseToChangeRoom: null,
      date_to_start: null,
      date_to_end: null,
      courseToCreate: null,
      location: null
    };

    switch (formValues.type) {
      case 'RESCHEDULING':
        if (selectedFrom) ticket.courseFrom = { id: selectedFrom.id };
        if (selectedTo) {
          ticket.date_to_start = selectedTo.start;
          ticket.date_to_end = selectedTo.end;
        }
        break;

      case 'DESCHEDULING':
        if (selectedFrom) ticket.courseToDelete = { id: selectedFrom.id };
        break;

      case 'ROOM_CHANGE':
        if (selectedFrom) ticket.courseToChangeRoom = { id: selectedFrom.id };
        if (selectedTo) ticket.location = { id: selectedTo.locationId };
        break;

      case 'SCHEDULING':
        if (selectedTo) {
          ticket.courseToCreate = { id: selectedTo.locationId };
        }
        break;

      default:
        break;
    }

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

  getHoursFromCreneau(creneau: string) {
    const mapping: any = {
      '8H-10H': ['08:00:00', '10:00:00'],
      '10H-12H': ['10:00:00', '12:00:00'],
      '14H-16H': ['14:00:00', '16:00:00'],
      '16H-18H': ['16:00:00', '18:00:00']
    };
    return mapping[creneau] || ['00:00:00', '00:00:00'];
  }

  onCreneauChange() {

    const type = this.form.value.type;
    const date = this.form.value.date;
    const creneau = this.form.value.creneau;

    if (!date || !creneau) return;

    const [startTime, endTime] = this.getHoursFromCreneau(creneau);
    const userId = this.authService.getUserId();

    if (!userId) {
      console.error('Utilisateur non connecté: impossible de filtrer les cours');
      this.listeToMove = [];
      return;
    }

    if (type === 'ROOM_CHANGE') {

      const startISO = `${date}`;
      const endISO = `${date}`;

      const url = `http://localhost:8080/api/timetable/free-slots-by-room?start=${startISO}&end=${endISO}&startTime=${startTime}&endTime=${endTime}`;

      this.http.get<any[]>(url).subscribe({
        next: (data) => {
          console.log('Salles libres :', data);
          this.listeMoveTo = data.map(item => ({
            ...item,
            selected: false
          }));
        },
        error: (err) => console.error('Erreur ROOM_CHANGE :', err)
      });

      //return;
    }
    const startISO = `${date}T${startTime}Z`;
    const endISO = `${date}T${endTime}Z`;

    const url = `http://localhost:8080/api/timetable/by-period?start=${startISO}&end=${endISO}&userId=${userId}`;

    this.http.get<any[]>(url).subscribe({
      next: (data) => {
        console.log('Horaires trouvés :', data);
        this.listeToMove = data.map(item => ({
          ...item,
          selected: false
        }));
      },
      error: (err) => console.error('Erreur API horaires :', err)
    });
  }

  getFreeSlots() {
    const start = this.form.value.dateDebut;
    const end = this.form.value.dateFin;

    if (!start || !end) return;

    const url = `http://localhost:8080/api/timetable/free-slots-by-room?start=${start}&end=${end}`;

    this.http.get<any[]>(url).subscribe({
      next: (data) => {
        console.log('Créneaux libres :', data);
        this.listeMoveTo = data.map(item => ({ ...item, selected: false }));
      },
      error: (err) => console.error('Erreur API créneaux libres :', err)
    });
  }

  listeToMove: any[] = [];
  listeMoveTo: any[] = [];
}
