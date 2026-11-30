import { Component, input } from '@angular/core';
import { DatePipe, JsonPipe } from '@angular/common';
import { StoredEvent } from '../model/models';

/** Affiche l'historique des événements d'un agrégat, lu dans l'Event Store (Axon Server). */
@Component({
  selector: 'app-events-timeline',
  imports: [DatePipe, JsonPipe],
  template: `
    @if (loading()) {
      <p class="muted"><span class="spin"></span> Lecture de l'Event Store…</p>
    } @else if (events().length === 0) {
      <p class="muted">Aucun événement.</p>
    } @else {
      <ol class="timeline">
        @for (e of events(); track e.sequence) {
          <li [attr.data-seq]="e.sequence">
            <div class="ev-head">
              <span>{{ e.type }}</span>
              <span class="muted">{{ e.timestamp | date: 'dd/MM/yyyy HH:mm:ss' }}</span>
            </div>
            <pre>{{ e.payload | json }}</pre>
          </li>
        }
      </ol>
    }
  `,
})
export class EventsTimeline {
  readonly events = input<StoredEvent[]>([]);
  readonly loading = input(false);
}
