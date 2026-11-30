// ---------------------------------------------------------------- Authentification
export type Role = 'ADMIN' | 'USER';

export interface AuthUser {
  id: number;
  username: string;
  role: Role;
  fullName?: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
}

// ---------------------------------------------------------------- customer-service
export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export type CustomerRequest = Omit<Customer, 'id'>;

// ---------------------------------------------------------------- inventory-service
export type ProductState = 'DISPONIBLE' | 'RUPTURE' | 'PRODUCTION' | 'ABANDON';

export interface Category {
  id: string;
  name: string;
  description?: string;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
  state: ProductState;
  category?: Category | null;
}

export interface ProductRequest {
  name: string;
  price: number;
  quantity: number;
  state?: ProductState | null;
  categoryId: string;
}

// ---------------------------------------------------------------- order-service
export type OrderStatus = 'CREEE' | 'ACTIVEE' | 'ABANDONNEE' | 'EN_PREPARATION' | 'EXPEDIEE' | 'LIVREE';

export interface OrderLine {
  id: string;
  productId: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  discount: number;
  amount: number;
}

export interface Order {
  id: string;
  customerId: string;
  customerName: string;
  orderDate: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: OrderStatus;
  total: number;
  lines: OrderLine[];
}

export interface CreateOrderRequest {
  customerId: string;
  deliveryAddress?: string;
  deliveryDate: string;
  lines: { productId: string; quantity: number; discount: number }[];
}

/** Un événement lu dans l'Event Store (Axon Server). */
export interface StoredEvent {
  sequence: number;
  type: string;
  timestamp: string;
  payload: Record<string, unknown>;
}

// ---------------------------------------------------------------- analytics-service
export interface WindowStats {
  start: number;
  end: number;
  count: number;
  total: number;
}

export interface AnalyticsSnapshot {
  windowSeconds: number;
  current: WindowStats;
  windows: WindowStats[];
  streamsState: string;
}
