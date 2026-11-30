import { isDevMode } from '@angular/core';

// - En développement (ng serve) : appel direct à la gateway sur le port 9999.
// - En production (image Docker) : URL relative "/api", que nginx relaie vers la gateway.
export const GATEWAY_URL = isDevMode() ? 'http://localhost:9999' : '/api';

// La gateway crée une route par service enregistré dans Eureka : /<NOM-DU-SERVICE>/**
export const AUTH_SERVICE_URL = `${GATEWAY_URL}/AUTH-SERVICE`;
export const CUSTOMER_SERVICE_URL = `${GATEWAY_URL}/CUSTOMER-SERVICE`;
export const INVENTORY_SERVICE_URL = `${GATEWAY_URL}/INVENTORY-SERVICE`;
export const ORDER_SERVICE_URL = `${GATEWAY_URL}/ORDER-SERVICE`;
export const ANALYTICS_SERVICE_URL = `${GATEWAY_URL}/ANALYTICS-SERVICE`;
