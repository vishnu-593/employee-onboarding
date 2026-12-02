import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { getEmployees, updateStatus, offboardEmployee } from '../../api.js';

const statusBadge = s => {
  const map = { ACTIVE: 'badge-green', INACTIVE: 'badge-grey', OFFBOARDED: 'badge-red', PENDING: 'badge-yellow' };
  return <span className={`badge ${map[s] || 'badge-grey'}`}>{s}</span>;
};

export default function EmployeeList() {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState('');
  const navigate = useNavigate();

  const load = () => {
    setLoading(true);
    getEmployees()
      .then(r => setEmployees(r.data))
      .catch(() => setError('Failed to load employees'))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleStatusChange = async (id, status) => {
    try {
      await updateStatus(id, status);
      load();
    } catch {
      alert('Failed to update status');
    }
  };

  const handleOffboard = async (id, name) => {
    if (!confirm(`Offboard ${name}? This will trigger removal.`)) return;
    try {
      await offboardEmployee(id);
      load();
    } catch {
      alert('Failed to offboard employee');
    }
  };

  return (
    <Layout role="hr" title="Employees">
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 16 }}>
        <button className="btn btn-primary" onClick={() => navigate('/hr/employees/new')}>+ Add Employee</button>
      </div>
      <div className="card">
        {loading ? (
          <div className="spinner">Loading…</div>
        ) : employees.length === 0 ? (
          <div className="empty-state"><p>No employees found</p></div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th><th>Email</th><th>Department</th><th>Role</th><th>Status</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {employees.map(e => (
                  <tr key={e.id}>
                    <td>
                      <a style={{ color: '#3b82f6', cursor: 'pointer' }} onClick={() => navigate(`/hr/employees/${e.id}`)}>
                        {e.name}
                      </a>
                    </td>
                    <td>{e.email}</td>
                    <td>{e.department}</td>
                    <td>{e.role}</td>
                    <td>{statusBadge(e.status)}</td>
                    <td style={{ display: 'flex', gap: 8 }}>
                      {e.status !== 'ACTIVE' && (
                        <button className="btn btn-sm btn-success" onClick={() => handleStatusChange(e.id, 'ACTIVE')}>Activate</button>
                      )}
                      {e.status === 'ACTIVE' && (
                        <button className="btn btn-sm btn-danger" onClick={() => handleOffboard(e.id, e.name)}>Offboard</button>
                      )}
                    </td>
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
