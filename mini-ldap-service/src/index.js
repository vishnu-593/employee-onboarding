require('dotenv').config();
const express = require('express');

const app  = express();
const PORT = process.env.PORT || 3005;
app.use(express.json());

// In-memory state — toggle via admin endpoint for demo without restart
// States: 'healthy' | 'slow' | 'down'
let state = process.env.MINI_LDAP_INITIAL_STATE || 'healthy';

const tools = ['github', 'btp', 'jira', 'vpn', 'device', 'sap-erp', 'crm'];

// Admin endpoint — switch state for circuit breaker demo
app.post('/mini-ldap/admin/set-state', (req, res) => {
  const { newState } = req.body;
  if (!['healthy', 'slow', 'down'].includes(newState)) {
    return res.status(400).json({ error: 'newState must be healthy | slow | down' });
  }
  const prev = state;
  state = newState;
  console.log(`[MiniLDAP] State changed: ${prev} → ${state}`);
  res.json({ previous: prev, current: state });
});

app.get('/mini-ldap/admin/state', (req, res) => {
  res.json({ state });
});

// Generic tool provisioning handler
const handleProvision = (tool) => async (req, res) => {
  const { employeeId, name, email } = req.body;
  console.log(`[MiniLDAP] Provision ${tool} for ${name || employeeId} | state=${state}`);

  if (state === 'down') {
    // Simulate full outage — let the circuit breaker's timeout fire
    return;
  }

  if (state === 'slow') {
    await new Promise(r => setTimeout(r, 4000)); // 4s > 3s timeout → triggers failure
  }

  res.json({
    tool,
    employeeId,
    status:        'PROVISIONED',
    account:       `${(name || 'user').toLowerCase().replace(/\s+/, '.')}@corporate.ldap`,
    provisionedAt: new Date(),
  });
};

// Register one route per tool
tools.forEach(tool => {
  app.post(`/mini-ldap/${tool}`, handleProvision(tool));
});

app.get('/health', (req, res) => {
  res.json({ status: 'UP', service: 'mini-ldap-service', state, uptime: process.uptime() });
});

app.listen(PORT, () => {
  console.log(`Mini LDAP Service running on port ${PORT} [initial state: ${state}]`);
  console.log('  POST /mini-ldap/admin/set-state  { "newState": "healthy"|"slow"|"down" }');
});
