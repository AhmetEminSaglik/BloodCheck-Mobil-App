import React from 'react';
import { BrowserRouter as Router, Route, Routes, Navigate, useLocation } from 'react-router-dom';
import Layout from './components/Layout/Layout';
import Landing from './components/Landing/Landing';
import Login from './components/Login/Login';
import DeleteAccount from './components/DeleteAccount/DeleteAccount';
import AddBloodResult from './components/BloodResult/AddBloodResult';
import Home from './components/Home/Home';
import AdminPanel from './components/Admin/AdminPanel';
import PatientDetail from './components/PatientDetail/PatientDetail';
import DoctorDetail from './components/DoctorDetail/DoctorDetail';
import { getUser, isAuthenticated, ROLE_ADMIN } from './auth/auth';
import { LanguageProvider } from './i18n/LanguageContext';

// Token yoksa login'e yonlendirir; giristen sonra kullanici geldigi sayfaya geri doner.
function RequireAuth({ children }) {
  const location = useLocation();
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  return children;
}

// Sadece admin; diger kullanicilar paneline doner (asil kontrol backend'de).
function RequireAdmin({ children }) {
  const user = getUser();
  if (!user || user.roleId !== ROLE_ADMIN) {
    return <Navigate to="/home" replace />;
  }
  return children;
}

function App() {
  return (
    <LanguageProvider>
    <Router>
      <Routes>
        <Route element={<Layout />}>
          <Route path="/" element={<Landing />} />
          <Route path="/login" element={<Login />} />
          {/* Herkese acik: Google Play'deki hesap silme linki; giris yapmis kullanici da buradan siler */}
          <Route path="/delete-account" element={<DeleteAccount />} />
          <Route path="/home" element={<RequireAuth><Home /></RequireAuth>} />
          <Route path="/doctors/:id" element={<RequireAuth><RequireAdmin><DoctorDetail /></RequireAdmin></RequireAuth>} />
          <Route path="/patients/:id" element={<RequireAuth><PatientDetail /></RequireAuth>} />
          <Route path="/blood-results/add" element={<RequireAuth><AddBloodResult /></RequireAuth>} />
          <Route path="/admin" element={<RequireAuth><RequireAdmin><AdminPanel /></RequireAdmin></RequireAuth>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Routes>
    </Router>
    </LanguageProvider>
  );
}

export default App;
