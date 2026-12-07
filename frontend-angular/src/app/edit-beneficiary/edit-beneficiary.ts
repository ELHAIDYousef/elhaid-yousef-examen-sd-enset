import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PersonType } from '../models/beneficiary.model';
import { BeneficiaryService } from '../services/beneficiary.service';

@Component({
  selector: 'app-edit-beneficiary',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: '../new-beneficiary/new-beneficiary.html'
})
export class EditBeneficiary {
  private fb = inject(FormBuilder);
  private beneficiaryService = inject(BeneficiaryService);
  private router = inject(Router);
  private id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  title = 'Modifier le bénéficiaire';
  error = signal('');
  form = this.fb.nonNullable.group({
    lastName: ['', Validators.required],
    firstName: ['', Validators.required],
    rib: ['', [Validators.required, Validators.pattern(/^\d{24}$/)]],
    type: ['PHYSICAL' as PersonType, Validators.required]
  });

  constructor() {
    this.beneficiaryService.getBeneficiary(this.id).subscribe({
      next: (beneficiary) => this.form.patchValue(beneficiary),
      error: (e) => this.error.set(e.status === 404 ? 'Bénéficiaire introuvable' : e.message)
    });
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.beneficiaryService.updateBeneficiary(this.id, this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl('/beneficiaries'),
      error: (e) => this.error.set(typeof e.error === 'string' ? e.error : e.message)
    });
  }
}
