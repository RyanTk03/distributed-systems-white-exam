import { Component, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, Observable } from 'rxjs';
import { Category, Product, ProductRequest, ProductState, StoredEvent } from '../model/models';
import { AuthService } from '../services/auth.service';
import { InventoryService } from '../services/inventory.service';
import { EventsTimeline } from '../shared/events-timeline';
import { errorMessage, PRODUCT_STATES, stateLabel, statePill } from '../shared/ui';

type StockAction = { product: Product; mode: 'add' | 'remove' };

@Component({
  selector: 'app-products',
  imports: [FormsModule, DecimalPipe, EventsTimeline],
  templateUrl: './products.html',
})
export class Products {
  private inventory = inject(InventoryService);
  protected auth = inject(AuthService);

  protected products = signal<Product[]>([]);
  protected categories = signal<Category[]>([]);
  protected loading = signal(true);
  protected error = signal('');
  protected notice = signal('');
  protected search = signal('');
  protected categoryFilter = signal<string>('ALL');

  protected readonly states = PRODUCT_STATES;
  protected readonly stateLabel = stateLabel;
  protected readonly statePill = statePill;

  // Formulaire produit
  protected showProductForm = signal(false);
  protected editingId = signal<string | null>(null);
  protected productForm: ProductRequest = emptyProduct();

  // Formulaire catégorie
  protected showCategoryForm = signal(false);
  protected categoryForm = { name: '', description: '' };

  // Mouvement de stock / changement d'état
  protected stockAction = signal<StockAction | null>(null);
  protected stockQuantity = 1;
  protected stateOf = signal<Product | null>(null);
  protected newState: ProductState = 'DISPONIBLE';

  protected saving = signal(false);
  protected formError = signal('');

  // Historique
  protected historyOf = signal<Product | null>(null);
  protected events = signal<StoredEvent[]>([]);
  protected eventsLoading = signal(false);

  protected filtered = computed(() => {
    const q = this.search().trim().toLowerCase();
    const cat = this.categoryFilter();
    return this.products().filter(
      (p) => (cat === 'ALL' || p.category?.id === cat) && (!q || p.name.toLowerCase().includes(q)),
    );
  });

  protected countByCategory = computed(() => {
    const counts: Record<string, number> = {};
    this.products().forEach((p) => p.category && (counts[p.category.id] = (counts[p.category.id] ?? 0) + 1));
    return counts;
  });

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set('');
    forkJoin([this.inventory.getProducts(), this.inventory.getCategories()]).subscribe({
      next: ([products, categories]) => {
        this.products.set(products.sort((a, b) => a.name.localeCompare(b.name)));
        this.categories.set(categories);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(errorMessage(e));
        this.loading.set(false);
      },
    });
  }

  // ---------------- Produit ----------------
  openCreate() {
    this.productForm = emptyProduct(this.categories()[0]?.id);
    this.editingId.set(null);
    this.formError.set('');
    this.showProductForm.set(true);
  }

  openEdit(p: Product) {
    this.productForm = { name: p.name, price: p.price, quantity: p.quantity, state: p.state, categoryId: p.category?.id ?? '' };
    this.editingId.set(p.id);
    this.formError.set('');
    this.showProductForm.set(true);
  }

  saveProduct() {
    const id = this.editingId();
    this.run(
      id ? this.inventory.updateProduct(id, this.productForm) : this.inventory.createProduct(this.productForm),
      id ? 'Produit modifié.' : 'Produit créé (ProductCreatedEvent).',
      () => this.showProductForm.set(false),
    );
  }

  // ---------------- Catégorie ----------------
  openCategory() {
    this.categoryForm = { name: '', description: '' };
    this.formError.set('');
    this.showCategoryForm.set(true);
  }

  saveCategory() {
    this.run(
      this.inventory.createCategory(this.categoryForm.name, this.categoryForm.description),
      'Catégorie créée (CategoryCreatedEvent).',
      () => this.showCategoryForm.set(false),
    );
  }

  // ---------------- Stock et état ----------------
  openStock(product: Product, mode: 'add' | 'remove') {
    this.stockQuantity = 1;
    this.formError.set('');
    this.stockAction.set({ product, mode });
  }

  saveStock() {
    const action = this.stockAction();
    if (!action) return;
    const { product, mode } = action;
    this.run(
      mode === 'add' ? this.inventory.addStock(product.id, this.stockQuantity) : this.inventory.removeStock(product.id, this.stockQuantity),
      `Stock de « ${product.name} » mis à jour (ProductStockChangedEvent).`,
      () => this.stockAction.set(null),
    );
  }

  openState(p: Product) {
    this.newState = p.state;
    this.formError.set('');
    this.stateOf.set(p);
  }

  saveState() {
    const p = this.stateOf();
    if (!p) return;
    this.run(this.inventory.changeState(p.id, this.newState), `« ${p.name} » est maintenant ${stateLabel(this.newState)}.`, () =>
      this.stateOf.set(null),
    );
  }

  showHistory(p: Product) {
    this.historyOf.set(p);
    this.events.set([]);
    this.eventsLoading.set(true);
    this.inventory.getEvents(p.id).subscribe({
      next: (e) => {
        this.events.set(e);
        this.eventsLoading.set(false);
      },
      error: () => this.eventsLoading.set(false),
    });
  }

  /** Envoie une commande, ferme le formulaire puis relit la partie Query (mise à jour asynchrone). */
  private run(request$: Observable<unknown>, success: string, close: () => void) {
    this.saving.set(true);
    this.formError.set('');
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        close();
        this.notice.set(success);
        setTimeout(() => this.load(), 600);
      },
      error: (e) => {
        this.formError.set(errorMessage(e));
        this.saving.set(false);
      },
    });
  }
}

function emptyProduct(categoryId = ''): ProductRequest {
  return { name: '', price: 100, quantity: 10, state: null, categoryId };
}
