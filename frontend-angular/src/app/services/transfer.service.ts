import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { NewTransfer, Transfer, TransferEvent, TransferStatus } from '../models/transfer.model';

@Injectable({ providedIn: 'root' })
export class TransferService {
  private http = inject(HttpClient);
  private host = 'http://localhost:8888';

  getTransfers(): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.host}/query/transfers`);
  }

  getTransfersByStatus(status: TransferStatus): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.host}/query/transfers/status/${status}`);
  }

  getTransfer(id: string): Observable<Transfer> {
    return this.http.get<Transfer>(`${this.host}/query/transfers/${id}`);
  }

  getEvents(id: string): Observable<TransferEvent[]> {
    return this.http.get<TransferEvent[]>(`${this.host}/commands/transfers/events/${id}`);
  }

  createTransfer(transfer: NewTransfer): Observable<string> {
    return this.http.post(`${this.host}/commands/transfers/create`, transfer, { responseType: 'text' });
  }

  updateStatus(id: string, status: TransferStatus): Observable<string> {
    return this.http.put(`${this.host}/commands/transfers/status/${id}`, { status }, { responseType: 'text' });
  }
}
