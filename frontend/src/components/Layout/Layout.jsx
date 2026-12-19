import React, { useEffect, useState } from 'react';
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import './Layout.css';
import { clearSession, getUser, isAuthenticated, ROLE_ADMIN } from '../../auth/auth';
import { LANGUAGES, useLanguage } from '../../i18n/LanguageContext';

export const PLAY_STORE_URL = 'https://play.google.com/store/apps/details?id=com.ahmeteminsaglik.bloodcheck';

// Tum sayfalarda ortak ust menu ve alt bilgi.
const Layout = () => {
  const navigate = useNavigate();
  const loggedIn = isAuthenticated();
  const user = getUser();
  const { lang, setLang, t } = useLanguage();
  const location = useLocation();
  // Mobilde menu hamburger butonuyla acilir; sayfa degisince kapanir
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname]);

  const handleLogout = () => {
    clearSession();
    navigate('/', { replace: true });
  };

  return (
    <div className="layout">
      <header className="layout-header">
        <Link to="/" className="layout-brand">
          <span className="layout-logo" aria-hidden="true">●</span> BloodCheck
        </Link>
        <button
          type="button"
          className="layout-menu-toggle"
          aria-label="Menu"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen(!menuOpen)}
        >
          {menuOpen ? '✕' : '☰'}
        </button>
        <nav className={`layout-nav${menuOpen ? ' open' : ''}`}>
          <NavLink to="/" end>{t('nav.home')}</NavLink>
          {loggedIn && <NavLink to="/home">{t('nav.panel')}</NavLink>}
          {loggedIn && user && user.roleId === ROLE_ADMIN && <NavLink to="/admin">{t('nav.admin')}</NavLink>}
          <NavLink to="/delete-account">{t('nav.deleteAccount')}</NavLink>
          {loggedIn
            ? <button type="button" className="layout-logout" onClick={handleLogout}>{t('nav.logout')}</button>
            : <NavLink to="/login" className="layout-login">{t('nav.login')}</NavLink>}
          <div className="layout-lang" role="group" aria-label="Language">
            {LANGUAGES.map((code) => (
              <button
                key={code}
                type="button"
                className={code === lang ? 'active' : ''}
                aria-pressed={code === lang}
                onClick={() => setLang(code)}
              >
                {code.toUpperCase()}
              </button>
            ))}
          </div>
        </nav>
      </header>
      <main className="layout-main">
        <Outlet />
      </main>
      <footer className="layout-footer">
        <span>{t('footer.demo')}</span>
        <a href={PLAY_STORE_URL} target="_blank" rel="noreferrer">Google Play</a>
        <Link to="/delete-account">{t('footer.accountDeletion')}</Link>
      </footer>
    </div>
  );
};

export default Layout;
