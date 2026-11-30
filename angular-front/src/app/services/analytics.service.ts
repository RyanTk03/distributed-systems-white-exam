import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AnalyticsSnapshot } from '../model/models';
import { ANALYTICS_SERVICE_URL } from './api.config';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  /**
   * Flux temps réel (Server-Sent Events) de analytics-service.
   * L'API EventSource du navigateur ne permet pas d'envoyer l'en-tête Authorization :
   * on lit donc le flux avec fetch() et on découpe nous-mêmes les messages "data: ...".
   */
  stream(): Observable<AnalyticsSnapshot> {
    return new Observable<AnalyticsSnapshot>((subscriber) => {
      const controller = new AbortController();
      fetch(`${ANALYTICS_SERVICE_URL}/analytics/stream`, {
        headers: { Authorization: `Bearer ${this.auth.token()}`, Accept: 'text/event-stream' },
        signal: controller.signal,
      })
        .then(async (response) => {
          if (response.status === 401) this.auth.logout(true);
          if (!response.ok || !response.body) throw new Error(`HTTP ${response.status}`);
          const reader = response.body.pipeThrough(new TextDecoderStream()).getReader();
          let buffer = '';
          for (;;) {
            const { value, done } = await reader.read();
            if (done) break;
            buffer += value.replace(/\r/g, '');
            // Un message SSE se termine par une ligne vide
            let end: number;
            while ((end = buffer.indexOf('\n\n')) >= 0) {
              const message = buffer.slice(0, end);
              buffer = buffer.slice(end + 2);
              const data = message
                .split('\n')
                .filter((line) => line.startsWith('data:'))
                .map((line) => line.slice(5))
                .join('\n');
              if (data.trim()) subscriber.next(JSON.parse(data) as AnalyticsSnapshot);
            }
          }
          subscriber.complete();
        })
        .catch((error) => {
          if (!controller.signal.aborted) subscriber.error(error);
        });
      return () => controller.abort();
    });
  }

  /** ADMIN : publie N commandes de TEST dans le topic Kafka "orders". */
  simulate(count = 30): Observable<{ published: number; topic: string }> {
    return this.http.post<{ published: number; topic: string }>(`${ANALYTICS_SERVICE_URL}/analytics/simulate?count=${count}`, {});
  }
}
