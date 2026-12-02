import { useNavigate } from 'react-router-dom';

const ROLES = [
  { key: 'hr',      label: 'HR Admin',   desc: 'Manage employees, track onboarding progress', path: '/hr/employees',   color: '#3b82f6' },
  { key: 'manager', label: 'Manager',    desc: 'View your team and set goals',                 path: '/manager',        color: '#8b5cf6' },
  { key: 'joiner',  label: 'New Joiner', desc: 'Complete your onboarding checklist',           path: '/joiner',         color: '#10b981' },
  { key: 'it',      label: 'IT Admin',   desc: 'Provision tools and manage tasks',             path: '/it/tasks',       color: '#f59e0b' },
];

export default function Landing() {
  const navigate = useNavigate();

  return (
    <div style={{ minHeight: '100vh', background: '#0f172a', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '40px 20px' }}>
      <h1 style={{ color: '#f8fafc', fontSize: '28px', marginBottom: '8px', fontWeight: 700 }}>Employee Onboarding System</h1>
      <p style={{ color: '#94a3b8', marginBottom: '48px', fontSize: '15px' }}>Select your role to continue</p>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 320px)', gap: '20px' }}>
        {ROLES.map(r => (
          <button
            key={r.key}
            onClick={() => navigate(r.path)}
            style={{
              background: '#1e293b',
              border: `2px solid ${r.color}22`,
              borderRadius: '12px',
              padding: '28px',
              textAlign: 'left',
              cursor: 'pointer',
              transition: 'all 0.2s',
            }}
            onMouseEnter={e => { e.currentTarget.style.borderColor = r.color; e.currentTarget.style.transform = 'translateY(-2px)'; }}
            onMouseLeave={e => { e.currentTarget.style.borderColor = `${r.color}22`; e.currentTarget.style.transform = 'none'; }}
          >
            <div style={{ width: 10, height: 10, borderRadius: '50%', background: r.color, marginBottom: 14 }} />
            <div style={{ color: '#f8fafc', fontSize: '17px', fontWeight: 600, marginBottom: 6 }}>{r.label}</div>
            <div style={{ color: '#64748b', fontSize: '13px' }}>{r.desc}</div>
          </button>
        ))}
      </div>
    </div>
  );
}
