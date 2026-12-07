import { DatePipe, DecimalPipe, JsonPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Transfer, TransferEvent } from '../models/transfer.model';
import { TransferService } from '../services/transfer.service';

@Component({
  selector: 'app-transfer-details',
  imports: [RouterLink, DatePipe, DecimalPipe, JsonPipe],
  templateUrl: './transfer-details.html'
})
export class TransferDetails {
  private transferService = inject(TransferService);
  private id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  transfer = signal<Transfer | null>(null);
  events = signal<TransferEvent[]>([]);
  error = signal('');

  constructor() {
    this.transferService.getTransfer(this.id).subscribe({
      next: (t) => this.transfer.set(t),
      error: (e) => this.error.set(e.status === 404 ? 'Virement introuvable' : e.message)
    });
    this.transferService.getEvents(this.id).subscribe({
      next: (list) => this.events.set(list),
      error: (e) => this.error.set(e.message)
    });
  }

  eventName(event: TransferEvent): string {
    return event.payloadType.split('.').pop() ?? event.payloadType;
  }
}
