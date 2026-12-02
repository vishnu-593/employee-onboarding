import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getEmployees } from '../../api.js';

export default function JoinerEntry() {
  const [email, setEmail]     = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState('');
  const navigate = useNavigate();

  const proceed = async () => {
    if (!email.trim()) { setError('Please enter your work email'); return; }
    setError('');
    setLoading(true);
    try {
      const res = await getEmployees({ email: email.trim() });
      const employees = Array.isArray(res.data) ? res.data : [];
      if (employees.length === 0) {
        setError('No employee found with that email. Contact HR if you just joined.');
        return;
      }
      const emp = employees[0];
      navigate(`/joiner/${emp.id}/checklist`);
    } catch {
      setError('Could not look up your account. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="id-entry">
      <div className="id-entry-card">
        <h2>Welcome, New Joiner!</h2>
        <p>Enter your work email to access your onboarding dashboard</p>
        {error && <div className="alert alert-error" style={{ textAlign: 'left' }}>{error}</div>}
        <input
          type="email"
          value={email}
          onChange={e => setEmail(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && proceed()}
          placeholder="e.g. jane@company.com"
          autoFocus
        />
        <button className="btn btn-primary" onClick={proceed} disabled={loading}>
          {loading ? 'Looking up…' : 'Continue →'}
        </button>
        <div style={{ marginTop: 16 }}>
          <a onClick={() => navigate('/')} style={{ color: '#64748b', fontSize: 13, cursor: 'pointer' }}>← Switch role</a>
        </div>
      </div>
    </div>
  );
}
