import { Link } from 'react-router';
import { api } from '../api';
import { useAuth } from '../auth';
import { Badge, Empty, Header, inr, label, Loaded, Plate, statusOf, useLoad } from '../ui';

const STATUSES = ['PENDING', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];

export default function Dashboard() {
  const { isAdmin } = useAuth();
  const state = useLoad(api.services);
  return (
    <>
      <Header title={isAdmin ? 'Workshop overview' : 'Front desk'}>
        <Link className="button" to="/services?new=1">New service request</Link>
      </Header>
      <Loaded {...state}>{(jobs) => {
        const open = jobs.filter((j) => !['COMPLETED', 'CANCELLED'].includes(statusOf(j.status)));
        const sum = (paid: boolean) => jobs.reduce((t, j) =>
          t + (j.invoice && (j.invoice.paymentStatus?.toUpperCase() === 'PAID') === paid ? j.invoice.amount : 0), 0);
        const toBill = jobs.filter((j) => statusOf(j.status) === 'COMPLETED' && !j.invoice).length;
        return (
          <>
            <dl className="stats">
              {STATUSES.map((s) => <div key={s}><dt>{label(s)}</dt><dd>{jobs.filter((j) => statusOf(j.status) === s).length}</dd></div>)}
            </dl>
            {isAdmin && (
              <dl className="stats">
                <div><dt>Collected</dt><dd>{inr(sum(true))}</dd></div>
                <div><dt>Awaiting payment</dt><dd>{inr(sum(false))}</dd></div>
                <div><dt>Completed, not invoiced</dt><dd><Link to="/invoices">{toBill}</Link></dd></div>
              </dl>
            )}
            <h2>Vehicles in the workshop</h2>
            {open.length === 0 ? <Empty>No open jobs. Create a service request when a vehicle arrives.</Empty> : (
              <ul className="cards">{open.map((j) => (
                <li key={j.requestId}>
                  <Plate no={j.vehicleNumber} /><Badge status={statusOf(j.status)} />
                  <p>{j.ownerName}, {j.serviceType || 'General service'}</p>
                  <small>{j.mechanics.map((m) => m.mechanicName).join(', ') || 'No mechanic assigned'}</small>
                </li>
              ))}</ul>
            )}
          </>
        );
      }}</Loaded>
    </>
  );
}
