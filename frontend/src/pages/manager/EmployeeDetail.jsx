import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { getEmployee, getChecklist, addGoal } from '../../api.js';

export default function EmployeeDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [emp, setEmp]           = useState(null);
  const [checklist, setChecklist] = useState([]);
  const [goal, setGoal]         = useState({ title: '', description: '', targetDate: '' });
  const [saving, setSaving]     = useState(false);
  const [msg, setMsg]           = useState('');
  const [loading, setLoading]   = useState(true);

  useEffect(() => {
    Promise.all([
      getEmployee(id),
      getChecklist(id).catch(() => ({ data: { tasks: [] } })),
    ]).then(([e, c]) => {
      setEmp(e.data);
      setChecklist(c.data?.tasks || c.data || []);
    }).catch(() => {}).finally(() => setLoading(false));
  }, [id]);

  const submitGoal = async e => {
    e.preventDefault();
    setSaving(true);
    setMsg('');
    try {
      const res = await addGoal(id, goal);
      setEmp(res.data);
      setMsg('Goal added successfully');
      setGoal({ title: '', description: '', targetDate: '' });
    } catch {
      setMsg('Failed to add goal');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <Layout role="manager" title="Employee Detail"><div className="spinner">Loading…</div></Layout>;

  const done  = checklist.filter(t => t.status === 'COMPLETED').length;
  const total = checklist.length;
  const pct   = total ? Math.round((done / total) * 100) : 0;

  return (
    <Layout role="manager" title={emp?.name || 'Employee Detail'}>
      <button className="btn btn-secondary btn-sm" style={{ marginBottom: 16 }} onClick={() => navigate('/manager')}>← Back</button>

      <div style={{ display: 'flex', gap: 20, marginBottom: 20 }}>
        <div className="card" style={{ flex: 1 }}>
          <h3>Info</h3>
          <div style={{ fontSize: 14, display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
            {[['Email', emp?.email], ['Role', emp?.role], ['Dept', emp?.department], ['Status', emp?.status]].map(([l, v]) => (
              <div key={l}><div style={{ color: '#94a3b8', fontSize: 11 }}>{l}</div><div>{v}</div></div>
            ))}
          </div>
        </div>
        <div className="card" style={{ width: 220 }}>
          <h3>Checklist Progress</h3>
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: 32, fontWeight: 700, color: '#3b82f6' }}>{pct}%</div>
            <div style={{ fontSize: 12, color: '#94a3b8' }}>{done}/{total} done</div>
          </div>
        </div>
      </div>

      <div className="card">
        <h3>Checklist Tasks</h3>
        {checklist.length === 0 ? (
          <div className="empty-state"><p>No tasks yet</p></div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Task</th><th>Owner</th><th>Status</th></tr></thead>
              <tbody>
                {checklist.map(t => (
                  <tr key={t._id || t.id}>
                    <td>{t.title}</td>
                    <td>{t.owner}</td>
                    <td><span className={`badge ${t.status === 'DONE' ? 'badge-green' : 'badge-yellow'}`}>{t.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card">
        <h3>Goals</h3>
        {(() => {
          let goals = [];
          try { goals = JSON.parse(emp?.goals || '[]'); } catch {}
          return goals.length === 0 ? (
            <div className="empty-state"><p>No goals set yet</p></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Goal</th><th>Description</th><th>Target Date</th></tr></thead>
                <tbody>
                  {goals.map((g, i) => (
                    <tr key={i}>
                      <td>{g.title}</td>
                      <td>{g.description || '—'}</td>
                      <td>{g.targetDate || '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          );
        })()}
      </div>

      <div className="card">
        <h3>Add Goal</h3>
        {msg && <div className={`alert ${msg.includes('success') ? 'alert-success' : 'alert-error'}`}>{msg}</div>}
        <form onSubmit={submitGoal}>
          <div className="form-grid">
            <div className="form-group form-full">
              <label>Goal Title *</label>
              <input required value={goal.title} onChange={e => setGoal(g => ({ ...g, title: e.target.value }))} placeholder="e.g. Complete onboarding training" />
            </div>
            <div className="form-group form-full">
              <label>Description</label>
              <textarea rows={2} value={goal.description} onChange={e => setGoal(g => ({ ...g, description: e.target.value }))} />
            </div>
            <div className="form-group">
              <label>Target Date</label>
              <input type="date" value={goal.targetDate} onChange={e => setGoal(g => ({ ...g, targetDate: e.target.value }))} />
            </div>
          </div>
          <button type="submit" className="btn btn-primary" style={{ marginTop: 16 }} disabled={saving}>{saving ? 'Saving…' : 'Add Goal'}</button>
        </form>
      </div>
    </Layout>
  );
}
