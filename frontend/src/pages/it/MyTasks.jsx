import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getITTasks, completeTask, getEmployees } from '../../api.js';

export default function MyTasks() {
  const [tasks, setTasks]       = useState([]);
  const [nameMap, setNameMap]   = useState({});
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([
      getITTasks({ owner: 'IT', status: 'PENDING' }),
      getEmployees({}).catch(() => ({ data: [] })),
    ]).then(([t, e]) => {
      setTasks(t.data?.tasks || t.data || []);
      const map = {};
      (Array.isArray(e.data) ? e.data : []).forEach(emp => { map[emp.id] = emp.name; });
      setNameMap(map);
    }).catch(() => setError('Failed to load tasks'))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const complete = async (empId, taskId) => {
    try {
      await completeTask(empId, taskId);
      setTasks(prev => prev.filter(t => (t._id || t.id) !== taskId));
    } catch {
      alert('Failed to mark complete');
    }
  };

  return (
    <Layout role="it" title="My IT Tasks">
      {error && <div className="alert alert-error">{error}</div>}
      <div className="card">
        {loading ? (
          <div className="spinner">Loading…</div>
        ) : tasks.length === 0 ? (
          <div className="empty-state"><p>No pending IT tasks</p></div>
        ) : (
          <>
            <div className="alert alert-info" style={{ marginBottom: 16 }}>{tasks.length} task{tasks.length > 1 ? 's' : ''} pending</div>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Employee</th><th>Task</th><th>Due</th><th>Status</th><th>Action</th></tr>
                </thead>
                <tbody>
                  {tasks.map(t => {
                    const tid = t._id || t.id;
                    return (
                      <tr key={tid}>
                        <td>{nameMap[t.employeeId] || t.employeeId}</td>
                        <td>{t.title}</td>
                        <td>{t.dueDate ? new Date(t.dueDate).toLocaleDateString() : '—'}</td>
                        <td><span className="badge badge-yellow">{t.status}</span></td>
                        <td>
                          <button className="btn btn-sm btn-success" onClick={() => complete(t.employeeId, tid)}>Mark Done</button>
                        </td>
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
