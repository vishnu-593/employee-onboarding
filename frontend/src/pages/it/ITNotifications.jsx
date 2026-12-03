import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getAllNotifications, getEmployees } from '../../api.js';

const channelBadge = ch => {
  const map = { email: 'badge-blue', 'in-app': 'badge-grey', both: 'badge-green' };
  return <span className={`badge ${map[ch] || 'badge-grey'}`}>{ch}</span>;
};

export default function ITNotifications() {
  const [notifs, setNotifs]   = useState([]);
  const [nameMap, setNameMap] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState('');

  useEffect(() => {
    Promise.all([
      getAllNotifications({ role: 'IT' }),
      getEmployees({}).catch(() => ({ data: [] })),
    ]).then(([n, e]) => {
      setNotifs(Array.isArray(n.data) ? n.data : []);
      const map = {};
      (Array.isArray(e.data) ? e.data : []).forEach(emp => { map[emp.id] = emp.name; });
      setNameMap(map);
    }).catch(() => setError('Failed to load notifications'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <Layout role="it" title="Notifications">
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <div className="spinner">Loading…</div>
      ) : notifs.length === 0 ? (
        <div className="card"><div className="empty-state"><p>No notifications yet</p></div></div>
      ) : (
        notifs.map((n, i) => (
          <div key={n.id || i} className="card" style={{ padding: '16px 20px', marginBottom: 12 }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 6 }}>
              <div>
                <div style={{ fontWeight: 600, fontSize: 14 }}>{n.subject || n.event?.replace(/_/g, ' ')}</div>
                {nameMap[n.employeeId] && (
                  <div style={{ fontSize: 11, color: '#94a3b8', marginTop: 2 }}>Re: {nameMap[n.employeeId]}</div>
                )}
              </div>
              <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                {channelBadge(n.channel)}
                <span style={{ fontSize: 11, color: '#94a3b8' }}>
                  {n.createdAt ? new Date(n.createdAt).toLocaleString() : '—'}
                </span>
              </div>
            </div>
            <div style={{ fontSize: 13, color: '#475569' }}>{n.message}</div>
          </div>
        ))
      )}
    </Layout>
  );
}
