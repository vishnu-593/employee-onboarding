import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getOverdueTasks, getEmployees } from '../../api.js';

export default function OverdueTasks() {
  const [tasks, setTasks]       = useState([]);
  const [nameMap, setNameMap]   = useState({});
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');

  useEffect(() => {
    Promise.all([getOverdueTasks(), getEmployees({})])
      .then(([taskRes, empRes]) => {
        const employees = Array.isArray(empRes.data) ? empRes.data : [];
        const map = {};
        employees.forEach(e => { map[e.id] = e.name; });
        setNameMap(map);
        setTasks(taskRes.data || []);
      })
      .catch(() => setError('Failed to load overdue tasks'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <Layout role="hr" title="Overdue Tasks">
      {error && <div className="alert alert-error">{error}</div>}
      <div className="card">
        {loading ? (
          <div className="spinner">Loading…</div>
        ) : tasks.length === 0 ? (
          <div className="empty-state"><p>No overdue tasks — great job!</p></div>
        ) : (
          <>
            <div className="alert alert-error" style={{ marginBottom: 16 }}>
              {tasks.length} overdue task{tasks.length > 1 ? 's' : ''} need attention
            </div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Employee</th><th>Task</th><th>Due Date</th><th>Days Overdue</th></tr>
                </thead>
                <tbody>
                  {tasks.map((t, i) => {
                    const due = new Date(t.dueDate);
                    const days = Math.floor((Date.now() - due) / 86400000);
                    return (
                      <tr key={i}>
                        <td>{nameMap[t.employeeId] || t.employeeId}</td>
                        <td>{t.title}</td>
                        <td>{due.toLocaleDateString()}</td>
                        <td><span className="badge badge-red">{days}d</span></td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>
    </Layout>
  );
}
