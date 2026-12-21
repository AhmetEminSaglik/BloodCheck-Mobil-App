import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import apiClient from '../../api/apiClient';
import './DeleteAccount.css';
import { clearSession, getUser, isAuthenticated, ROLE_ADMIN } from '../../auth/auth';
import { useLanguage } from '../../i18n/LanguageContext';

// Herkese acik hesap silme sayfasi (Google Play'deki link buraya gelir).
// Giris yapmis kullanici tek tikla, digerleri kullanici adi + sifre ile hesabini siler.
const DeleteAccount = () => {
  const [loggedIn, setLoggedIn] = useState(isAuthenticated());
  const user = getUser();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState(null);
  const [deleted, setDeleted] = useState(false);
  const { t } = useLanguage();

  const onDeleted = () => {
    clearSession();
    setLoggedIn(false);
    setDeleted(true);
    setMessage({ ok: true, text: t('delete.done') });
  };

  const errorText = (e) => {
    const status = e.response && e.response.status;
    if (status === 429) return t('delete.tooMany');
    if (status === 403) return t('delete.adminNotAllowed');
    if (status === 409) return t('delete.doctorHasPatients');
    if (status === 400) return t('delete.invalid');
    return t('delete.failed');
  };

  const handleDeleteLoggedIn = async () => {
    if (!window.confirm(t('delete.confirm'))) return;
    try {
      await apiClient.delete('users', { data: { username: user.username } });
      onDeleted();
    } catch (e) {
      setMessage({ ok: false, text: errorText(e) });
    }
  };

  const handleDeleteWithCredentials = async (e) => {
    e.preventDefault();
    setMessage(null);
    try {
      await apiClient.post('public/account/delete', { username, password });
      onDeleted();
    } catch (err) {
      setMessage({ ok: false, text: errorText(err) });
    }
  };

  return (
    <div className="delete-container">
      <div className="card delete-card">
        <h2 className="delete-title">{t('delete.title')}</h2>
        <p>{t('delete.info')}</p>
        <p><strong>{t('delete.warning')}</strong></p>

        {!deleted && loggedIn && user && (
          user.roleId === ROLE_ADMIN
            ? <p className="message error">{t('delete.adminNotAllowed')}</p>
            : (
              <>
                <p>{t('delete.loggedInAs')} <strong>{user.username}</strong></p>
                <button type="button" className="btn delete-button" onClick={handleDeleteLoggedIn}>{t('delete.button')}</button>
              </>
            )
        )}

        {!deleted && !loggedIn && (
          <form onSubmit={handleDeleteWithCredentials}>
            <p>{t('delete.enterCredentials')}</p>
            <input
              type="text"
              placeholder={t('login.username')}
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              className="delete-input"
              required
            />
            <input
              type="password"
              placeholder={t('login.password')}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="delete-input"
              required
            />
            <button type="submit" className="btn delete-button">{t('delete.button')}</button>
          </form>
        )}

        {message && <p className={`message ${message.ok ? 'success' : 'error'}`}>{message.text}</p>}
        {deleted && <Link to="/">{t('delete.backHome')}</Link>}
      </div>
    </div>
  );
};

export default DeleteAccount;
