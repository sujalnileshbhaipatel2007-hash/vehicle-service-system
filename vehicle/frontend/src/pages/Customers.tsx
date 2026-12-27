import { useState } from 'react';
import { api } from '../api';
import { useAuth } from '../auth';
import type { Customer } from '../types';
import { Empty, FormDialog, Header, Loaded, useLoad } from '../ui';

export default function Customers() {
  const { isAdmin } = useAuth();
  const state = useLoad(api.customers);
  const [editing, setEditing] = useState<Customer | 'new' | null>(null);
  const [error, setError] = useState('');
  const current = editing === 'new' ? undefined : editing ?? undefined;

  async function remove(c: Customer) {
    if (!confirm(`Delete ${c.customerName}?`)) return;
    setError('');
    try { await api.deleteCustomer(c.customerId); await state.reload(); }
    catch (e) { setError((e as Error).message); }
  }

  return (
    <>
      <Header title="Customers"><button onClick={() => setEditing('new')}>Add customer</button></Header>
      {error && <p className="error" role="alert">{error}</p>}
      <Loaded {...state}>{(rows) => rows.length === 0 ? <Empty>No customers yet. Add one to open a job card.</Empty> : (
        <div className="table"><table>
          <thead><tr><th>Name</th><th>Phone</th><th /></tr></thead>
          <tbody>{rows.map((c) => (
            <tr key={c.customerId}>
              <td>{c.customerName}</td><td>{c.phoneNumber}</td>
              <td className="actions">
                <button className="quiet" onClick={() => setEditing(c)}>Edit</button>
                {isAdmin && <button className="quiet" onClick={() => remove(c)}>Delete</button>}
              </td>
            </tr>
          ))}</tbody>
        </table></div>
      )}</Loaded>
      {editing && (
        <FormDialog title={current ? 'Edit customer' : 'Add customer'} action="Save customer" onClose={() => setEditing(null)}
          onSubmit={async (f) => {
            await api.saveCustomer({ customerName: String(f.get('name')), phoneNumber: String(f.get('phone')) }, current?.customerId);
            await state.reload();
          }}>
          <label>Name<input name="name" required defaultValue={current?.customerName} /></label>
          <label>Phone<input name="phone" type="tel" required pattern="\+?[0-9 \-]{7,15}" defaultValue={current?.phoneNumber} /></label>
        </FormDialog>
      )}
    </>
  );
}
