import { useEffect, useState } from 'react';
import { useParams, useNavigate, NavLink } from 'react-router-dom';
import { getNotifications } from '../../api.js';

const channelBadge = ch => {
  const map = { email: 'badge-blue', in_app: 'badge-grey', 'in-app': 'badge-grey', both: 'badge-green' };
  return <span className={`badge ${map[ch] || 'badge-grey'}`}>{ch}</span>;
};

export default function MyNotifications() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [notifs, setNotifs]   = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState('');

  useEffect(() => {
    getNotifications(id, { role: 'joiner' })
      .then(r => setNotifs(Array.isArray(r.data) ? r.data : []))
      .catch(() => setError('Failed to load notifications'))
      .finally(() => setLoading(false));
  }, [id]);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-header"><h2>Onboarding</h2><p>New Joiner</p></div>
        <nav>
          <NavLink to={`/joiner/${id}/checklist`}    className={({ isActive }) => isActive ? 'active' : ''}>My Checklist</NavLink>
          <NavLink to={`/joiner/${id}/profile`}      className={({ isActive }) => isActive ? 'active' : ''}>My Profile</NavLink>
          <NavLink to={`/joiner/${id}/notifications`} className={({ isActive }) => isActive ? 'active' : ''}>Notifications</NavLink>
        </nav>
        <div className="sidebar-footer"><a onClick={() => navigate('/')} style={{ cursor: 'pointer' }}>← Switch Role</a></div>
      </aside>
      <div className="main-content">
        <div className="page-header"><h1>Notifications</h1></div>
        <div className="page-body">
          {error && <div className="alert alert-error">{error}</div>}
          {loading ? (
            <div className="spinner">Loading…</div>
          ) : notifs.length === 0 ? (
            <div className="card"><div className="empty-state"><p>No notifications yet</p></div></div>
          ) : (
            notifs.map((n, i) => (
              <div key={n.id || i} className="card" style={{ padding: '16px 20px', marginBottom: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 6 }}>
                  <div style={{ fontWeight: 600, fontSize: 14 }}>
                    {n.subject || n.event?.replace(/_/g, ' ') || '—'}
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
        </div>
      </div>
    </div>
  );
}
