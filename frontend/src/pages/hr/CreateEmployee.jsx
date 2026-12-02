import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { createEmployee, getEmployees } from '../../api.js';

const BLANK = { name: '', email: '', role: '', department: '', managerId: '', startDate: '' };

export default function CreateEmployee() {
  const [form, setForm]       = useState(BLANK);
  const [managers, setManagers] = useState([]);
  const [saving, setSaving]   = useState(false);
  const [error, setError]     = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    getEmployees({ role: 'MANAGER' }).then(r => setManagers(r.data)).catch(() => {});
  }, []);

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }));

  const submit = async e => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      await createEmployee({ ...form, managerId: form.managerId || null });
      navigate('/hr/employees');
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to create employee');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Layout role="hr" title="Add Employee">
      {error && <div className="alert alert-error">{error}</div>}
      <div className="card">
        <form onSubmit={submit}>
          <div className="form-grid">
            <div className="form-group">
              <label>Full Name *</label>
              <input required value={form.name} onChange={e => set('name', e.target.value)} placeholder="Jane Doe" />
            </div>
            <div className="form-group">
              <label>Email *</label>
              <input required type="email" value={form.email} onChange={e => set('email', e.target.value)} placeholder="jane@company.com" />
            </div>
            <div className="form-group">
              <label>Role *</label>
              <select required value={form.role} onChange={e => set('role', e.target.value)}>
                <option value="">Select role…</option>
                <option>ENGINEER</option>
                <option>MANAGER</option>
                <option>ANALYST</option>
                <option>DESIGNER</option>
                <option>HR</option>
                <option>IT_ADMIN</option>
              </select>
            </div>
            <div className="form-group">
              <label>Department *</label>
              <input required value={form.department} onChange={e => set('department', e.target.value)} placeholder="Engineering" />
            </div>
            <div className="form-group">
              <label>Manager</label>
              <select value={form.managerId} onChange={e => set('managerId', e.target.value)}>
                <option value="">No manager</option>
                {managers.map(m => <option key={m.id} value={m.id}>{m.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Start Date *</label>
              <input required type="date" value={form.startDate} onChange={e => set('startDate', e.target.value)} />
            </div>
          </div>
          <div style={{ marginTop: 24, display: 'flex', gap: 12 }}>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Create Employee'}</button>
            <button type="button" className="btn btn-secondary" onClick={() => navigate('/hr/employees')}>Cancel</button>
          </div>
        </form>
      </div>
    </Layout>
  );
}
