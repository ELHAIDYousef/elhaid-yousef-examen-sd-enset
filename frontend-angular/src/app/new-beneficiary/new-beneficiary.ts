import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { PersonType } from '../models/beneficiary.model';
import { BeneficiaryService } from '../services/beneficiary.service';

@Component({
  selector: 'app-new-beneficiary',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './new-beneficiary.html'
})
export class NewBeneficiary {
  private fb = inject(FormBuilder);
  private beneficiaryService = inject(BeneficiaryService);
  private router = inject(Router);

  title = 'Nouveau bénéficiaire';
  error = signal('');
  form = this.fb.nonNullable.group({
    lastName: ['', Validators.required],
    firstName: ['', Validators.required],
    rib: ['', [Validators.required, Validators.pattern(/^\d{24}$/)]],
    type: ['PHYSICAL' as PersonType, Validators.required]
  });

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.beneficiaryService.createBeneficiary(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/beneficiaries'),
      error: (e) => this.error.set(typeof e.error === 'string' ? e.error : e.message)
    });
  }
}
