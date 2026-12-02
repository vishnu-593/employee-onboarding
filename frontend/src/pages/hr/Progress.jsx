import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getProgress } from '../../api.js';

export default function Progress() {
  const [data, setData]       = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState('');

  useEffect(() => {
    getProgress('HR')
      .then(r => setData(Array.isArray(r.data) ? r.data : []))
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
                    const pct = row.total ? Math.round((row.done / row.total) * 100) : 0;
                    return (
                      <tr key={i}>
                        <td>{row.employeeId || row.name || '—'}</td>
                        <td>{row.done ?? '—'}</td>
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
