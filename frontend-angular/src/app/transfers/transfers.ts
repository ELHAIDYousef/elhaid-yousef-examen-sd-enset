import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Beneficiary } from '../models/beneficiary.model';
import { Transfer, TransferStatus } from '../models/transfer.model';
import { BeneficiaryService } from '../services/beneficiary.service';
import { TransferService } from '../services/transfer.service';

@Component({
  selector: 'app-transfers',
  imports: [RouterLink, DatePipe, DecimalPipe],
  templateUrl: './transfers.html'
})
export class Transfers {
  private transferService = inject(TransferService);
  private beneficiaryService = inject(BeneficiaryService);

  transfers = signal<Transfer[]>([]);
  beneficiaries = signal<Map<string, Beneficiary>>(new Map());
  error = signal('');
  statuses: TransferStatus[] = ['PENDING', 'EXECUTED', 'REJECTED', 'CANCELED'];
  filter: TransferStatus | '' = '';

  constructor() {
    this.beneficiaryService.getBeneficiaries().subscribe((list) =>
      this.beneficiaries.set(new Map(list.map((b) => [b.id!, b])))
    );
    this.load();
  }

  load() {
    const request = this.filter
      ? this.transferService.getTransfersByStatus(this.filter)
      : this.transferService.getTransfers();
    request.subscribe({
      next: (data) => this.transfers.set(data),
      error: (e) => this.error.set(e.message)
    });
  }

  onFilter(value: string) {
    this.filter = value as TransferStatus | '';
    this.load();
  }

  beneficiaryName(id: string): string {
    const b = this.beneficiaries().get(id);
    return b ? `${b.firstName} ${b.lastName}` : id;
  }

  badge(status: TransferStatus): string {
    return { PENDING: 'bg-warning text-dark', EXECUTED: 'bg-success', REJECTED: 'bg-danger', CANCELED: 'bg-secondary' }[status];
  }

  canExecute(t: Transfer) {
    return t.status === 'PENDING';
  }

  canReject(t: Transfer) {
    return t.status === 'PENDING';
  }

  canCancel(t: Transfer) {
    return t.status === 'PENDING' && t.type === 'NORMAL';
  }

  change(t: Transfer, status: TransferStatus) {
    this.error.set('');
    this.transferService.updateStatus(t.id, status).subscribe({
      next: () => setTimeout(() => this.load(), 400),
      error: (e) => this.error.set(typeof e.error === 'string' ? e.error : e.message)
    });
  }
}
