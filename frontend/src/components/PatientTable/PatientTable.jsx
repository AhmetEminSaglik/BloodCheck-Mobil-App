import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import apiClient from '../../api/apiClient';
import { useLanguage } from '../../i18n/LanguageContext';

// Hasta tablosu: ad (hasta sayfasina link), kullanici adi, sensor zamanlayicisi, siradaki olcum, toplam olcum sayisi.
// Sensor/olcum bilgisi tek istekle (/patients/stats) gelir; backend rolune gore filtreler.
const PatientTable = ({ patients }) => {
  const { t, lang } = useLanguage();
  const [stats, setStats] = useState({});

  useEffect(() => {
    apiClient.get('patients/stats')
      .then((response) => {
        const byId = {};
        (response.data.data || []).forEach((s) => { byId[s.patientId] = s; });
        setStats(byId);
      })
      .catch(() => setStats({}));
  }, []);

  const timerText = (s) => {
    if (!s) return '-';
    const hours = s.timerHours > 0 ? `${s.timerHours} ${t('time.hour')} ` : '';
    return `${hours}${s.timerMinutes} ${t('time.minute')}`;
  };

  // Sunucu UTC dondurur; bugunse sadece saat, degilse gun/ay + saat
  const nextText = (s) => {
    if (!s || !s.nextMeasurementAt) return '-';
    const date = new Date(`${s.nextMeasurementAt}Z`);
    const locale = lang === 'tr' ? 'tr-TR' : 'en-US';
    const time = date.toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit' });
    if (date.toDateString() === new Date().toDateString()) return time;
    return `${date.toLocaleDateString(locale, { day: '2-digit', month: '2-digit' })} ${time}`;
  };

  return (
    <div className="table-scroll">
      <table className="data-table">
        <thead>
          <tr>
            <th>{t('home.name')}</th>
            <th>{t('home.username')}</th>
            <th>{t('table.sensorTimer')}</th>
            <th>{t('table.nextMeasurement')}</th>
            <th>{t('table.totalMeasurements')}</th>
          </tr>
        </thead>
        <tbody>
          {patients.map((p) => (
            <tr key={p.id}>
              <td><Link to={`/patients/${p.id}`}>{p.name} {p.lastname}</Link></td>
              <td>{p.username}</td>
              <td>{timerText(stats[p.id])}</td>
              <td>{nextText(stats[p.id])}</td>
              <td>{stats[p.id] ? stats[p.id].measurementCount : '-'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default PatientTable;
