export type Role = 'ADMIN' | 'USER';
export interface Me { username: string; email: string; role: Role }
export interface Customer { customerId: number; customerName: string; phoneNumber: string }
export interface Mechanic { mechanicId: number; mechanicName: string; specialization: string; experience: number }
export interface Invoice { invoiceId: number; invoiceNumber: string; amount: number; paymentStatus: string }
export interface ServiceRequest {
  requestId: number; ownerName: string; vehicleNumber: string; vehicleModel: string | null;
  serviceType: string | null; estimatedCost: number; status: string | null;
  customer: Customer | null; mechanics: Mechanic[]; invoice: Invoice | null;
}
