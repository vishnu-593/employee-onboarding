import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getAllProvisions, retryProvision, manualComplete, getEmployees } from '../../api.js';

const statusClass = s => ({
  PROVISIONED:        'badge-green',
  QUEUED_FOR_MANUAL:  'badge-yellow',
  FAILED:             'badge-red',
  IN_PROGRESS:        'badge-blue',
  PENDING:            'badge-yellow',
}[s] || 'badge-grey');

export default function ProvisioningDashboard() {
  const [provisions, setProvisions] = useState([]);
  const [nameMap, setNameMap]       = useState({});
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([
      getAllProvisions(),
      getEmployees({}).catch(() => ({ data: [] })),
    ]).then(([p, e]) => {
      // API returns { provisions: [...flat list...], circuitBreaker: {...} }
      const flat = p.data?.provisions || [];
      // Group flat records by employeeId
      const grouped = {};
      flat.forEach(rec => {
        if (!grouped[rec.employeeId]) grouped[rec.employeeId] = { employeeId: rec.employeeId, provisions: [] };
        grouped[rec.employeeId].provisions.push({ tool: rec.tool, status: rec.status, attempts: rec.retryCount ?? 0 });
      });
      setProvisions(Object.values(grouped));
      const map = {};
      (Array.isArray(e.data) ? e.data : []).forEach(emp => { map[emp.id] = emp.name; });
      setNameMap(map);
    }).catch(() => setError('Failed to load provisioning data'))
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
            <h3>{nameMap[p.employeeId] || p.employeeId}</h3>
            <div className="table-wrap">
              <table>
                <thead><tr><th>Tool</th><th>Status</th><th>Attempts</th><th>Actions</th></tr></thead>
                <tbody>
                  {(p.provisions || []).map(prov => (
                    <tr key={prov.tool}>
                      <td style={{ fontWeight: 500 }}>{prov.tool}</td>
                      <td><span className={`badge ${statusClass(prov.status)}`}>{prov.status}</span></td>
                      <td>{(prov.attempts ?? 0) + 1}</td>
                      <td style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                        {prov.status === 'PROVISIONED' && (
                          <span style={{ fontSize: 12, color: '#16a34a' }}>✓ Completed via LDAP</span>
                        )}
                        {prov.status === 'FAILED' && (
                          <button className="btn btn-sm btn-primary" onClick={() => retry(p.employeeId, prov.tool)}>Retry</button>
                        )}
                        {(prov.status === 'FAILED' || prov.status === 'QUEUED_FOR_MANUAL') && (
                          <button className="btn btn-sm btn-success" onClick={() => markDone(p.employeeId, prov.tool)}>Manual Done</button>
                        )}
                        {prov.status === 'QUEUED_FOR_MANUAL' && (
                          <span style={{ fontSize: 12, color: '#b45309' }}>⚠ LDAP down — awaiting manual</span>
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
