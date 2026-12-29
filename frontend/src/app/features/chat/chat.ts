import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ChatService } from '../../core/services/chat.service';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
  loading?: boolean;
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './chat.html',
  styleUrl: './chat.css'
})
export class Chat implements OnInit {
  private chatService = inject(ChatService);
  private cdr = inject(ChangeDetectorRef);

  messages: Message[] = [];
  inputMessage = '';
  isLoading = false;

  suggestedQueries = [
    'What are my recent orders?',
    'How much have I spent in total?',
    'Which category do I shop most?',
    'Show my order status breakdown',
    'What is my most expensive order?',
  ];

  ngOnInit(): void {
    this.messages.push({
      role: 'assistant',
      content: `Hello! 👋 I'm your personal shopping assistant.\n\nI can only see your own orders and spending data. Try asking:\n• "What are my recent orders?"\n• "How much have I spent in total?"\n• "Which category do I shop most?"`,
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

    this.chatService.askWithContext(text, 'individual').subscribe({
      next: (answer) => {
        const idx = this.messages.lastIndexOf(loadingMsg);
        this.messages[idx] = { role: 'assistant', content: answer, timestamp: new Date() };
        this.isLoading = false;
        this.cdr.detectChanges();
        this.scrollToBottom();
      },
      error: () => {
        const idx = this.messages.lastIndexOf(loadingMsg);
        this.messages[idx] = { role: 'assistant', content: 'Sorry, I could not connect to the AI service.', timestamp: new Date() };
        this.isLoading = false;
        this.cdr.detectChanges();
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
