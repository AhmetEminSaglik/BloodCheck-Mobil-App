import React, { lazy, Suspense, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import apiClient from '../../api/apiClient';
import { PatientMeasurements } from '../Home/Home';
import { useLanguage } from '../../i18n/LanguageContext';

// Grafik kutuphanesi buyuk; sadece grafik gosterilen sayfada yuklenir
const BloodChart = lazy(() => import('../BloodChart/BloodChart'));

// Doktorun (veya admin'in) bir hastasinin grafigi ve son olcumleri. Yetki kontrolu backend'de.
const PatientDetail = () => {
  const { id } = useParams();
  const { t } = useLanguage();
  const navigate = useNavigate();
  const [patient, setPatient] = useState(null);

  useEffect(() => {
    apiClient.get(`patients/${id}`)
      .then((response) => setPatient(response.data.data))
      .catch(() => setPatient(null));
  }, [id]);

  return (
    <div>
      <div className="card">
        <h2>{patient ? `${patient.name} ${patient.lastname}` : t('patient.title')}</h2>
        {patient && <p className="home-subtitle">{patient.username}</p>}
        <button type="button" className="btn secondary" onClick={() => navigate(-1)}>{t('patient.back')}</button>
      </div>
      <Suspense fallback={<div className="card">{t('common.loading')}</div>}>
        <BloodChart patientId={id} />
      </Suspense>
      <PatientMeasurements patientId={id} />
    </div>
  );
};

export default PatientDetail;
