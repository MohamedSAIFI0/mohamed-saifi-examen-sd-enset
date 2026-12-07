export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANTANE';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  typePersonne: PersonType;
  createdAt?: string;
}

export interface BeneficiaryRequest {
  nom: string;
  prenom: string;
  rib: string;
  typePersonne: PersonType;
}

export interface Transfer {
  id: string;
  beneficiaryId: string;
  ribCompteDebite: string;
  montant: number;
  description: string;
  date?: string;
  type: TransferType;
  statut: TransferStatus;
}

export interface TransferRequest {
  beneficiaryId: string;
  ribCompteDebite: string;
  montant: number;
  description: string;
  type: TransferType;
}

export interface ChatResponse {
  question: string;
  answer: string;
}
