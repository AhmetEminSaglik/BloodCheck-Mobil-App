import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Home.css';
import { clearSession, getUser, ROLE_ADMIN, ROLE_PATIENT } from '../../auth/auth';

// Login sonrasi menu: rolune gore yapilabilecek islemleri gosterir.
const Home = () => {
  const navigate = useNavigate();
  const user = getUser();
  const canAddBloodResult = user && (user.roleId === ROLE_ADMIN || user.roleId === ROLE_PATIENT);

  const handleLogout = () => {
    clearSession();
    navigate('/login', { replace: true });
  };

  return (
    <div className="home-container">
      <div className="home-card">
        <h2 className="home-title">BloodCheck</h2>
        {user && <p className="home-subtitle">{user.name} {user.lastname}</p>}
        {canAddBloodResult && (
          <Link className="home-link" to="/blood-results/add">Add Blood Result</Link>
        )}
        <Link className="home-link secondary" to="/delete-account">Delete My Account</Link>
        <button className="home-logout" onClick={handleLogout}>Logout</button>
      </div>
    </div>
  );
};

export default Home;
