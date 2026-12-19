import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import './Landing.css';
import apiClient from '../../api/apiClient';
import { isAuthenticated } from '../../auth/auth';
import { PLAY_STORE_URL } from '../Layout/Layout';
import { useLanguage } from '../../i18n/LanguageContext';

// Herkese acik ana sayfa: uygulamanin tanitimi, canli demo istatistikleri ve demo hesaplar.
const Landing = () => {
  const [summary, setSummary] = useState(null);
  const [summaryError, setSummaryError] = useState(false);
  const { t } = useLanguage();

  useEffect(() => {
    apiClient.get('public/summary')
      .then((response) => setSummary(response.data.data))
      .catch(() => setSummaryError(true));
  }, []);

  return (
    <div className="landing">
      <section className="landing-hero">
        <h1>BloodCheck</h1>
        <p>{t('landing.intro')}</p>
        <div className="landing-actions">
          <Link className="btn" to={isAuthenticated() ? '/home' : '/login'}>
            {isAuthenticated() ? t('landing.goToPanel') : t('nav.login')}
          </Link>
          <a className="btn secondary" href={PLAY_STORE_URL} target="_blank" rel="noreferrer">{t('landing.getApp')}</a>
        </div>
      </section>

      <section className="card">
        <h3>{t('landing.liveData')}</h3>
        {summaryError && <p className="message error">{t('landing.statsError')}</p>}
        {!summary && !summaryError && <p>{t('common.loading')}</p>}
        {summary && (
          <div className="landing-stats">
            <Stat label={t('landing.doctors')} value={summary.doctorCount} />
            <Stat label={t('landing.patients')} value={summary.patientCount} />
            <Stat label={t('landing.measurements')} value={summary.measurementCount} />
            <Stat label={t('landing.last24h')} value={summary.measurementsLast24h} />
          </div>
        )}
        {summary && (
          <p className="landing-note">
            {summary.sensorSimulatorEnabled
              ? t('landing.simulatorOn')
              : t('landing.simulatorOff')}
            {' '}{t('landing.retention', { months: summary.retentionMonths })}
          </p>
        )}
      </section>

      <section className="landing-grid">
        <div className="card">
          <h3>{t('landing.patients')}</h3>
          <p>{t('landing.patientsText')}</p>
        </div>
        <div className="card">
          <h3>{t('landing.doctors')}</h3>
          <p>{t('landing.doctorsText')}</p>
        </div>
        <div className="card">
          <h3>{t('landing.adminTitle')}</h3>
          <p>{t('landing.adminText')}</p>
        </div>
      </section>

      <section className="card">
        <h3>{t('landing.tryIt')}</h3>
        <p>{t('landing.demoAccounts')} <code>doctor1</code> ... <code>doctor5</code>, <code>patient1</code> ... <code>patient20</code>. {t('landing.password')} <code>pass</code></p>
        <p>
          {t('landing.deleteQuestion')} <Link to="/delete-account">{t('landing.deletePage')}</Link>
        </p>
      </section>
    </div>
  );
};

const Stat = ({ label, value }) => (
  <div className="landing-stat">
    <span className="landing-stat-value">{value}</span>
    <span className="landing-stat-label">{label}</span>
  </div>
);

export default Landing;
