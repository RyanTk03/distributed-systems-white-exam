import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateOrderRequest, Order, OrderStatus, StoredEvent } from '../model/models';
import { ORDER_SERVICE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);
  private readonly url = ORDER_SERVICE_URL;

  getOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.url}/queries/orders`);
  }

  getOrder(id: string): Observable<Order> {
    return this.http.get<Order>(`${this.url}/queries/orders/${id}`);
  }

  /** Renvoie l'identifiant de la commande créée. */
  createOrder(request: CreateOrderRequest): Observable<string> {
    return this.http.post(`${this.url}/commands/orders`, request, { responseType: 'text' });
  }

  changeStatus(id: string, status: OrderStatus): Observable<unknown> {
    return this.http.put(`${this.url}/commands/orders/${id}/status`, { status });
  }

  getEvents(id: string): Observable<StoredEvent[]> {
    return this.http.get<StoredEvent[]>(`${this.url}/commands/orders/${id}/events`);
  }
}
