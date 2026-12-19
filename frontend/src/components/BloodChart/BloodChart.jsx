import React, { useEffect, useState } from 'react';
import { CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import './BloodChart.css';
import apiClient from '../../api/apiClient';
import { useLanguage } from '../../i18n/LanguageContext';

// Mobil uygulamadaki grafigin web karsiligi: zaman araligi secimi + gosterilecek degerler.
// Renkler mobildeki ProductColor.fLSpotColor... degerleriyle ayni.
export const SERIES = [
  { key: 'bloodSugar', labelKey: 'home.sugar', color: '#F3003B' },
  { key: 'bloodPressure', labelKey: 'home.pressure', color: '#BA13E8' },
  { key: 'calcium', labelKey: 'home.calcium', color: '#0C806E' },
  { key: 'magnesium', labelKey: 'home.magnesium', color: '#2630DE' },
];

// Backend bu uclarda veriyi araliga gore seyreltilmis dondurur
const RANGES = [
  { key: 'daily', labelKey: 'chart.daily' },
  { key: 'weekly', labelKey: 'chart.weekly' },
  { key: 'monthly', labelKey: 'chart.monthly' },
];

// Normal aralik (BloodResultBound): 20-100
const NORMAL_LOW = 20;
const NORMAL_HIGH = 100;

const toLocalDate = (createdAt) => new Date(`${createdAt}Z`);

const BloodChart = ({ patientId }) => {
  const { t, lang } = useLanguage();
  const [range, setRange] = useState('daily');
  const [visible, setVisible] = useState({ bloodSugar: true, bloodPressure: false, calcium: false, magnesium: false });
  const [data, setData] = useState(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    let cancelled = false;
    setData(null);
    setError(false);
    apiClient.get(`bloodresults/patient/${patientId}/${range}`)
      .then((response) => {
        if (cancelled) return;
        const list = (response.data.data || [])
          .map((r) => ({ ...r, time: toLocalDate(r.createdAt).getTime() }))
          .sort((a, b) => a.time - b.time);
        setData(list);
      })
      .catch(() => { if (!cancelled) setError(true); });
    return () => { cancelled = true; };
  }, [patientId, range]);

  const locale = lang === 'tr' ? 'tr-TR' : 'en-US';
  const formatTick = (time) => {
    const date = new Date(time);
    return range === 'daily'
      ? date.toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit' })
      : date.toLocaleDateString(locale, { day: '2-digit', month: '2-digit' });
  };
  const formatTooltipLabel = (time) => new Date(time).toLocaleString(locale);

  const toggle = (key) => setVisible({ ...visible, [key]: !visible[key] });

  return (
    <div className="card">
      <h3>{t('chart.title')}</h3>
      <div className="chart-ranges" role="group" aria-label={t('chart.title')}>
        {RANGES.map((r) => (
          <button
            key={r.key}
            type="button"
            className={r.key === range ? 'active' : ''}
            aria-pressed={r.key === range}
            onClick={() => setRange(r.key)}
          >
            {t(r.labelKey)}
          </button>
        ))}
      </div>
      <div className="chart-series">
        {SERIES.map((s) => (
          <label key={s.key} style={{ color: s.color }}>
            <input type="checkbox" checked={visible[s.key]} onChange={() => toggle(s.key)} />
            {t(s.labelKey)}
          </label>
        ))}
      </div>

      {error && <p className="message error">{t('home.measurementsError')}</p>}
      {!data && !error && <p>{t('common.loading')}</p>}
      {data && data.length === 0 && <p>{t('chart.noData')}</p>}
      {data && data.length > 0 && (
        <div className="chart-box">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={data} margin={{ top: 10, right: 16, left: -16, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#eee" />
              <XAxis
                dataKey="time"
                type="number"
                scale="time"
                domain={['dataMin', 'dataMax']}
                tickFormatter={formatTick}
                minTickGap={24}
                fontSize={12}
              />
              <YAxis domain={[0, 120]} fontSize={12} />
              <Tooltip labelFormatter={formatTooltipLabel} />
              <Legend />
              {SERIES.filter((s) => visible[s.key]).map((s) => (
                <Line
                  key={s.key}
                  type="monotone"
                  dataKey={s.key}
                  name={t(s.labelKey)}
                  stroke={s.color}
                  dot={false}
                  strokeWidth={2}
                  isAnimationActive={false}
                />
              ))}
            </LineChart>
          </ResponsiveContainer>
        </div>
      )}
      <p className="chart-note">{t('chart.normalRange', { low: NORMAL_LOW, high: NORMAL_HIGH })}</p>
    </div>
  );
};

export default BloodChart;
