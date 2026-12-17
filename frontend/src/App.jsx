import React from 'react';
import { BrowserRouter as Router, Route, Routes, Navigate, useLocation } from 'react-router-dom';
import Login from './components/Login/Login';
import DeleteAccount from './components/DeleteAccount/DeleteAccount';
import AddBloodResult from './components/BloodResult/AddBloodResult';
import { isAuthenticated } from './auth/auth';

// Token yoksa login'e yonlendirir; giristen sonra kullanici geldigi sayfaya geri doner.
function RequireAuth({ children }) {
  const location = useLocation();
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  return children;
}

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/blood-results/add" element={<RequireAuth><AddBloodResult /></RequireAuth>} />
        <Route path="/delete-account" element={<RequireAuth><DeleteAccount /></RequireAuth>} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Router>
  );
}

export default App;
