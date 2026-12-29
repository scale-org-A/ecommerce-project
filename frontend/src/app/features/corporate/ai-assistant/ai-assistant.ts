import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ChatService } from '../../../core/services/chat.service';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
  loading?: boolean;
}

@Component({
  selector: 'app-ai-assistant',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './ai-assistant.html',
  styleUrl: './ai-assistant.css'
})
export class AiAssistant implements OnInit {
  private chatService = inject(ChatService);
  private cdr = inject(ChangeDetectorRef);

  messages: Message[] = [];
  inputMessage = '';
  isLoading = false;

  suggestedQueries = [
    'What are my top selling products?',
    'Show me order status breakdown',
    'How is my revenue trending?',
    'Which category generates most revenue?',
    'What is my average order value?',
  ];

  ngOnInit(): void {
    this.messages.push({
      role: 'assistant',
      content: `Hello! 👋 I'm your AI store assistant powered by real data.\n\nI can analyze your store's actual performance. Try asking:\n• "What are my top selling products?"\n• "Show me order status breakdown"\n• "How is my revenue trending?"\n• "Which category generates most revenue?"`,
      timestamp: new Date()
    });
  }

  sendMessage(): void {
    const text = this.inputMessage.trim();
    if (!text || this.isLoading) return;

    this.messages.push({ role: 'user', content: text, timestamp: new Date() });
    this.inputMessage = '';
    this.isLoading = true;

    const loadingMsg: Message = { role: 'assistant', content: '', timestamp: new Date(), loading: true };
    this.messages.push(loadingMsg);
    this.scrollToBottom();

    this.chatService.askWithContext(text, 'corporate').subscribe({
      next: (answer) => {
        const idx = this.messages.lastIndexOf(loadingMsg);
        this.messages[idx] = { role: 'assistant', content: answer, timestamp: new Date() };
        this.isLoading = false;
        this.cdr.detectChanges();
        this.scrollToBottom();
      },
      error: () => {
        const idx = this.messages.lastIndexOf(loadingMsg);
        this.messages[idx] = { role: 'assistant', content: 'Sorry, I could not connect to the AI service. Please try again.', timestamp: new Date() };
        this.isLoading = false;
        this.scrollToBottom();
      }
    });
  }

  sendSuggested(query: string): void {
    this.inputMessage = query;
    this.sendMessage();
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  formatMessage(content: string): string {
    return content
      .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      .replace(/\n/g, '<br>');
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = document.querySelector('.chat-messages');
      if (el) el.scrollTop = el.scrollHeight;
    }, 50);
  }
}
