import React, { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import apiClient from '../../api/apiClient';
import PatientTable from '../PatientTable/PatientTable';
import { useLanguage } from '../../i18n/LanguageContext';

// Sadece admin: demo istatistikleri ve veritabanini ilk demo verisine sifirlama.
const AdminPanel = () => {
  const [summary, setSummary] = useState(null);
  const [resetting, setResetting] = useState(false);
  const [message, setMessage] = useState(null);
  const { t } = useLanguage();

  const loadSummary = () => {
    apiClient.get('public/summary')
      .then((response) => setSummary(response.data.data))
      .catch(() => setSummary(null));
  };

  useEffect(loadSummary, []);

  const pollTimer = useRef(null);
  useEffect(() => () => clearTimeout(pollTimer.current), []);

  // Sifirlama arka planda surer; bitene kadar buton kapali kalir ve durum 2 sn'de bir sorulur.
  const waitUntilResetFinishes = () => {
    pollTimer.current = setTimeout(async () => {
      try {
        const response = await apiClient.get('public/db-reset-status');
        if (response.data.data.inProgress) {
          waitUntilResetFinishes();
          return;
        }
        setMessage({ ok: true, text: t('admin.resetDone') });
        loadSummary();
      } catch (e) {
        setMessage({ ok: false, text: t('admin.resetFailed') });
      }
      setResetting(false);
    }, 2000);
  };

  const handleReset = async () => {
    if (!window.confirm(t('admin.resetConfirm'))) {
      return;
    }
    setResetting(true);
    setMessage(null);
    try {
      await apiClient.post('db');
      setMessage({ ok: true, text: t('admin.resetStarted') });
      waitUntilResetFinishes();
    } catch (e) {
      const status = e.response && e.response.status;
      let text = t('admin.resetFailed');
      if (status === 403) text = t('admin.resetForbidden');
      if (status === 409 || status === 503) text = t('admin.resetBusy');
      setMessage({ ok: false, text });
      setResetting(false);
    }
  };

  return (
    <div>
      <div className="card">
        <h2>{t('admin.title')}</h2>
        {summary && (
          <table className="data-table">
            <tbody>
              <tr><td>{t('admin.doctors')}</td><td>{summary.doctorCount}</td></tr>
              <tr><td>{t('admin.patients')}</td><td>{summary.patientCount}</td></tr>
              <tr><td>{t('admin.measurements')}</td><td>{summary.measurementCount}</td></tr>
              <tr><td>{t('admin.last24h')}</td><td>{summary.measurementsLast24h}</td></tr>
              <tr><td>{t('admin.simulator')}</td><td>{summary.sensorSimulatorEnabled ? t('admin.on') : t('admin.off')}</td></tr>
              <tr><td>{t('admin.retention')}</td><td>{t('admin.retentionValue', { months: summary.retentionMonths })}</td></tr>
            </tbody>
          </table>
        )}
      </div>
      <DoctorList />
      <PatientList />
      <div className="card">
        <h3>{t('admin.resetTitle')}</h3>
        <p>{t('admin.resetText')}</p>
        <button type="button" className="btn" onClick={handleReset} disabled={resetting}>
          {resetting ? t('admin.resetting') : t('admin.resetButton')}
        </button>
        {message && <p className={`message ${message.ok ? 'success' : 'error'}`}>{message.text}</p>}
      </div>
    </div>
  );
};

// Mobildeki admin ekrani gibi: doktorlar listelenir, doktora tiklayinca hastalari acilir.
const DoctorList = () => {
  const { t } = useLanguage();
  const [doctors, setDoctors] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    apiClient.get('doctors')
      .then((response) => setDoctors(response.data.data || []))
      .catch(() => setError(true));
  }, []);

  return (
    <div className="card">
      <h3>{t('admin.doctorsTitle')}</h3>
      {error && <p className="message error">{t('admin.doctorsError')}</p>}
      {!doctors && !error && <p>{t('common.loading')}</p>}
      {doctors && doctors.length === 0 && <p>{t('admin.noDoctors')}</p>}
      {doctors && doctors.length > 0 && (
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr><th>{t('home.name')}</th><th>{t('home.username')}</th></tr>
            </thead>
            <tbody>
              {doctors.map((d) => (
                <tr key={d.id}>
                  <td><Link to={`/doctors/${d.id}`}>{d.name} {d.lastname}</Link></td>
                  <td>{d.username}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

// Tum hastalar; hastaya tiklayinca grafigi ve olcumleri acilir.
const PatientList = () => {
  const { t } = useLanguage();
  const [patients, setPatients] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    apiClient.get('patients')
      .then((response) => setPatients(response.data.data || []))
      .catch(() => setError(true));
  }, []);

  return (
    <div className="card">
      <h3>{t('admin.patientsTitle')}</h3>
      {error && <p className="message error">{t('home.patientsError')}</p>}
      {!patients && !error && <p>{t('common.loading')}</p>}
      {patients && patients.length === 0 && <p>{t('admin.noPatientsAll')}</p>}
      {patients && patients.length > 0 && <PatientTable patients={patients} />}
    </div>
  );
};

export default AdminPanel;
