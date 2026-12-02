import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getAllProvisions, retryProvision, manualComplete } from '../../api.js';

const statusClass = s => ({ DONE: 'badge-green', FAILED: 'badge-red', PENDING: 'badge-yellow', IN_PROGRESS: 'badge-blue' }[s] || 'badge-grey');

export default function ProvisioningDashboard() {
  const [provisions, setProvisions] = useState([]);
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState('');

  const load = () => {
    setLoading(true);
    getAllProvisions()
      .then(r => setProvisions(Array.isArray(r.data) ? r.data : []))
      .catch(() => setError('Failed to load provisioning data'))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const retry = async (empId, tool) => {
    try {
      await retryProvision(empId, { tool });
      load();
    } catch {
      alert('Retry failed');
    }
  };

  const markDone = async (empId, tool) => {
    try {
      await manualComplete(empId, { tool });
      load();
    } catch {
      alert('Manual complete failed');
    }
  };

  return (
    <Layout role="it" title="Provisioning Dashboard">
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <div className="spinner">Loading…</div>
      ) : provisions.length === 0 ? (
        <div className="card"><div className="empty-state"><p>No provisioning records</p></div></div>
      ) : (
        provisions.map(p => (
          <div className="card" key={p.employeeId}>
            <h3>Employee {p.employeeId}</h3>
            <div className="table-wrap">
              <table>
                <thead><tr><th>Tool</th><th>Status</th><th>Attempts</th><th>Actions</th></tr></thead>
                <tbody>
                  {(p.provisions || []).map(prov => (
                    <tr key={prov.tool}>
                      <td style={{ fontWeight: 500 }}>{prov.tool}</td>
                      <td><span className={`badge ${statusClass(prov.status)}`}>{prov.status}</span></td>
                      <td>{prov.attempts ?? 0}</td>
                      <td style={{ display: 'flex', gap: 8 }}>
                        {prov.status === 'FAILED' && (
                          <button className="btn btn-sm btn-primary" onClick={() => retry(p.employeeId, prov.tool)}>Retry</button>
                        )}
                        {(prov.status === 'FAILED' || prov.status === 'IN_PROGRESS') && (
                          <button className="btn btn-sm btn-success" onClick={() => markDone(p.employeeId, prov.tool)}>Manual Done</button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        ))
      )}
    </Layout>
  );
}
