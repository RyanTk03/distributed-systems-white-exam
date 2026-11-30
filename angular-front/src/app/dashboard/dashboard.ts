import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { retry, timer } from 'rxjs';
import { AnalyticsSnapshot, Order, OrderStatus, WindowStats } from '../model/models';
import { AnalyticsService } from '../services/analytics.service';
import { AuthService } from '../services/auth.service';
import { OrderService } from '../services/order.service';
import { errorMessage, ORDER_STATUSES, statusLabel, statusPill } from '../shared/ui';

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe, DatePipe, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private analytics = inject(AnalyticsService);
  private orderService = inject(OrderService);
  protected auth = inject(AuthService);
  private destroyRef = inject(DestroyRef);

  protected snapshot = signal<AnalyticsSnapshot | null>(null);
  protected connected = signal(false);
  protected streamError = signal('');
  protected orders = signal<Order[]>([]);
  protected simulating = signal(false);
  protected notice = signal('');

  protected readonly statusLabel = statusLabel;
  protected readonly statusPill = statusPill;

  /** Fenêtres terminées (la courante est encore en cours de remplissage). */
  protected windows = computed<WindowStats[]>(() => this.snapshot()?.windows ?? []);
  protected current = computed(() => this.snapshot()?.current ?? null);
  protected minuteCount = computed(() => this.windows().reduce((s, w) => s + w.count, 0));
  protected minuteTotal = computed(() => this.windows().reduce((s, w) => s + w.total, 0));
  protected maxCount = computed(() => Math.max(1, ...this.windows().map((w) => w.count)));
  protected history = computed(() => [...this.windows()].reverse());

  /** Répartition des commandes par statut (partie Query d'order-service). */
  protected byStatus = computed(() =>
    ORDER_STATUSES.map((s: OrderStatus) => ({ status: s, count: this.orders().filter((o) => o.status === s).length })),
  );
  protected revenue = computed(() =>
    this.orders()
      .filter((o) => o.status !== 'ABANDONNEE')
      .reduce((sum, o) => sum + o.total, 0),
  );
  protected latest = computed(() => this.orders().slice(0, 5));

  constructor() {
    // Flux SSE : reconnexion automatique toutes les 3 s en cas de coupure
    this.analytics
      .stream()
      .pipe(
        retry({
          delay: (err) => {
            this.connected.set(false);
            this.streamError.set(errorMessage(err));
            return timer(3000);
          },
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((s) => {
        this.snapshot.set(s);
        this.connected.set(true);
        this.streamError.set('');
      });

    this.loadOrders();
    // Les commandes (partie Query) sont rafraîchies toutes les 10 s
    timer(10000, 10000)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.loadOrders());
  }

  loadOrders() {
    this.orderService.getOrders().subscribe({ next: (o) => this.orders.set(o), error: () => {} });
  }

  barHeight(w: WindowStats): string {
    return `${Math.max(w.count > 0 ? 6 : 2, (w.count / this.maxCount()) * 100)}%`;
  }

  simulate() {
    this.simulating.set(true);
    this.analytics.simulate(30).subscribe({
      next: (r) => {
        this.notice.set(`${r.published} commandes de test publiées dans le topic Kafka « ${r.topic} » (sur ~10 s).`);
        this.simulating.set(false);
      },
      error: (e) => {
        this.notice.set(errorMessage(e));
        this.simulating.set(false);
      },
    });
  }
}
