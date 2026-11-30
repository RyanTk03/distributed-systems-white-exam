import { OrderStatus, ProductState } from '../model/models';

/** Message d'erreur lisible à partir d'une réponse HTTP. */
export function errorMessage(error: any): string {
  if (error?.status === 0) return 'Impossible de joindre le serveur. Les services sont-ils démarrés ?';
  // Les services renvoient {status, message}
  if (error?.error?.message) return error.error.message;
  if (typeof error?.error === 'string' && error.error.startsWith('{')) {
    try {
      const body = JSON.parse(error.error);
      if (body.message) return body.message;
    } catch {
      /* corps non JSON */
    }
  }
  switch (error?.status) {
    case 401:
      return 'Session expirée : reconnectez-vous.';
    case 403:
      return "Accès refusé : cette action est réservée à l'administrateur.";
    case 404:
      return 'Ressource introuvable (le service démarre peut-être encore, réessayez dans quelques secondes).';
    case 503:
      return 'Service momentanément indisponible, réessayez dans quelques secondes.';
  }
  return error?.message || error?.statusText || 'Erreur inconnue';
}

// ---------------------------------------------------------------- Statuts de commande
export const ORDER_STATUSES: OrderStatus[] = ['CREEE', 'ACTIVEE', 'EN_PREPARATION', 'EXPEDIEE', 'LIVREE', 'ABANDONNEE'];

const STATUS_LABELS: Record<OrderStatus, string> = {
  CREEE: 'Créée',
  ACTIVEE: 'Activée',
  EN_PREPARATION: 'En préparation',
  EXPEDIEE: 'Expédiée',
  LIVREE: 'Livrée',
  ABANDONNEE: 'Abandonnée',
};

export function statusLabel(status: OrderStatus | string): string {
  return STATUS_LABELS[status as OrderStatus] ?? status;
}

export function statusPill(status: OrderStatus | string): string {
  switch (status) {
    case 'LIVREE':
      return 'pill pill-green';
    case 'ABANDONNEE':
      return 'pill pill-red';
    case 'CREEE':
      return 'pill pill-gray';
    case 'EXPEDIEE':
      return 'pill pill-blue';
    case 'EN_PREPARATION':
      return 'pill pill-orange';
    default:
      return 'pill pill-violet';
  }
}

/** Même règle que OrderStatus.nextStatuses() côté order-service (le serveur reste l'arbitre). */
export function nextStatuses(status: OrderStatus): OrderStatus[] {
  switch (status) {
    case 'CREEE':
      return ['ACTIVEE', 'ABANDONNEE'];
    case 'ACTIVEE':
      return ['EN_PREPARATION', 'ABANDONNEE'];
    case 'EN_PREPARATION':
      return ['EXPEDIEE', 'ABANDONNEE'];
    case 'EXPEDIEE':
      return ['LIVREE'];
    default:
      return [];
  }
}

// ---------------------------------------------------------------- États de produit
export const PRODUCT_STATES: ProductState[] = ['DISPONIBLE', 'RUPTURE', 'PRODUCTION', 'ABANDON'];

export function stateLabel(state: ProductState | string): string {
  switch (state) {
    case 'DISPONIBLE':
      return 'Disponible';
    case 'RUPTURE':
      return 'Rupture';
    case 'PRODUCTION':
      return 'Production';
    case 'ABANDON':
      return 'Abandon';
    default:
      return state;
  }
}

export function statePill(state: ProductState | string): string {
  switch (state) {
    case 'DISPONIBLE':
      return 'pill pill-green';
    case 'RUPTURE':
      return 'pill pill-red';
    case 'PRODUCTION':
      return 'pill pill-orange';
    default:
      return 'pill pill-gray';
  }
}

/** Date du jour + n jours au format yyyy-MM-dd (champ <input type="date">). */
export function isoDate(daysFromToday = 0): string {
  const d = new Date();
  d.setDate(d.getDate() + daysFromToday);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}
