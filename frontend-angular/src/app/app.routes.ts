import { Routes } from '@angular/router';
import { BeneficiariesComponent } from './components/beneficiaries/beneficiaries.component';
import { TransfersComponent } from './components/transfers/transfers.component';
import { ChatbotComponent } from './components/chatbot/chatbot.component';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaries', pathMatch: 'full' },
  { path: 'beneficiaries', component: BeneficiariesComponent },
  { path: 'transfers', component: TransfersComponent },
  { path: 'chatbot', component: ChatbotComponent }
];
