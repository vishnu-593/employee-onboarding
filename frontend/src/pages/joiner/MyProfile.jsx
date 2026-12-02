import { useEffect, useState } from 'react';
import { useParams, useNavigate, NavLink } from 'react-router-dom';
import { getEmployee, updatePersonal } from '../../api.js';

export default function MyProfile() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [emp, setEmp]       = useState(null);
  const [form, setForm]     = useState({ phone: '', address: '', emergencyContact: '' });
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg]       = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getEmployee(id)
      .then(r => {
        setEmp(r.data);
        setForm({ phone: r.data.phone || '', address: r.data.address || '', emergencyContact: r.data.emergencyContact || '' });
      })
      .catch(() => setMsg('Failed to load profile'))
      .finally(() => setLoading(false));
  }, [id]);

  const save = async e => {
    e.preventDefault();
    setSaving(true);
    try {
      await updatePersonal(id, form);
      setMsg('Profile updated!');
      setEditing(false);
    } catch {
      setMsg('Update failed');
    } finally {
      setSaving(false);
    }
  };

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
        <div className="page-header"><h1>My Profile</h1></div>
        <div className="page-body">
          {msg && <div className={`alert ${msg.includes('updated') ? 'alert-success' : 'alert-error'}`}>{msg}</div>}
          {loading ? (
            <div className="spinner">Loading…</div>
          ) : (
            <>
              <div className="card">
                <h3>Employee Details</h3>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, fontSize: 14 }}>
                  {[['Name', emp?.name], ['Email', emp?.email], ['Role', emp?.role], ['Department', emp?.department], ['Status', emp?.status], ['Start Date', emp?.startDate ? new Date(emp.startDate).toLocaleDateString() : '—']].map(([l, v]) => (
                    <div key={l}><div style={{ color: '#94a3b8', fontSize: 11, marginBottom: 2 }}>{l}</div><div>{v || '—'}</div></div>
                  ))}
                </div>
              </div>

              <div className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <h3>Personal Info</h3>
                  <button className="btn btn-sm btn-secondary" onClick={() => setEditing(v => !v)}>{editing ? 'Cancel' : 'Edit'}</button>
                </div>
                {editing ? (
                  <form onSubmit={save}>
                    <div className="form-grid">
                      <div className="form-group">
                        <label>Phone</label>
                        <input value={form.phone} onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} placeholder="+91 98765 43210" />
                      </div>
                      <div className="form-group">
                        <label>Emergency Contact</label>
                        <input value={form.emergencyContact} onChange={e => setForm(f => ({ ...f, emergencyContact: e.target.value }))} />
                      </div>
                      <div className="form-group form-full">
                        <label>Address</label>
                        <textarea rows={2} value={form.address} onChange={e => setForm(f => ({ ...f, address: e.target.value }))} />
                      </div>
                    </div>
                    <button type="submit" className="btn btn-primary" style={{ marginTop: 16 }} disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
                  </form>
                ) : (
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, fontSize: 14 }}>
                    {[['Phone', form.phone], ['Emergency Contact', form.emergencyContact], ['Address', form.address]].map(([l, v]) => (
                      <div key={l} className={l === 'Address' ? 'form-full' : ''}><div style={{ color: '#94a3b8', fontSize: 11, marginBottom: 2 }}>{l}</div><div>{v || '—'}</div></div>
                    ))}
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
