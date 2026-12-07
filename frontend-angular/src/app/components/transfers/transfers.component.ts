import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';
import { Beneficiary, Transfer, TransferRequest, TransferStatus } from '../../models/bank.models';

@Component({
  selector: 'app-transfers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfers.component.html'
})
export class TransfersComponent implements OnInit {

  transfers: Transfer[] = [];
  beneficiaries: Beneficiary[] = [];
  form: TransferRequest = {
    beneficiaryId: '',
    ribCompteDebite: '007780000123456789012345',
    montant: 200,
    description: '',
    type: 'NORMAL'
  };
  message = '';
  error = '';
  loading = false;

  constructor(private api: BankApiService) {}

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.api.getBeneficiaries().subscribe({
      next: (data) => {
        this.beneficiaries = data;
        if (!this.form.beneficiaryId && data.length > 0) {
          this.form.beneficiaryId = data[0].id;
        }
      }
    });
    this.api.getTransfers().subscribe({
      next: (data) => this.transfers = data,
      error: () => this.error = 'Impossible de charger les virements.'
    });
  }

  onSubmit(): void {
    this.message = '';
    this.error = '';
    this.loading = true;
    this.api.createTransfer(this.form).subscribe({
      next: (id) => {
        this.message = 'Virement cree (' + id + ').';
        this.form.description = '';
        this.loading = false;
        setTimeout(() => this.loadAll(), 300);
      },
      error: (err) => {
        this.error = typeof err.error === 'string' && err.error ? err.error : 'Erreur lors du virement.';
        this.loading = false;
      }
    });
  }

  changeStatus(id: string, statut: TransferStatus): void {
    this.message = '';
    this.error = '';
    this.api.updateTransferStatus(id, statut).subscribe({
      next: () => {
        this.message = 'Statut mis a jour vers ' + statut + '.';
        setTimeout(() => this.loadAll(), 300);
      },
      error: (err) => {
        this.error = typeof err.error === 'string' && err.error ? err.error : 'Transition non autorisee.';
      }
    });
  }
}
