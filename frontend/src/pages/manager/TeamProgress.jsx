import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { getEmployees, getProgress } from '../../api.js';
import { getCurrentUser } from '../../currentUser.js';

export default function TeamProgress() {
  const [employees, setEmployees] = useState([]);
  const [progressMap, setProgressMap] = useState({});
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState('');
  const navigate = useNavigate();
  const currentUser = getCurrentUser();

  useEffect(() => {
    const empParams = currentUser?.id ? { manager: currentUser.id } : {};
    Promise.all([
      getEmployees(empParams),
      getProgress('manager').catch(() => ({ data: [] })),
    ]).then(([e, p]) => {
      setEmployees(Array.isArray(e.data) ? e.data : []);
      const pm = {};
      (Array.isArray(p.data) ? p.data : []).forEach(row => { pm[row.employeeId] = row; });
      setProgressMap(pm);
    }).catch(() => setError('Failed to load team'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <Layout role="manager" title="Team Progress">
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <div className="spinner">Loading…</div>
      ) : (
        <div className="card">
          {employees.length === 0 ? (
            <div className="empty-state"><p>No team members</p></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Name</th><th>Department</th><th>Status</th><th>Checklist</th><th></th></tr>
                </thead>
                <tbody>
                  {employees.map(e => {
                    const p = progressMap[e.id];
                    const done = p ? (p.completed ?? p.done ?? 0) : 0;
                    const pct = p && p.total ? Math.round((done / p.total) * 100) : null;
                    return (
                      <tr key={e.id}>
                        <td>{e.name}</td>
                        <td>{e.department}</td>
                        <td><span className={`badge ${e.status === 'ACTIVE' ? 'badge-green' : 'badge-grey'}`}>{e.status}</span></td>
                        <td style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                          {pct !== null ? (
                            <>
                              <div className="progress-bar-wrap" style={{ minWidth: 100 }}>
                                <div className="progress-bar" style={{ width: `${pct}%` }} />
                              </div>
                              <span style={{ fontSize: 12 }}>{pct}%</span>
                            </>
                          ) : '—'}
                        </td>
                        <td>
                          <button className="btn btn-sm btn-secondary" onClick={() => navigate(`/manager/employees/${e.id}`)}>View</button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </Layout>
  );
}
