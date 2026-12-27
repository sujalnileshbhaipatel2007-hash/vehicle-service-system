import { useState } from 'react';
import { api } from '../api';
import { useAuth } from '../auth';
import type { Mechanic } from '../types';
import { Empty, FormDialog, Header, Loaded, useLoad } from '../ui';

export default function Mechanics() {
  const { isAdmin } = useAuth();
  const state = useLoad(api.mechanics);
  const [editing, setEditing] = useState<Mechanic | 'new' | null>(null);
  const [error, setError] = useState('');
  const current = editing === 'new' ? undefined : editing ?? undefined;

  async function remove(m: Mechanic) {
    if (!confirm(`Delete ${m.mechanicName}?`)) return;
    setError('');
    try { await api.deleteMechanic(m.mechanicId); await state.reload(); }
    catch (e) { setError((e as Error).message); }
  }

  return (
    <>
      <Header title="Mechanics">{isAdmin && <button onClick={() => setEditing('new')}>Add mechanic</button>}</Header>
      {error && <p className="error" role="alert">{error}</p>}
      <Loaded {...state}>{(rows) => rows.length === 0 ? <Empty>No mechanics yet. An administrator can add them.</Empty> : (
        <div className="table"><table>
          <thead><tr><th>Name</th><th>Specialization</th><th>Experience</th><th /></tr></thead>
          <tbody>{rows.map((m) => (
            <tr key={m.mechanicId}>
              <td>{m.mechanicName}</td><td>{m.specialization}</td><td>{m.experience} years</td>
              <td className="actions">{isAdmin && <>
                <button className="quiet" onClick={() => setEditing(m)}>Edit</button>
                <button className="quiet" onClick={() => remove(m)}>Delete</button>
              </>}</td>
            </tr>
          ))}</tbody>
        </table></div>
      )}</Loaded>
      {editing && (
        <FormDialog title={current ? 'Edit mechanic' : 'Add mechanic'} action="Save mechanic" onClose={() => setEditing(null)}
          onSubmit={async (f) => {
            await api.saveMechanic({ mechanicName: String(f.get('name')), specialization: String(f.get('spec')),
              experience: Number(f.get('exp')) }, current?.mechanicId);
            await state.reload();
          }}>
          <label>Name<input name="name" required defaultValue={current?.mechanicName} /></label>
          <label>Specialization<input name="spec" required defaultValue={current?.specialization} /></label>
          <label>Years of experience<input name="exp" type="number" min={0} max={60} required defaultValue={current?.experience} /></label>
        </FormDialog>
      )}
    </>
  );
}
