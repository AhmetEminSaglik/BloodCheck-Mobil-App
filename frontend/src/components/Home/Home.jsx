import React, { lazy, Suspense, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import './Home.css';
import apiClient from '../../api/apiClient';
import PatientTable from '../PatientTable/PatientTable';
import { getUser, ROLE_ADMIN, ROLE_DOCTOR, ROLE_PATIENT } from '../../auth/auth';
import { useLanguage } from '../../i18n/LanguageContext';

// Grafik kutuphanesi buyuk; sadece grafik gosterilen sayfada yuklenir
const BloodChart = lazy(() => import('../BloodChart/BloodChart'));

// Giris sonrasi panel: rolune gore yapilabilecek islemler ve ilgili veriler.
const Home = () => {
  const user = getUser();
  const roleId = user ? user.roleId : undefined;
  const canAddBloodResult = roleId === ROLE_ADMIN || roleId === ROLE_PATIENT;
  const { t } = useLanguage();
  const roleName = [ROLE_ADMIN, ROLE_DOCTOR, ROLE_PATIENT].includes(roleId) ? t(`home.role.${roleId}`) : t('home.role.other');

  return (
    <div>
      <div className="card">
        <h2 className="home-title">{t('home.welcome')}{user ? `, ${user.name} ${user.lastname}` : ''}</h2>
        {user && <p className="home-subtitle">{roleName} · {user.username}</p>}
        <div className="home-actions">
          {canAddBloodResult && <Link className="btn" to="/blood-results/add">{t('home.addBloodResult')}</Link>}
          {roleId === ROLE_ADMIN && <Link className="btn" to="/admin">{t('home.adminPanel')}</Link>}
          <Link className="btn secondary" to="/delete-account">{t('home.deleteMyAccount')}</Link>
        </div>
      </div>
      {roleId === ROLE_PATIENT && (
        <Suspense fallback={<div className="card">{t('common.loading')}</div>}>
          <BloodChart patientId={user.id} />
        </Suspense>
      )}
      {roleId === ROLE_PATIENT && <PatientMeasurements patientId={user.id} />}
      {roleId === ROLE_DOCTOR && <DoctorPatients doctorId={user.id} />}
    </div>
  );
};

// Sunucu UTC kaydediyor; yerel saate ve secili dile gore kisa tarih-saat
const formatTime = (createdAt, lang) => {
  if (!createdAt) return '';
  return new Date(`${createdAt}Z`).toLocaleString(lang === 'tr' ? 'tr-TR' : 'en-US', {
    day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit',
  });
};

export const PatientMeasurements = ({ patientId }) => {
  const [results, setResults] = useState(null);
  const [timer, setTimer] = useState(null);
  const [error, setError] = useState('');
  const { t, lang } = useLanguage();

  useEffect(() => {
    apiClient.get(`bloodresults/patient/${patientId}/minutes/1440`)
      .then((response) => setResults(response.data.data || []))
      .catch(() => setError(t('home.measurementsError')));
    apiClient.get(`timers/patients/${patientId}`)
      .then((response) => setTimer(response.data.data))
      .catch(() => {});
  }, [patientId]);

  return (
    <div className="card">
      <h3>{t('home.myMeasurements')}</h3>
      {timer && (
        <p className="home-subtitle">
          {t('home.sensorEvery', { time: `${timer.hours > 0 ? `${timer.hours} ${t('time.hour')} ` : ''}${timer.minutes} ${t('time.minute')}` })}
        </p>
      )}
      {error && <p className="message error">{error}</p>}
      {!results && !error && <p>{t('common.loading')}</p>}
      {results && results.length === 0 && <p>{t('home.noMeasurement')}</p>}
      {results && results.length > 0 && (
        <div className="table-scroll">
        <table className="data-table">
          <thead>
            <tr>
              <th>{t('home.time')}</th><th>{t('home.sugar')}</th><th>{t('home.pressure')}</th>
              <th>{t('home.calcium')}</th><th>{t('home.magnesium')}</th>
            </tr>
          </thead>
          <tbody>
            {results.slice(0, 50).map((r) => (
              <tr key={r.id}>
                <td>{formatTime(r.createdAt, lang)}</td>
                <td>{r.bloodSugar}</td>
                <td>{r.bloodPressure}</td>
                <td>{r.calcium}</td>
                <td>{r.magnesium}</td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      )}
    </div>
  );
};

export const DoctorPatients = ({ doctorId, title }) => {
  const [patients, setPatients] = useState(null);
  const [error, setError] = useState('');
  const { t } = useLanguage();

  useEffect(() => {
    apiClient.get(`doctors/${doctorId}/patients`)
      .then((response) => setPatients(response.data.data || []))
      .catch(() => setError(t('home.patientsError')));
  }, [doctorId]);

  return (
    <div className="card">
      <h3>{title || t('home.myPatients')}</h3>
      {error && <p className="message error">{error}</p>}
      {!patients && !error && <p>{t('common.loading')}</p>}
      {patients && patients.length === 0 && <p>{title ? t('admin.noPatients') : t('home.noPatients')}</p>}
      {patients && patients.length > 0 && <PatientTable patients={patients} />}
    </div>
  );
};

export default Home;
