import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Beneficiary } from '../models/beneficiary.model';
import { BeneficiaryService } from '../services/beneficiary.service';

@Component({
  selector: 'app-beneficiaries',
  imports: [RouterLink],
  templateUrl: './beneficiaries.html'
})
export class Beneficiaries {
  private beneficiaryService = inject(BeneficiaryService);
  beneficiaries = signal<Beneficiary[]>([]);
  error = signal('');
  keyword = '';

  constructor() {
    this.load();
  }

  load() {
    const request = this.keyword.trim()
      ? this.beneficiaryService.searchBeneficiaries(this.keyword.trim())
      : this.beneficiaryService.getBeneficiaries();
    request.subscribe({
      next: (data) => this.beneficiaries.set(data),
      error: (e) => this.error.set(e.message)
    });
  }

  onSearch(value: string) {
    this.keyword = value;
    this.load();
  }

  remove(beneficiary: Beneficiary) {
    if (!confirm(`Supprimer le bénéficiaire ${beneficiary.firstName} ${beneficiary.lastName} ?`)) return;
    this.beneficiaryService.deleteBeneficiary(beneficiary.id!).subscribe({
      next: () => setTimeout(() => this.load(), 400),
      error: (e) => this.error.set(typeof e.error === 'string' ? e.error : e.message)
    });
  }
}
