import { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import { getCircuitBreaker } from '../../api.js';

export default function CircuitBreakerStatus() {
  const [data, setData]       = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState('');

  const load = () => {
    setLoading(true);
    getCircuitBreaker()
      .then(r => setData(r.data))
      .catch(() => setError('Failed to load circuit breaker status'))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const stateClass = s => {
    if (!s) return '';
    const v = s.toLowerCase();
    if (v === 'closed')   return 'cb-closed';
    if (v === 'open')     return 'cb-open';
    if (v.includes('half')) return 'cb-halfopen';
    return '';
  };

  return (
    <Layout role="it" title="Circuit Breaker Status">
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'flex', gap: 16, marginBottom: 20 }}>
        <button className="btn btn-secondary" onClick={load}>Refresh</button>
      </div>
      {loading ? (
        <div className="spinner">Loading…</div>
      ) : data ? (
        <>
          <div className="card">
            <h3>LDAP Provisioning Circuit</h3>
            <div className={`cb-state ${stateClass(data.state)}`} style={{ display: 'inline-flex' }}>
              {data.state?.toUpperCase()}
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))', gap: 16, marginTop: 16 }}>
              {[
                ['Total Requests',   data.stats?.calls ?? data.requests ?? '—'],
                ['Successful',       data.stats?.successes ?? data.successes ?? '—'],
                ['Failed',           data.stats?.failures ?? data.failures ?? '—'],
                ['Timeout (ms)',     data.options?.timeout ?? '3000'],
                ['Threshold (%)',    data.options?.errorThresholdPercentage ?? '50'],
                ['Reset After (s)',  data.options?.resetTimeout ? data.options.resetTimeout / 1000 : '15'],
              ].map(([label, val]) => (
                <div className="stat-card" key={label}>
                  <div className="stat-value">{val}</div>
                  <div className="stat-label">{label}</div>
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <h3>What This Means</h3>
            <div style={{ fontSize: 14, color: '#475569', lineHeight: 1.7 }}>
              <p><strong>CLOSED</strong> — Normal operation. All LDAP calls go through.</p>
              <p><strong>OPEN</strong> — Failure threshold exceeded. Calls are blocked to protect the system. Resets after 15 seconds.</p>
              <p><strong>HALF-OPEN</strong> — Testing phase. One request is allowed through to check if LDAP recovered.</p>
            </div>
          </div>
        </>
      ) : null}
    </Layout>
  );
}
