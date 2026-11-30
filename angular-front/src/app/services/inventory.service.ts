import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Category, Product, ProductRequest, ProductState, StoredEvent } from '../model/models';
import { INVENTORY_SERVICE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private http = inject(HttpClient);
  private readonly url = INVENTORY_SERVICE_URL;

  // ---------- Partie Query ----------
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.url}/queries/categories`);
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.url}/queries/products`);
  }

  // ---------- Partie Command ----------
  createCategory(name: string, description: string): Observable<string> {
    return this.http.post(`${this.url}/commands/categories`, { name, description }, { responseType: 'text' });
  }

  createProduct(request: ProductRequest): Observable<string> {
    return this.http.post(`${this.url}/commands/products`, request, { responseType: 'text' });
  }

  updateProduct(id: string, request: ProductRequest): Observable<unknown> {
    return this.http.put(`${this.url}/commands/products/${id}`, request);
  }

  addStock(id: string, quantity: number): Observable<unknown> {
    return this.http.post(`${this.url}/commands/products/${id}/stock/add`, { quantity });
  }

  removeStock(id: string, quantity: number): Observable<unknown> {
    return this.http.post(`${this.url}/commands/products/${id}/stock/remove`, { quantity });
  }

  changeState(id: string, state: ProductState): Observable<unknown> {
    return this.http.put(`${this.url}/commands/products/${id}/state`, { state });
  }

  getEvents(id: string): Observable<StoredEvent[]> {
    return this.http.get<StoredEvent[]>(`${this.url}/commands/products/${id}/events`);
  }
}
