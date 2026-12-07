import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Beneficiary } from '../models/beneficiary.model';
import { TransferType } from '../models/transfer.model';
import { BeneficiaryService } from '../services/beneficiary.service';
import { TransferService } from '../services/transfer.service';

@Component({
  selector: 'app-new-transfer',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './new-transfer.html'
})
export class NewTransfer {
  private fb = inject(FormBuilder);
  private transferService = inject(TransferService);
  private beneficiaryService = inject(BeneficiaryService);
  private router = inject(Router);

  beneficiaries = signal<Beneficiary[]>([]);
  error = signal('');
  form = this.fb.nonNullable.group({
    beneficiaryId: ['', Validators.required],
    sourceRib: ['', [Validators.required, Validators.pattern(/^\d{24}$/)]],
    amount: [0, [Validators.required, Validators.min(100.01)]],
    description: [''],
    type: ['NORMAL' as TransferType, Validators.required]
  });

  constructor() {
    this.beneficiaryService.getBeneficiaries().subscribe((list) => this.beneficiaries.set(list));
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.transferService.createTransfer(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/transfers'),
      error: (e) => this.error.set(typeof e.error === 'string' ? e.error : e.message)
    });
  }
}
