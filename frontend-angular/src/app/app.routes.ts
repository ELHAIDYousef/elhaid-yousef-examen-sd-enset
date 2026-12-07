import { Routes } from '@angular/router';
import { Beneficiaries } from './beneficiaries/beneficiaries';
import { NewBeneficiary } from './new-beneficiary/new-beneficiary';
import { EditBeneficiary } from './edit-beneficiary/edit-beneficiary';
import { Transfers } from './transfers/transfers';
import { NewTransfer } from './new-transfer/new-transfer';
import { TransferDetails } from './transfer-details/transfer-details';
import { Chatbot } from './chatbot/chatbot';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaries', pathMatch: 'full' },
  { path: 'beneficiaries', component: Beneficiaries },
  { path: 'beneficiaries/new', component: NewBeneficiary },
  { path: 'beneficiaries/edit/:id', component: EditBeneficiary },
  { path: 'transfers', component: Transfers },
  { path: 'transfers/new', component: NewTransfer },
  { path: 'transfers/:id', component: TransferDetails },
  { path: 'chatbot', component: Chatbot }
];
