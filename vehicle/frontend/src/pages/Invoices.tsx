import { useState } from 'react';
import { api } from '../api';
import { useAuth } from '../auth';
import type { Invoice, ServiceRequest } from '../types';
import { Empty, FormDialog, Header, inr, label, Loaded, Plate, prime, statusOf, useLoad } from '../ui';

const load = async () => {
    const [invoices, jobs] = await Promise.all([api.invoices(), api.services()]);
    prime(api.services, jobs); // the Dashboard shows the new totals at once
    return [invoices, jobs] as const;
};

/** Loads Razorpay Checkout the first time it is needed. */
function loadCheckout() {
    return new Promise<void>((resolve, reject) => {
        if ((window as any).Razorpay) return resolve();
        const script = document.createElement('script');
        script.src = 'https://checkout.razorpay.com/v1/checkout.js';
        script.onload = () => resolve();
        script.onerror = () => { script.remove(); reject(new Error('Could not load Razorpay. Check your connection.')); };
        document.body.appendChild(script);
    });
}

export default function Invoices() {
    const { isAdmin } = useAuth();
    const state = useLoad(load);
    const [billing, setBilling] = useState<ServiceRequest | null>(null);
    const [viewing, setViewing] = useState<{ inv: Invoice; job?: ServiceRequest } | null>(null);
    const [paying, setPaying] = useState<number | null>(null);
    const [error, setError] = useState('');

    async function pay(invoice: Invoice, job?: ServiceRequest) {
        setError(''); setViewing(null); setPaying(invoice.invoiceId);
        try {
            await loadCheckout();
            const order = await api.createOrder(invoice.invoiceId);
            const checkout = new (window as any).Razorpay({
                key: order.key, order_id: order.orderId, amount: order.amount, currency: 'INR',
                name: 'Garage desk', description: `Invoice ${invoice.invoiceNumber}`,
                prefill: { name: job?.ownerName, contact: job?.customer?.phoneNumber },
                handler: async (result: Record<string, string>) => {
                    try { await api.verifyPayment(invoice.invoiceId, result); await state.reload(); }
                    catch (e) { setError((e as Error).message); }
                    setPaying(null);
                },
                modal: { ondismiss: () => setPaying(null) },
            });
            checkout.open();
        } catch (e) { setError((e as Error).message); setPaying(null); }
    }

    return (
        <>
            <Header title="Invoices" />
            {error && <p className="error no-print" role="alert">{error}</p>}
            <Loaded {...state}>{([invoices, jobs]) => {
                const ready = jobs.filter((j) => statusOf(j.status) === 'COMPLETED' && !j.invoice);
                const jobFor = (i: Invoice) => jobs.find((j) => j.invoice?.invoiceId === i.invoiceId);
                return (
                    <>
                        {viewing && (
                            <article className="bill">
                                <h2>Invoice {viewing.inv.invoiceNumber}</h2>
                                {viewing.job ? <>
                                    <Plate no={viewing.job.vehicleNumber} />
                                    <p>Billed to {viewing.job.ownerName}{viewing.job.customer ? `, ${viewing.job.customer.phoneNumber}` : ''}</p>
                                    <p>Job {viewing.job.requestId}: {viewing.job.serviceType}</p>
                                </> : <p>This invoice is not linked to a service request.</p>}
                                <p className="total">{inr(viewing.inv.amount)}</p>
                                <p>{label(viewing.inv.paymentStatus || 'UNPAID')}</p>
                                <div className="actions no-print">
                                    <button onClick={() => print()}>Print</button>
                                    <button className="quiet" onClick={() => setViewing(null)}>Close</button>
                                </div>
                            </article>
                        )}
                        <div className="no-print">
                            {ready.length > 0 && <>
                                <h2>Ready to invoice</h2>
                                <ul className="cards">{ready.map((j) => (
                                    <li key={j.requestId}>
                                        <Plate no={j.vehicleNumber} />
                                        <p>Job {j.requestId}: {j.ownerName}</p>
                                        <b>{inr(j.estimatedCost)}</b>
                                        {isAdmin ? <button onClick={() => setBilling(j)}>Generate invoice</button>
                                            : <small>An administrator can generate this invoice.</small>}
                                    </li>
                                ))}</ul>
                                <h2>Issued</h2>
                            </>}
                            {invoices.length === 0 ? <Empty>No invoices yet. Complete a service request to bill it.</Empty> : (
                                <div className="table"><table>
                                    <thead><tr><th>Invoice</th><th>Customer</th><th>Amount</th><th>Payment</th><th /></tr></thead>
                                    <tbody>{invoices.map((i) => (
                                        <tr key={i.invoiceId}>
                                            <td>{i.invoiceNumber}</td><td>{jobFor(i)?.ownerName ?? 'Not linked'}</td>
                                            <td className="num">{inr(i.amount)}</td><td>{label(i.paymentStatus || 'UNPAID')}</td>
                                            <td className="actions">
                                                {i.paymentStatus?.toUpperCase() !== 'PAID' && (
                                                    <button disabled={paying !== null} onClick={() => pay(i, jobFor(i))}>
                                                        {paying === i.invoiceId ? 'Processing…' : 'Pay now'}
                                                    </button>
                                                )}
                                                <button className="quiet" onClick={() => setViewing({ inv: i, job: jobFor(i) })}>View</button>
                                            </td>
                                        </tr>
                                    ))}</tbody>
                                </table></div>
                            )}
                        </div>
                    </>
                );
            }}</Loaded>
            {billing && (
                <FormDialog title={`Invoice job ${billing.requestId}`} action="Generate invoice" onClose={() => setBilling(null)}
                            onSubmit={async (f) => {
                                const choice = String(f.get('status'));
                                const invoice = await api.generateInvoice(billing.requestId, Number(f.get('amount')),
                                    choice === 'PAID' ? 'PAID' : 'UNPAID');
                                await state.reload();
                                if (choice === 'ONLINE') void pay(invoice, billing); // opens Razorpay after this dialog closes
                            }}>
                    <label>Amount (₹)<input name="amount" type="number" min="0.01" step="0.01" required defaultValue={billing.estimatedCost} /></label>
                    <label>Payment<select name="status">
                        <option value="ONLINE">Pay online now (Razorpay)</option>
                        <option value="PAID">Already paid (cash)</option>
                        <option value="UNPAID">Pay later</option>
                    </select></label>
                </FormDialog>
            )}
        </>
    );
}