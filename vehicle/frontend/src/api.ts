import type { Customer, Invoice, Me, Mechanic, ServiceRequest } from './types';

const BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';
const KEY = 'token';
export const token = {
  get: () => localStorage.getItem(KEY),
  set: (t: string) => localStorage.setItem(KEY, t),
  clear: () => localStorage.removeItem(KEY),
};
let onUnauthorized = () => {};
export const setUnauthorizedHandler = (fn: () => void) => { onUnauthorized = fn; };

export class ApiError extends Error {
  constructor(public status: number, message: string) { super(message); }
}

/** The backend answers writes and errors with plain text, reads with JSON. */
async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const isLogin = path === '/auth/login' || path === '/auth/register';
  const jwt = token.get();
  const headers: Record<string, string> = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (jwt && !isLogin) headers.Authorization = `Bearer ${jwt}`;

  let res: Response;
  try {
    res = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch {
    throw new ApiError(0, `Cannot reach the server at ${BASE}. Check that the backend is running.`);
  }
  const text = await res.text();
  if (!res.ok) {
    if (res.status === 401 && !isLogin) onUnauthorized();
    throw new ApiError(res.status, text || `Request failed (${res.status})`);
  }
  return (res.headers.get('content-type')?.includes('json') ? JSON.parse(text) : text) as T;
}

const get = <T>(p: string) => request<T>('GET', p);
const post = <T = string>(p: string, b: unknown) => request<T>('POST', p, b);
const put = (p: string, b?: unknown) => request<string>('PUT', p, b);
const del = (p: string) => request<string>('DELETE', p);

export type CustomerInput = Omit<Customer, 'customerId'>;
export type MechanicInput = Omit<Mechanic, 'mechanicId'>;
export interface ServiceInput {
  ownerName: string; vehicleNumber: string; vehicleModel: string; serviceType: string;
  estimatedCost: number; customer: { customerId: number };
}

export const api = {
  login: (email: string, password: string) => post('/auth/login', { email, password }),
  register: (username: string, email: string, password: string) => post('/auth/register', { username, email, password }),
  me: () => get<Me>('/auth/me'),
  customers: () => get<Customer[]>('/customer'),
  saveCustomer: (c: CustomerInput, id?: number) => (id ? put(`/customer/${id}`, c) : post('/customer', c)),
  deleteCustomer: (id: number) => del(`/customer/${id}`),
  mechanics: () => get<Mechanic[]>('/mechanic'),
  saveMechanic: (m: MechanicInput, id?: number) => (id ? put(`/mechanic/${id}`, m) : post('/mechanic', m)),
  deleteMechanic: (id: number) => del(`/mechanic/${id}`),
  services: () => get<ServiceRequest[]>('/service'),
  createService: (s: ServiceInput) => post('/service', s),
  deleteService: (id: number) => del(`/service/${id}`),
  assignMechanics: (id: number, ids: number[]) => put(`/service/${id}/mechanics`, ids),
  setStatus: (id: number, status: string) => put(`/service/${id}/status`, { status }),
  generateInvoice: (id: number, amount: number, paymentStatus: string) =>
      post<Invoice>(`/service/${id}/invoice`, { amount, paymentStatus }),
  invoices: () => get<Invoice[]>('/invoice'),
  createOrder: (id: number) => post<{ key: string; orderId: string; amount: number }>(`/payment/invoice/${id}/order`, {}),
  verifyPayment: (id: number, result: Record<string, string>) => post(`/payment/invoice/${id}/verify`, result),
};