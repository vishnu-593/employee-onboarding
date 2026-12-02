import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { getEmployee, updateEmployee, updateStatus, getChecklist, getProvisioning, getNotifications } from '../../api.js';

const statusBadge = s => {
  const map = { ACTIVE: 'badge-green', INACTIVE: 'badge-grey', OFFBOARDED: 'badge-red', PENDING: 'badge-yellow' };
  return <span className={`badge ${map[s] || 'badge-grey'}`}>{s}</span>;
};

export default function EmployeeProfile() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [emp, setEmp]           = useState(null);
  const [checklist, setChecklist] = useState([]);
  const [provisions, setProvisions] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [editing, setEditing]   = useState(false);
  const [form, setForm]         = useState({});
  const [error, setError]       = useState('');

  useEffect(() => {
    Promise.all([
      getEmployee(id),
      getChecklist(id).catch(() => ({ data: [] })),
      getProvisioning(id).catch(() => ({ data: [] })),
    ]).then(([e, c, p]) => {
      setEmp(e.data);
      setForm({ name: e.data.name, email: e.data.email, role: e.data.role, department: e.data.department });
      setChecklist(c.data?.tasks || c.data || []);
      setProvisions(Array.isArray(p.data) ? p.data : [p.data]);
    }).catch(() => setError('Failed to load')).finally(() => setLoading(false));
  }, [id]);

  const saveEdit = async e => {
    e.preventDefault();
    try {
      await updateEmployee(id, form);
      setEmp(prev => ({ ...prev, ...form }));
      setEditing(false);
    } catch {
      alert('Update failed');
    }
  };

  if (loading) return <Layout role="hr" title="Employee Profile"><div className="spinner">Loading…</div></Layout>;
  if (!emp)    return <Layout role="hr" title="Employee Profile"><div className="alert alert-error">{error}</div></Layout>;

  const done  = checklist.filter(t => t.status === 'DONE').length;
  const total = checklist.length;

  return (
    <Layout role="hr" title={emp.name}>
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'flex', gap: 20, marginBottom: 20 }}>
        <div className="card" style={{ flex: 1 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <h3>Details</h3>
            <button className="btn btn-sm btn-secondary" onClick={() => setEditing(v => !v)}>{editing ? 'Cancel' : 'Edit'}</button>
          </div>
          {editing ? (
            <form onSubmit={saveEdit}>
              <div className="form-grid">
                {['name','email','role','department'].map(k => (
                  <div className="form-group" key={k}>
                    <label>{k.charAt(0).toUpperCase() + k.slice(1)}</label>
                    <input value={form[k]} onChange={e => setForm(f => ({ ...f, [k]: e.target.value }))} />
                  </div>
                ))}
              </div>
              <button type="submit" className="btn btn-primary" style={{ marginTop: 16 }}>Save</button>
            </form>
          ) : (
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, fontSize: 14 }}>
              {[['ID', emp.id], ['Email', emp.email], ['Role', emp.role], ['Dept', emp.department], ['Start', emp.startDate], ['Status', statusBadge(emp.status)]].map(([l, v]) => (
                <div key={l}><div style={{ color: '#94a3b8', fontSize: 11, marginBottom: 2 }}>{l}</div><div>{v}</div></div>
              ))}
            </div>
          )}
        </div>

        <div className="card" style={{ width: 240 }}>
          <h3>Checklist</h3>
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: 36, fontWeight: 700, color: '#3b82f6' }}>{total ? Math.round(done/total*100) : 0}%</div>
            <div style={{ fontSize: 12, color: '#94a3b8' }}>{done}/{total} tasks done</div>
            <div className="progress-bar-wrap" style={{ marginTop: 12 }}>
              <div className="progress-bar" style={{ width: `${total ? (done/total*100) : 0}%` }} />
            </div>
          </div>
        </div>
      </div>

      <div className="card">
        <h3>Tool Provisioning</h3>
        {provisions.length === 0 || !provisions[0] ? (
          <div className="empty-state"><p>No provisioning data</p></div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Tool</th><th>Status</th></tr></thead>
              <tbody>
                {(provisions[0]?.provisions || []).map(p => (
                  <tr key={p.tool}>
                    <td>{p.tool}</td>
                    <td><span className={`badge ${p.status === 'DONE' ? 'badge-green' : p.status === 'FAILED' ? 'badge-red' : 'badge-yellow'}`}>{p.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </Layout>
  );
}
