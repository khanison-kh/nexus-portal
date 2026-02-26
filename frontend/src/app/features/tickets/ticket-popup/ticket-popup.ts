
import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'ticket-popup',
  standalone: true,

  imports: [MatDialogModule, MatIconModule, CommonModule],
  templateUrl: 'ticket-popup.html',
  styleUrl: './ticket-popup.css',
})
export class TicketPopup {
  constructor(
    private http: HttpClient,
    public dialogRef: MatDialogRef<TicketPopup>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {}

  close() {
    this.dialogRef.close();
  }

  deleteTicket(id: number) {
      this.http.delete(`http://localhost:8080/api/test/tickets/${id}`)
        .subscribe({
          next: () => {
            this.dialogRef.close(true);
          },
          error: (err) => {
            console.error(err);
            alert('Erreur lors de la suppression du ticket.');
          }
        });
  }
}
