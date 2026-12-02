import { NavLink, useNavigate } from 'react-router-dom';

const NAV = {
  hr: [
    { to: '/hr/employees',     label: 'Employees' },
    { to: '/hr/employees/new', label: 'Add Employee' },
    { to: '/hr/overdue',       label: 'Overdue Tasks' },
    { to: '/hr/progress',      label: 'Progress' },
  ],
  manager: [
    { to: '/manager',          label: 'Team Progress' },
  ],
  joiner: [],
  it: [
    { to: '/it/tasks',           label: 'My Tasks' },
    { to: '/it/provisioning',    label: 'Provisioning' },
    { to: '/it/circuit-breaker', label: 'Circuit Breaker' },
  ],
};

const ROLE_LABELS = {
  hr:      'HR Admin',
  manager: 'Manager',
  joiner:  'New Joiner',
  it:      'IT Admin',
};

export default function Layout({ role, title, children }) {
  const navigate = useNavigate();
  const links = NAV[role] || [];

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-header">
          <h2>Onboarding</h2>
          <p>{ROLE_LABELS[role]}</p>
        </div>
        <nav>
          {links.map(l => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => isActive ? 'active' : ''}>
              {l.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <a onClick={() => navigate('/')} style={{ cursor: 'pointer' }}>← Switch Role</a>
        </div>
      </aside>

      <div className="main-content">
        <div className="page-header">
          <h1>{title}</h1>
        </div>
        <div className="page-body">{children}</div>
      </div>
    </div>
  );
}
