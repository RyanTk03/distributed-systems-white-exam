import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Customer, Order, OrderStatus, Product } from '../model/models';
import { CustomerService } from '../services/customer.service';
import { InventoryService } from '../services/inventory.service';
import { OrderService } from '../services/order.service';
import { errorMessage, isoDate, ORDER_STATUSES, statusLabel, statusPill } from '../shared/ui';

interface LineForm {
  productId: string;
  quantity: number;
  discount: number;
}

@Component({
  selector: 'app-orders',
  imports: [FormsModule, DatePipe, DecimalPipe, RouterLink],
  templateUrl: './orders.html',
  styleUrl: './orders.css',
})
export class Orders {
  private orderService = inject(OrderService);
  private customerService = inject(CustomerService);
  private inventory = inject(InventoryService);
  private router = inject(Router);

  protected orders = signal<Order[]>([]);
  protected loading = signal(true);
  protected error = signal('');
  protected statusFilter = signal<OrderStatus | 'ALL'>('ALL');
  protected search = signal('');

  protected readonly statuses = ORDER_STATUSES;
  protected readonly statusLabel = statusLabel;
  protected readonly statusPill = statusPill;

  // Création d'une commande
  protected showForm = signal(false);
  protected customers = signal<Customer[]>([]);
  protected products = signal<Product[]>([]);
  protected saving = signal(false);
  protected formError = signal('');
  protected customerId = '';
  protected deliveryDate = isoDate(3);
  protected deliveryAddress = '';
  protected lines = signal<LineForm[]>([]);
  protected readonly minDate = isoDate(0);

  protected filtered = computed(() => {
    const status = this.statusFilter();
    const q = this.search().trim().toLowerCase();
    return this.orders().filter(
      (o) => (status === 'ALL' || o.status === status) && (!q || o.customerName.toLowerCase().includes(q) || o.id.includes(q)),
    );
  });

  protected countByStatus = computed(() => {
    const counts: Record<string, number> = {};
    this.orders().forEach((o) => (counts[o.status] = (counts[o.status] ?? 0) + 1));
    return counts;
  });

  /** Seuls les produits disponibles peuvent être commandés. */
  protected availableProducts = computed(() => this.products().filter((p) => p.state === 'DISPONIBLE' && p.quantity > 0));

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.orderService.getOrders().subscribe({
      next: (o) => {
        this.orders.set(o);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  // ---------------- Formulaire ----------------
  openCreate() {
    this.formError.set('');
    this.customerId = '';
    this.deliveryAddress = '';
    this.deliveryDate = isoDate(3);
    this.lines.set([]);
    this.showForm.set(true);
    forkJoin([this.customerService.getCustomers(), this.inventory.getProducts()]).subscribe({
      next: ([customers, products]) => {
        this.customers.set(customers);
        this.products.set(products.sort((a, b) => a.name.localeCompare(b.name)));
        this.customerId = customers[0]?.id ?? '';
        this.onCustomerChange();
        if (this.availableProducts().length) this.addLine();
      },
      error: (e) => this.formError.set(errorMessage(e)),
    });
  }

  onCustomerChange() {
    this.deliveryAddress = this.customers().find((c) => c.id === this.customerId)?.address ?? '';
  }

  addLine() {
    const used = new Set(this.lines().map((l) => l.productId));
    const next = this.availableProducts().find((p) => !used.has(p.id)) ?? this.availableProducts()[0];
    if (next) this.lines.update((l) => [...l, { productId: next.id, quantity: 1, discount: 0 }]);
  }

  removeLine(index: number) {
    this.lines.update((l) => l.filter((_, i) => i !== index));
  }

  product(id: string): Product | undefined {
    return this.products().find((p) => p.id === id);
  }

  lineAmount(line: LineForm): number {
    const price = this.product(line.productId)?.price ?? 0;
    return line.quantity * price * (1 - (line.discount || 0) / 100);
  }

  total(): number {
    return this.lines().reduce((sum, l) => sum + this.lineAmount(l), 0);
  }

  save() {
    this.saving.set(true);
    this.formError.set('');
    this.orderService
      .createOrder({
        customerId: this.customerId,
        deliveryAddress: this.deliveryAddress,
        deliveryDate: this.deliveryDate,
        lines: this.lines().map((l) => ({ productId: l.productId, quantity: +l.quantity, discount: +l.discount || 0 })),
      })
      .subscribe({
        next: (id) => {
          this.saving.set(false);
          this.showForm.set(false);
          // Laisse le temps à la projection (partie Query) de traiter l'événement
          setTimeout(() => this.router.navigate(['/orders', id]), 600);
        },
        error: (e) => {
          this.formError.set(errorMessage(e));
          this.saving.set(false);
        },
      });
  }
}
