import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Landing from './pages/Landing.jsx';

// HR Admin
import EmployeeList    from './pages/hr/EmployeeList.jsx';
import CreateEmployee  from './pages/hr/CreateEmployee.jsx';
import EmployeeProfile from './pages/hr/EmployeeProfile.jsx';
import OverdueTasks    from './pages/hr/OverdueTasks.jsx';
import Progress        from './pages/hr/Progress.jsx';
import HRNotifications from './pages/hr/HRNotifications.jsx';

// Manager
import TeamProgress    from './pages/manager/TeamProgress.jsx';
import EmployeeDetail  from './pages/manager/EmployeeDetail.jsx';

// New Joiner
import JoinerEntry       from './pages/joiner/JoinerEntry.jsx';
import MyChecklist       from './pages/joiner/MyChecklist.jsx';
import MyProfile         from './pages/joiner/MyProfile.jsx';
import MyNotifications   from './pages/joiner/MyNotifications.jsx';

// IT Admin
import MyTasks               from './pages/it/MyTasks.jsx';
import ProvisioningDashboard from './pages/it/ProvisioningDashboard.jsx';
import CircuitBreakerStatus  from './pages/it/CircuitBreakerStatus.jsx';
import ITNotifications       from './pages/it/ITNotifications.jsx';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Landing />} />

        {/* HR Admin */}
        <Route path="/hr/employees"           element={<EmployeeList />} />
        <Route path="/hr/employees/new"        element={<CreateEmployee />} />
        <Route path="/hr/employees/:id"        element={<EmployeeProfile />} />
        <Route path="/hr/overdue"              element={<OverdueTasks />} />
        <Route path="/hr/progress"             element={<Progress />} />
        <Route path="/hr/notifications"        element={<HRNotifications />} />

        {/* Manager */}
        <Route path="/manager"                 element={<TeamProgress />} />
        <Route path="/manager/employees/:id"   element={<EmployeeDetail />} />

        {/* New Joiner */}
        <Route path="/joiner"                  element={<JoinerEntry />} />
        <Route path="/joiner/:id/checklist"    element={<MyChecklist />} />
        <Route path="/joiner/:id/profile"      element={<MyProfile />} />
        <Route path="/joiner/:id/notifications" element={<MyNotifications />} />

        {/* IT Admin */}
        <Route path="/it/tasks"                element={<MyTasks />} />
        <Route path="/it/provisioning"         element={<ProvisioningDashboard />} />
        <Route path="/it/notifications"        element={<ITNotifications />} />
        <Route path="/it/circuit-breaker"      element={<CircuitBreakerStatus />} />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
