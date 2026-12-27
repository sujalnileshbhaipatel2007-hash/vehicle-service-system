import { useState } from 'react';
import { useSearchParams } from 'react-router';
import { api } from '../api';
import { useAuth } from '../auth';
import type { ServiceRequest } from '../types';
import { Badge, Empty, FormDialog, Header, inr, label, Loaded, Plate, statusOf, useLoad } from '../ui';

// Mirrors the transitions enforced by ServiceRequestService
const NEXT: Record<string, string[]> = {
  PENDING: ['IN_PROGRESS', 'CANCELLED'], ASSIGNED: ['IN_PROGRESS', 'CANCELLED'],
  IN_PROGRESS: ['COMPLETED', 'CANCELLED'], COMPLETED: [], CANCELLED: [],
};
const VERB: Record<string, string> = { IN_PROGRESS: 'Start work', COMPLETED: 'Mark completed', CANCELLED: 'Cancel job' };

export default function Services() {
  const { isAdmin } = useAuth();
  const jobs = useLoad(api.services);
  const [params, setParams] = useSearchParams();
  const [filter, setFilter] = useState('');
  const [query, setQuery] = useState('');
  const [assigning, setAssigning] = useState<ServiceRequest | null>(null);
  const [error, setError] = useState('');

  async function run(action: () => Promise<unknown>) {
    setError('');
    try { await action(); await jobs.reload(); }
    catch (e) { setError((e as Error).message); }
  }

  return (
    <>
      <Header title="Service requests"><button onClick={() => setParams({ new: '1' })}>New service request</button></Header>
      <div className="filters">
        <input aria-label="Search" placeholder="Search vehicle number or owner" value={query} onChange={(e) => setQuery(e.target.value)} />
        <select aria-label="Status" value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="">All statuses</option>
          {Object.keys(NEXT).map((s) => <option key={s} value={s}>{label(s)}</option>)}
        </select>
      </div>
      {error && <p className="error" role="alert">{error}</p>}
      <Loaded {...jobs}>{(all) => {
        const rows = all.filter((j) => (!filter || statusOf(j.status) === filter)
          && `${j.vehicleNumber} ${j.ownerName}`.toLowerCase().includes(query.toLowerCase())).reverse();
        if (!rows.length) return <Empty>{all.length ? 'No requests match these filters.' : 'No service requests yet.'}</Empty>;
        return (
          <ul className="cards">{rows.map((j) => {
            const status = statusOf(j.status);
            const closed = status === 'COMPLETED' || status === 'CANCELLED';
            return (
              <li key={j.requestId}>
                <Plate no={j.vehicleNumber} /><Badge status={status} />
                <p>Job {j.requestId}: {j.serviceType || 'General service'}</p>
                <small>{j.ownerName}{j.vehicleModel ? `, ${j.vehicleModel}` : ''}</small>
                <small>{j.mechanics.map((m) => m.mechanicName).join(', ') || 'No mechanic assigned'}</small>
                <b>{inr(j.estimatedCost)} <small>estimate</small></b>
                {isAdmin && (
                  <div className="actions">
                    {!closed && <button className="quiet" onClick={() => setAssigning(j)}>Assign mechanic</button>}
                    {(NEXT[status] ?? ['IN_PROGRESS', 'COMPLETED', 'CANCELLED']).map((n) => (
                      <button key={n} className="quiet" onClick={() => {
                        if (n !== 'IN_PROGRESS' && !confirm(`${VERB[n]} for job ${j.requestId}? This cannot be undone.`)) return;
                        void run(() => api.setStatus(j.requestId, n));
                      }}>{VERB[n]}</button>
                    ))}
                    {!j.invoice && <button className="quiet" onClick={() => {
                      if (confirm(`Delete job ${j.requestId}?`)) void run(() => api.deleteService(j.requestId));
                    }}>Delete</button>}
                  </div>
                )}
              </li>
            );
          })}</ul>
        );
      }}</Loaded>
      {params.get('new') && <NewRequest onClose={() => setParams({})} onDone={jobs.reload} />}
      {assigning && <Assign job={assigning} onClose={() => setAssigning(null)} onDone={jobs.reload} />}
    </>
  );
}

function NewRequest({ onClose, onDone }: { onClose: () => void; onDone: () => Promise<void> }) {
  const customers = useLoad(api.customers);
  const text = (f: FormData, k: string) => String(f.get(k) ?? '').trim();
  return (
    <FormDialog title="New service request" action="Create request" onClose={onClose} onSubmit={async (f) => {
      const id = Number(f.get('customer'));
      const owner = customers.data?.find((c) => c.customerId === id);
      if (!owner) throw new Error('Choose a customer');
      await api.createService({ customer: { customerId: id }, ownerName: owner.customerName,
        vehicleNumber: text(f, 'number').toUpperCase(), vehicleModel: text(f, 'model'),
        serviceType: text(f, 'type'), estimatedCost: Number(f.get('cost')) });
      await onDone();
    }}>
      <Loaded {...customers}>{(list) => list.length === 0 ? <Empty>Add a customer first, on the Customers page.</Empty> : (
        <label>Customer<select name="customer" required defaultValue="">
          <option value="" disabled>Choose a customer</option>
          {list.map((c) => <option key={c.customerId} value={c.customerId}>{c.customerName}, {c.phoneNumber}</option>)}
        </select></label>
      )}</Loaded>
      <label>Vehicle number<input name="number" required placeholder="GJ01AB1234" /></label>
      <label>Vehicle model<input name="model" /></label>
      <label>Service type<input name="type" required list="types" /></label>
      <datalist id="types"><option value="General service" /><option value="Oil change" /><option value="Brake repair" /></datalist>
      <label>Estimated cost (₹)<input name="cost" type="number" min="1" step="0.01" required /></label>
    </FormDialog>
  );
}

function Assign({ job, onClose, onDone }: { job: ServiceRequest; onClose: () => void; onDone: () => Promise<void> }) {
  const mechanics = useLoad(api.mechanics);
  return (
    <FormDialog title={`Mechanics for job ${job.requestId}`} action="Save assignment" onClose={onClose} onSubmit={async (f) => {
      if (!mechanics.data) throw new Error('Mechanics have not loaded yet');
      await api.assignMechanics(job.requestId, f.getAll('m').map(Number));
      await onDone();
    }}>
      <Loaded {...mechanics}>{(list) => list.length === 0 ? <Empty>Add a mechanic first, on the Mechanics page.</Empty> : (
        <>{list.map((m) => (
          <label key={m.mechanicId} className="check">
            <input type="checkbox" name="m" value={m.mechanicId}
              defaultChecked={job.mechanics.some((x) => x.mechanicId === m.mechanicId)} />
            {m.mechanicName}, {m.specialization}
          </label>
        ))}</>
      )}</Loaded>
    </FormDialog>
  );
}
