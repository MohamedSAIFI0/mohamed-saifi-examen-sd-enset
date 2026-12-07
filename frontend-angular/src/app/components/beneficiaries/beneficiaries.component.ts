import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';
import { Beneficiary, BeneficiaryRequest } from '../../models/bank.models';

@Component({
  selector: 'app-beneficiaries',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './beneficiaries.component.html'
})
export class BeneficiariesComponent implements OnInit {

  beneficiaries: Beneficiary[] = [];
  form: BeneficiaryRequest = {
    nom: '',
    prenom: '',
    rib: '',
    typePersonne: 'PHYSIQUE'
  };
  message = '';
  error = '';
  loading = false;

  constructor(private api: BankApiService) {}

  ngOnInit(): void {
    this.loadBeneficiaries();
  }

  loadBeneficiaries(): void {
    this.api.getBeneficiaries().subscribe({
      next: (data) => this.beneficiaries = data,
      error: () => this.error = 'Impossible de charger les beneficiaires.'
    });
  }

  onSubmit(): void {
    this.message = '';
    this.error = '';
    this.loading = true;
    this.api.addBeneficiary(this.form).subscribe({
      next: (id) => {
        this.message = 'Beneficiaire ajoute avec succes (' + id + ').';
        this.form = { nom: '', prenom: '', rib: '', typePersonne: 'PHYSIQUE' };
        this.loading = false;
        setTimeout(() => this.loadBeneficiaries(), 300);
      },
      error: (err) => {
        this.error = typeof err.error === 'string' && err.error ? err.error : 'Erreur lors de la creation.';
        this.loading = false;
      }
    });
  }

  delete(id: string): void {
    this.message = '';
    this.error = '';
    this.api.deleteBeneficiary(id).subscribe({
      next: () => {
        this.message = 'Beneficiaire supprime.';
        setTimeout(() => this.loadBeneficiaries(), 300);
      },
      error: () => this.error = 'Erreur lors de la suppression.'
    });
  }
}
