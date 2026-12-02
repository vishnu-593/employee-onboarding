import { useEffect, useState } from 'react';
import { useParams, useNavigate, NavLink } from 'react-router-dom';
import { getChecklist, completeTask, addTask } from '../../api.js';

export default function MyChecklist() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [tasks, setTasks]       = useState([]);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');
  const [newTask, setNewTask]   = useState({ title: '', description: '', owner: 'JOINER', dueDate: '' });
  const [adding, setAdding]     = useState(false);
  const [showForm, setShowForm] = useState(false);

  const load = () => {
    getChecklist(id)
      .then(r => setTasks(r.data?.tasks || r.data || []))
      .catch(() => setError('Failed to load checklist'))
      .finally(() => setLoading(false));
  };

  useEffect(load, [id]);

  const complete = async taskId => {
    try {
      await completeTask(id, taskId);
      setTasks(prev => prev.map(t => t._id === taskId || t.id === taskId ? { ...t, status: 'DONE' } : t));
    } catch {
      alert('Failed to mark task complete');
    }
  };

  const submitNew = async e => {
    e.preventDefault();
    setAdding(true);
    try {
      await addTask(id, newTask);
      setNewTask({ title: '', description: '', owner: 'JOINER', dueDate: '' });
      setShowForm(false);
      load();
    } catch {
      alert('Failed to add task');
    } finally {
      setAdding(false);
    }
  };

  const done  = tasks.filter(t => t.status === 'DONE').length;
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
          <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
            <span style={{ fontSize: 13, color: '#64748b' }}>{done}/{total} complete ({pct}%)</span>
            <button className="btn btn-sm btn-primary" onClick={() => setShowForm(v => !v)}>+ Add Task</button>
          </div>
        </div>
        <div className="page-body">
          {error && <div className="alert alert-error">{error}</div>}

          {showForm && (
            <div className="card">
              <h3>Add Task</h3>
              <form onSubmit={submitNew}>
                <div className="form-grid">
                  <div className="form-group form-full">
                    <label>Title *</label>
                    <input required value={newTask.title} onChange={e => setNewTask(t => ({ ...t, title: e.target.value }))} />
                  </div>
                  <div className="form-group form-full">
                    <label>Description</label>
                    <input value={newTask.description} onChange={e => setNewTask(t => ({ ...t, description: e.target.value }))} />
                  </div>
                  <div className="form-group">
                    <label>Due Date</label>
                    <input type="date" value={newTask.dueDate} onChange={e => setNewTask(t => ({ ...t, dueDate: e.target.value }))} />
                  </div>
                </div>
                <div style={{ display: 'flex', gap: 10, marginTop: 16 }}>
                  <button type="submit" className="btn btn-primary" disabled={adding}>{adding ? 'Adding…' : 'Add'}</button>
                  <button type="button" className="btn btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                </div>
              </form>
            </div>
          )}

          <div className="card">
            {loading ? (
              <div className="spinner">Loading…</div>
            ) : tasks.length === 0 ? (
              <div className="empty-state"><p>No tasks assigned yet</p></div>
            ) : (
              <div>
                {tasks.map(t => {
                  const tid = t._id || t.id;
                  const done = t.status === 'DONE';
                  return (
                    <div key={tid} style={{ display: 'flex', alignItems: 'flex-start', gap: 12, padding: '14px 0', borderBottom: '1px solid #f1f5f9' }}>
                      <input type="checkbox" checked={done} onChange={() => !done && complete(tid)} style={{ marginTop: 3, cursor: done ? 'default' : 'pointer' }} readOnly={done} />
                      <div style={{ flex: 1 }}>
                        <div style={{ fontWeight: 500, textDecoration: done ? 'line-through' : 'none', color: done ? '#94a3b8' : '#1e293b' }}>{t.title}</div>
                        {t.description && <div style={{ fontSize: 12, color: '#64748b', marginTop: 2 }}>{t.description}</div>}
                        <div style={{ display: 'flex', gap: 8, marginTop: 6 }}>
                          <span className={`badge ${done ? 'badge-green' : 'badge-yellow'}`}>{t.status}</span>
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
