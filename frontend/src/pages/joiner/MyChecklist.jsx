import { useEffect, useState } from 'react';
import { useParams, useNavigate, NavLink } from 'react-router-dom';
import { getChecklist, completeTask } from '../../api.js';

export default function MyChecklist() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [tasks, setTasks]       = useState([]);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');

  useEffect(() => {
    getChecklist(id)
      .then(r => setTasks(r.data?.tasks || r.data || []))
      .catch(() => setError('Failed to load checklist'))
      .finally(() => setLoading(false));
  }, [id]);

  const complete = async taskId => {
    try {
      await completeTask(id, taskId);
      setTasks(prev => prev.map(t => t._id === taskId || t.id === taskId ? { ...t, status: 'COMPLETED' } : t));
    } catch {
      alert('Failed to mark task complete');
    }
  };

  const done  = tasks.filter(t => t.status === 'COMPLETED').length;
  const total = tasks.length;
  const pct   = total ? Math.round((done / total) * 100) : 0;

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
        <div className="page-header">
          <h1>My Checklist</h1>
          <span style={{ fontSize: 13, color: '#64748b' }}>{done}/{total} complete ({pct}%)</span>
        </div>
        <div className="page-body">
          {error && <div className="alert alert-error">{error}</div>}
          <div className="card">
            {loading ? (
              <div className="spinner">Loading…</div>
            ) : tasks.length === 0 ? (
              <div className="empty-state"><p>No tasks assigned yet</p></div>
            ) : (
              <div>
                {tasks.map(t => {
                  const tid = t._id || t.id;
                  const isComplete = t.status === 'COMPLETED';
                  return (
                    <div key={tid} style={{ display: 'flex', alignItems: 'flex-start', gap: 12, padding: '14px 0', borderBottom: '1px solid #f1f5f9' }}>
                      <input type="checkbox" checked={isComplete} onChange={() => !isComplete && complete(tid)} style={{ marginTop: 3, cursor: isComplete ? 'default' : 'pointer' }} readOnly={isComplete} />
                      <div style={{ flex: 1 }}>
                        <div style={{ fontWeight: 500, textDecoration: isComplete ? 'line-through' : 'none', color: isComplete ? '#94a3b8' : '#1e293b' }}>{t.title}</div>
                        {t.description && <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>{t.description}</div>}
                        <div style={{ display: 'flex', gap: 8, marginTop: 6 }}>
                          <span className={`badge ${isComplete ? 'badge-green' : 'badge-yellow'}`}>{t.status}</span>
                          <span className="badge badge-grey">{t.owner}</span>
                          {t.dueDate && <span style={{ fontSize: 11, color: '#94a3b8' }}>Due {new Date(t.dueDate).toLocaleDateString()}</span>}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
