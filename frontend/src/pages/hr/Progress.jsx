import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getProgress, getEmployees } from '../../api.js';

export default function Progress() {
  const [data, setData]         = useState([]);
  const [nameMap, setNameMap]   = useState({});
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');

  useEffect(() => {
    Promise.all([getProgress('HR'), getEmployees({})])
      .then(([progressRes, empRes]) => {
        const employees = Array.isArray(empRes.data) ? empRes.data : [];
        const map = {};
        employees.forEach(e => { map[e.id] = e.name; });
        setNameMap(map);
        setData(Array.isArray(progressRes.data) ? progressRes.data : []);
      })
      .catch(() => setError('Failed to load progress'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <Layout role="hr" title="Onboarding Progress">
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <div className="spinner">Loading…</div>
      ) : (
        <div className="card">
          {data.length === 0 ? (
            <div className="empty-state"><p>No onboarding in progress</p></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Employee</th><th>Done</th><th>Total</th><th>Progress</th></tr>
                </thead>
                <tbody>
                  {data.map((row, i) => {
                    const done = row.completed ?? row.done ?? 0;
                    const pct  = row.total ? Math.round((done / row.total) * 100) : 0;
                    return (
                      <tr key={i}>
                        <td>{nameMap[row.employeeId] || row.employeeId}</td>
                        <td>{done}</td>
                        <td>{row.total ?? '—'}</td>
                        <td style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                          <div className="progress-bar-wrap" style={{ minWidth: 120 }}>
                            <div className="progress-bar" style={{ width: `${pct}%` }} />
                          </div>
                          <span style={{ fontSize: 12, color: '#475569' }}>{pct}%</span>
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
