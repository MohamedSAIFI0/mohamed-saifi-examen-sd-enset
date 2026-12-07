import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Beneficiary,
  BeneficiaryRequest,
  ChatResponse,
  Transfer,
  TransferRequest,
  TransferStatus
} from '../models/bank.models';

@Injectable({
  providedIn: 'root'
})
export class BankApiService {

  private readonly gatewayUrl = 'http://localhost:8880';

  constructor(private http: HttpClient) {}

  getBeneficiaries(): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.gatewayUrl}/query/beneficiaries/all`);
  }

  addBeneficiary(data: BeneficiaryRequest): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/commands/beneficiaries/add`, data, { responseType: 'text' });
  }

  deleteBeneficiary(id: string): Observable<string> {
    return this.http.delete(`${this.gatewayUrl}/commands/beneficiaries/delete/${id}`, { responseType: 'text' });
  }

  getTransfers(): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.gatewayUrl}/query/transfers/all`);
  }

  createTransfer(data: TransferRequest): Observable<string> {
    return this.http.post(`${this.gatewayUrl}/commands/transfers/add`, data, { responseType: 'text' });
  }

  updateTransferStatus(id: string, statut: TransferStatus): Observable<string> {
    return this.http.put(
      `${this.gatewayUrl}/commands/transfers/status/${id}`,
      { statut },
      { responseType: 'text' }
    );
  }

  getMcpTools(): Observable<string[]> {
    return this.http.get<string[]>(`${this.gatewayUrl}/api/chat/tools`);
  }

  askChatbot(question: string): Observable<ChatResponse> {
    return this.http.post<ChatResponse>(`${this.gatewayUrl}/api/chat`, { question });
  }
}
