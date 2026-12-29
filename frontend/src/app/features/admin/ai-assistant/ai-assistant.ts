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
  selector: 'app-admin-ai-assistant',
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
    'Platform revenue overview',
    'Top performing stores',
    'Order status breakdown',
    'Which category generates most revenue?',
    'What is the average order value?',
  ];

  ngOnInit(): void {
    this.messages.push({
      role: 'assistant',
      content: `Hello Admin! 👋 I have full platform access.\n\nI can analyze platform-wide data. Try asking:\n• "Platform revenue overview"\n• "Top performing stores"\n• "Order status breakdown"\n• "Which category generates most revenue?"`,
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

    this.chatService.askWithContext(text, 'admin').subscribe({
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
