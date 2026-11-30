import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Customer, CustomerRequest, StoredEvent } from '../model/models';
import { CUSTOMER_SERVICE_URL } from './api.config';

/** customer-service : /queries (lecture) et /commands (écriture) sont deux API distinctes (CQRS). */
@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);

  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${CUSTOMER_SERVICE_URL}/queries/customers`);
  }

  getCustomer(id: string): Observable<Customer> {
    return this.http.get<Customer>(`${CUSTOMER_SERVICE_URL}/queries/customers/${id}`);
  }

  /** Renvoie l'identifiant du client créé. */
  createCustomer(request: CustomerRequest): Observable<string> {
    return this.http.post(`${CUSTOMER_SERVICE_URL}/commands/customers`, request, { responseType: 'text' });
  }

  updateCustomer(id: string, request: CustomerRequest): Observable<unknown> {
    return this.http.put(`${CUSTOMER_SERVICE_URL}/commands/customers/${id}`, request);
  }

  getEvents(id: string): Observable<StoredEvent[]> {
    return this.http.get<StoredEvent[]>(`${CUSTOMER_SERVICE_URL}/commands/customers/${id}/events`);
  }
}
