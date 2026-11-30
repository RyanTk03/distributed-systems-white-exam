import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Customer, CustomerRequest, StoredEvent } from '../model/models';
import { AuthService } from '../services/auth.service';
import { CustomerService } from '../services/customer.service';
import { EventsTimeline } from '../shared/events-timeline';
import { errorMessage } from '../shared/ui';

@Component({
  selector: 'app-customers',
  imports: [FormsModule, EventsTimeline],
  templateUrl: './customers.html',
})
export class Customers {
  private customerService = inject(CustomerService);
  protected auth = inject(AuthService);

  protected customers = signal<Customer[]>([]);
  protected loading = signal(true);
  protected error = signal('');
  protected notice = signal('');
  protected search = signal('');

  // Formulaire (création ou modification)
  protected showForm = signal(false);
  protected editingId = signal<string | null>(null);
  protected saving = signal(false);
  protected formError = signal('');
  protected form: CustomerRequest = emptyForm();

  // Historique des événements
  protected historyOf = signal<Customer | null>(null);
  protected events = signal<StoredEvent[]>([]);
  protected eventsLoading = signal(false);

  protected filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    return this.customers().filter(
      (c) => !q || [c.name, c.email, c.address, c.phone, c.id].some((v) => v?.toLowerCase().includes(q)),
    );
  });

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.customerService.getCustomers().subscribe({
      next: (c) => {
        this.customers.set(c);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  openCreate() {
    this.form = emptyForm();
    this.editingId.set(null);
    this.formError.set('');
    this.showForm.set(true);
  }

  openEdit(c: Customer) {
    this.form = { name: c.name, address: c.address, email: c.email, phone: c.phone };
    this.editingId.set(c.id);
    this.formError.set('');
    this.showForm.set(true);
  }

  save() {
    this.saving.set(true);
    this.formError.set('');
    const id = this.editingId();
    const request$ = id ? this.customerService.updateCustomer(id, this.form) : this.customerService.createCustomer(this.form);
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showForm.set(false);
        this.notice.set(id ? 'Client modifié (événement CustomerUpdatedEvent).' : 'Client créé (événement CustomerCreatedEvent).');
        // La projection (partie Query) est mise à jour de façon asynchrone : on relit après un court délai
        setTimeout(() => this.load(), 600);
      },
      error: (e) => {
        this.formError.set(errorMessage(e));
        this.saving.set(false);
      },
    });
  }

  showHistory(c: Customer) {
    this.historyOf.set(c);
    this.events.set([]);
    this.eventsLoading.set(true);
    this.customerService.getEvents(c.id).subscribe({
      next: (e) => {
        this.events.set(e);
        this.eventsLoading.set(false);
      },
      error: () => this.eventsLoading.set(false),
    });
  }
}

function emptyForm(): CustomerRequest {
  return { name: '', address: '', email: '', phone: '' };
}
