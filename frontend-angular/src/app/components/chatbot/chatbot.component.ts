import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';

interface ChatMessage {
  role: 'user' | 'assistant';
  text: string;
}

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chatbot.component.html'
})
export class ChatbotComponent implements OnInit {

  question = '';
  messages: ChatMessage[] = [];
  tools: string[] = [];
  loading = false;
  error = '';

  constructor(private api: BankApiService) {}

  ngOnInit(): void {
    this.api.getMcpTools().subscribe({
      next: (data) => this.tools = data,
      error: () => this.tools = []
    });
  }

  send(): void {
    const trimmed = this.question.trim();
    if (!trimmed || this.loading) {
      return;
    }
    this.error = '';
    this.messages.push({ role: 'user', text: trimmed });
    this.question = '';
    this.loading = true;

    this.api.askChatbot(trimmed).subscribe({
      next: (res) => {
        this.messages.push({ role: 'assistant', text: res.answer });
        this.loading = false;
      },
      error: () => {
        this.error = 'Erreur lors de la communication avec le chatbot.';
        this.loading = false;
      }
    });
  }
}
