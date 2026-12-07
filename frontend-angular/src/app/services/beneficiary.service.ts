import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Beneficiary } from '../models/beneficiary.model';

@Injectable({ providedIn: 'root' })
export class BeneficiaryService {
  private http = inject(HttpClient);
  private host = 'http://localhost:8888';

  getBeneficiaries(): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.host}/query/beneficiaries`);
  }

  searchBeneficiaries(keyword: string): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.host}/query/beneficiaries/search`, { params: { keyword } });
  }

  getBeneficiary(id: string): Observable<Beneficiary> {
    return this.http.get<Beneficiary>(`${this.host}/query/beneficiaries/${id}`);
  }

  createBeneficiary(beneficiary: Beneficiary): Observable<string> {
    return this.http.post(`${this.host}/commands/beneficiaries/create`, beneficiary, { responseType: 'text' });
  }

  updateBeneficiary(id: string, beneficiary: Beneficiary): Observable<string> {
    return this.http.put(`${this.host}/commands/beneficiaries/update/${id}`, beneficiary, { responseType: 'text' });
  }

  deleteBeneficiary(id: string): Observable<string> {
    return this.http.delete(`${this.host}/commands/beneficiaries/delete/${id}`, { responseType: 'text' });
  }
}
