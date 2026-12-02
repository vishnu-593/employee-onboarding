import axios from 'axios';

const API = '/api';

// ── Profile Service ──────────────────────────────────────────
export const createEmployee    = (data)         => axios.post(`${API}/employees`, data);
export const getEmployees      = (params)       => axios.get(`${API}/employees`, { params });
export const getEmployee       = (id)           => axios.get(`${API}/employees/${id}`);
export const updateEmployee    = (id, data)     => axios.put(`${API}/employees/${id}`, data);
export const updateStatus      = (id, status)   => axios.patch(`${API}/employees/${id}/status`, { status });
export const updatePersonal    = (id, data)     => axios.patch(`${API}/employees/${id}/personal`, data);
export const addGoal           = (id, data)     => axios.post(`${API}/employees/${id}/goals?role=manager`, data);
export const offboardEmployee  = (id)           => axios.delete(`${API}/employees/${id}`);

// ── Checklist Service ────────────────────────────────────────
export const getChecklist      = (empId, params) => axios.get(`${API}/checklist/${empId}`, { params });
export const completeTask      = (empId, taskId) => axios.patch(`${API}/checklist/${empId}/tasks/${taskId}/complete`);
export const addTask           = (empId, data)   => axios.post(`${API}/checklist/${empId}/tasks`, data);
export const deleteTask        = (empId, taskId) => axios.delete(`${API}/checklist/${empId}/tasks/${taskId}`);
export const getOverdueTasks   = ()              => axios.get(`${API}/checklist/overdue?role=HR`);
export const getProgress       = (role)          => axios.get(`${API}/checklist/progress?role=${role}`);
export const getITTasks        = (params)        => axios.get(`${API}/checklist/tasks`, { params });

// ── Provisioning Service ─────────────────────────────────────
export const getProvisioning      = (empId)       => axios.get(`${API}/provision/${empId}`);
export const getAllProvisions      = (params)      => axios.get(`${API}/provision`, { params });
export const retryProvision       = (empId, data) => axios.post(`${API}/provision/${empId}/retry`, data);
export const manualComplete       = (empId, data) => axios.patch(`${API}/provision/${empId}/manual-complete`, data);
export const getCircuitBreaker    = ()            => axios.get(`${API}/provision/circuit-breaker/status`);

// ── Notification Service ─────────────────────────────────────
export const getNotifications     = (empId, params) => axios.get(`${API}/notifications/${empId}`, { params });
export const getAllNotifications   = (params)        => axios.get(`${API}/notifications`, { params });
