/**
 * STOMP over SockJS — bağımlılıklar: `@stomp/stompjs`, `sockjs-client` (package.json).
 * Sunucu `/ws` endpoint'i, `/topic/activity` yayını.
 */
import { Injectable } from '@angular/core';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class WebSocketService {
  private client: Client | null = null;
  private activitySubject = new Subject<any>();

  activity$ = this.activitySubject.asObservable();

  connect(): void {
    this.client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        console.log('WebSocket connected');
        this.client?.subscribe('/topic/activity', (message: IMessage) => {
          try {
            const data = JSON.parse(message.body);
            this.activitySubject.next(data);
          } catch {
            this.activitySubject.next(message.body);
          }
        });
      },
      onDisconnect: () => {
        console.log('WebSocket disconnected');
      }
    });
    this.client.activate();
  }

  disconnect(): void {
    this.client?.deactivate();
  }
}
