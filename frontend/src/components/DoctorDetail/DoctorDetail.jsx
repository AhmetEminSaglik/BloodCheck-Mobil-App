import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import apiClient from '../../api/apiClient';
import { DoctorPatients } from '../Home/Home';
import { useLanguage } from '../../i18n/LanguageContext';

// Admin: bir doktorun bilgisi ve hastalari; hastaya tiklayinca grafigi acilir.
const DoctorDetail = () => {
  const { id } = useParams();
  const { t } = useLanguage();
  const [doctor, setDoctor] = useState(null);

  useEffect(() => {
    apiClient.get(`doctors/${id}`)
      .then((response) => setDoctor(response.data.data))
      .catch(() => setDoctor(null));
  }, [id]);

  return (
    <div>
      <div className="card">
        <h2>{doctor ? `${doctor.name} ${doctor.lastname}` : t('doctor.title')}</h2>
        {doctor && <p className="home-subtitle">{doctor.username}</p>}
        <Link to="/admin">{t('doctor.back')}</Link>
      </div>
      <DoctorPatients doctorId={id} title={t('doctor.patients')} />
    </div>
  );
};

export default DoctorDetail;
