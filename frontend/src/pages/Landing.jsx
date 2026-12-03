import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getEmployees } from '../api.js';
import { setCurrentUser } from '../currentUser.js';

const ROLES = [
  { key: 'hr',      label: 'HR Admin',   desc: 'Manage employees, track onboarding progress', color: '#3b82f6', required: false },
  { key: 'manager', label: 'Manager',    desc: 'View your team and set goals',                 color: '#8b5cf6', required: true  },
  { key: 'joiner',  label: 'New Joiner', desc: 'Complete your onboarding checklist',           color: '#10b981', required: true  },
  { key: 'it',      label: 'IT Admin',   desc: 'Provision tools and manage tasks',             color: '#f59e0b', required: false },
];

const ROLE_PATHS = {
  hr:      '/hr/employees',
  manager: '/manager',
  joiner:  null,        // dynamic — /joiner/{id}/checklist
  it:      '/it/tasks',
};

export default function Landing() {
  const navigate = useNavigate();
  const [selected, setSelected] = useState(null);
  const [email, setEmail]       = useState('');
  const [loading, setLoading]   = useState(false);
  const [error, setError]       = useState('');

  const role = ROLES.find(r => r.key === selected);

  const handleRoleClick = (key) => {
    setSelected(key);
    setEmail('');
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res = await getEmployees({ email: email.trim() });
      const list = Array.isArray(res.data) ? res.data : [];
      const emp  = list[0] || null;

      if (!emp && role.required) {
        setError('No employee found with this email. Ask HR to create your profile first.');
        return;
      }

      setCurrentUser(emp ? { ...emp, uiRole: selected } : { uiRole: selected, name: 'Guest' });

      if (selected === 'joiner') {
        navigate(`/joiner/${emp.id}/checklist`);
      } else {
        navigate(ROLE_PATHS[selected]);
      }
    } catch {
      setError('Failed to look up employee. Check your connection.');
    } finally {
      setLoading(false);
    }
  };

  const handleSkip = () => {
    setCurrentUser({ uiRole: selected, name: 'Guest' });
    navigate(ROLE_PATHS[selected]);
  };

  return (
    <div style={{ minHeight: '100vh', background: '#0f172a', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '40px 20px' }}>
      <h1 style={{ color: '#f8fafc', fontSize: '28px', marginBottom: '8px', fontWeight: 700 }}>Employee Onboarding System</h1>
      <p style={{ color: '#94a3b8', marginBottom: '48px', fontSize: '15px' }}>Select your role to continue</p>

      {!selected ? (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 320px)', gap: '20px' }}>
          {ROLES.map(r => (
            <button
              key={r.key}
              onClick={() => handleRoleClick(r.key)}
              style={{ background: '#1e293b', border: `2px solid ${r.color}22`, borderRadius: '12px', padding: '28px', textAlign: 'left', cursor: 'pointer', transition: 'all 0.2s' }}
              onMouseEnter={e => { e.currentTarget.style.borderColor = r.color; e.currentTarget.style.transform = 'translateY(-2px)'; }}
              onMouseLeave={e => { e.currentTarget.style.borderColor = `${r.color}22`; e.currentTarget.style.transform = 'none'; }}
            >
              <div style={{ width: 10, height: 10, borderRadius: '50%', background: r.color, marginBottom: 14 }} />
              <div style={{ color: '#f8fafc', fontSize: '17px', fontWeight: 600, marginBottom: 6 }}>{r.label}</div>
              <div style={{ color: '#64748b', fontSize: '13px' }}>{r.desc}</div>
            </button>
          ))}
        </div>
      ) : (
        <div style={{ background: '#1e293b', border: `2px solid ${role.color}44`, borderRadius: '12px', padding: '36px', width: '360px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 24 }}>
            <div style={{ width: 10, height: 10, borderRadius: '50%', background: role.color }} />
            <span style={{ color: '#f8fafc', fontSize: '17px', fontWeight: 600 }}>{role.label}</span>
          </div>

          <form onSubmit={handleSubmit}>
            <label style={{ color: '#94a3b8', fontSize: '13px', display: 'block', marginBottom: 6 }}>
              Your work email {role.required ? '' : '(optional)'}
            </label>
            <input
              type="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              placeholder="you@company.com"
              required={role.required}
              style={{ width: '100%', padding: '10px 12px', borderRadius: 8, border: '1px solid #334155', background: '#0f172a', color: '#f8fafc', fontSize: '14px', boxSizing: 'border-box', marginBottom: 12 }}
            />
            {error && <div style={{ color: '#f87171', fontSize: '13px', marginBottom: 12 }}>{error}</div>}
            <button
              type="submit"
              disabled={loading}
              style={{ width: '100%', padding: '10px', borderRadius: 8, background: role.color, color: '#fff', fontWeight: 600, border: 'none', cursor: 'pointer', fontSize: '14px', marginBottom: 10 }}
            >
              {loading ? 'Looking up…' : 'Continue'}
            </button>
            {!role.required && (
              <button
                type="button"
                onClick={handleSkip}
                style={{ width: '100%', padding: '10px', borderRadius: 8, background: 'transparent', color: '#64748b', border: '1px solid #334155', cursor: 'pointer', fontSize: '13px' }}
              >
                Skip — enter as guest
              </button>
            )}
            <button
              type="button"
              onClick={() => setSelected(null)}
              style={{ width: '100%', padding: '8px', marginTop: 8, background: 'transparent', color: '#475569', border: 'none', cursor: 'pointer', fontSize: '13px' }}
            >
              ← Back to roles
            </button>
          </form>
        </div>
      )}
    </div>
  );
}
