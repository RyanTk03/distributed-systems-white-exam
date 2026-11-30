import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Order, OrderStatus, StoredEvent } from '../model/models';
import { AuthService } from '../services/auth.service';
import { OrderService } from '../services/order.service';
import { EventsTimeline } from '../shared/events-timeline';
import { errorMessage, nextStatuses, statusLabel, statusPill } from '../shared/ui';

/** Étapes "normales" du cycle de vie (affichées comme une frise). */
const FLOW: OrderStatus[] = ['CREEE', 'ACTIVEE', 'EN_PREPARATION', 'EXPEDIEE', 'LIVREE'];

@Component({
  selector: 'app-order-details',
  imports: [DatePipe, DecimalPipe, RouterLink, EventsTimeline],
  templateUrl: './order-details.html',
  styleUrl: './order-details.css',
})
export class OrderDetails {
  private orderService = inject(OrderService);
  protected auth = inject(AuthService);

  /** Paramètre de route :id (withComponentInputBinding). */
  readonly id = input.required<string>();

  protected order = signal<Order | null>(null);
  protected events = signal<StoredEvent[]>([]);
  protected loading = signal(true);
  protected eventsLoading = signal(true);
  protected error = signal('');
  protected actionError = signal('');
  protected changing = signal<OrderStatus | null>(null);

  protected readonly flow = FLOW;
  protected readonly statusLabel = statusLabel;
  protected readonly statusPill = statusPill;

  protected next = computed(() => (this.order() ? nextStatuses(this.order()!.status) : []));
  protected stepIndex = computed(() => FLOW.indexOf(this.order()?.status ?? 'CREEE'));

  constructor() {
    effect(() => this.load(this.id()));
  }

  load(id: string, attempt = 0) {
    this.error.set('');
    this.orderService.getOrder(id).subscribe({
      next: (o) => {
        this.order.set(o);
        this.loading.set(false);
      },
      error: (e) => {
        // Juste après la création, la projection peut ne pas être encore à jour : on réessaie
        if (e?.status === 404 && attempt < 5) {
          setTimeout(() => this.load(id, attempt + 1), 500);
          return;
        }
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
    this.loadEvents(id);
  }

  loadEvents(id: string) {
    this.eventsLoading.set(true);
    this.orderService.getEvents(id).subscribe({
      next: (e) => {
        this.events.set(e);
        this.eventsLoading.set(false);
      },
      error: () => this.eventsLoading.set(false),
    });
  }

  changeStatus(status: OrderStatus) {
    const o = this.order();
    if (!o) return;
    this.changing.set(status);
    this.actionError.set('');
    this.orderService.changeStatus(o.id, status).subscribe({
      next: () => {
        this.changing.set(null);
        setTimeout(() => this.load(o.id), 500);
      },
      error: (e) => {
        this.actionError.set(errorMessage(e));
        this.changing.set(null);
      },
    });
  }

  subtotal(): number {
    return this.order()?.lines.reduce((s, l) => s + l.quantity * l.unitPrice, 0) ?? 0;
  }
}
