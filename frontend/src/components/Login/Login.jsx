import React, { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './Login.css';
import ApiUrl from '../ApiURL/ApiURL';
import { saveSession } from '../../auth/auth';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const navigate = useNavigate();
  const location = useLocation();
  // RequireAuth'un yonlendirdigi sayfa (orn. Play Store'daki /delete-account linki); yoksa menu
  const redirectTo = (location.state && location.state.from) || '/home';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');
    try {
      var url = `${ApiUrl.getLoginUrl()}`;
      const response = await axios.post(url, {
        username,
        password,
      });

      if (response.status === 200) {
        const data = response.data.data;

        saveSession(data.accessToken, data.userDto);
        navigate(redirectTo, { replace: true });
      }
    } catch (error) {
      if (error.response && error.response.status === 429) {
        setErrorMessage('Too many failed login attempts. Please try again later.');
      } else {
        setErrorMessage('Invalid username or password.');
      }
    }
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h2 className="login-title">Login</h2>
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            className="login-input"
          />
          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="login-input"
          />
          <button type="submit" className="login-button">Login</button>
        </form>
        {errorMessage && <p className="login-error-message">{errorMessage}</p>}
      </div>
    </div>
  );
};

export default Login;