import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './AddBloodResult.css';
import apiClient from '../../api/apiClient';
import { getUser, ROLE_ADMIN, ROLE_PATIENT } from '../../auth/auth';
import { useLanguage } from '../../i18n/LanguageContext';

const AddBloodResult = () => {
    const [patients, setPatients] = useState([]); // Hasta listesini tutacak
    const [selectedPatientId, setSelectedPatientId] = useState(null); // Seçilen hasta ID'si
    const [bloodSugar, setBloodSugar] = useState(0);
    const [bloodPressure, setBloodPressure] = useState(0);
    const [calcium, setCalcium] = useState(0);
    const [magnesium, setMagnesium] = useState(0);
    const [errors, setErrors] = useState({});
    const [responseData, setResponseData] = useState('');
    const navigate = useNavigate();
    const { t } = useLanguage();

    // Token gecersizse (401) login sayfasina geri don
    const handleRequestError = (error) => {
        if (error.response && error.response.status === 401) {
            navigate('/login', { replace: true, state: { from: '/blood-results/add' } });
            return;
        }
        const message = error.response && error.response.data && error.response.data.message;
        setResponseData({ success: false, message: message || t('add.requestFailed') });
    };

    // Admin tum hastalari gorur; hasta sadece kendisi icin sonuc ekleyebilir.
    useEffect(() => {
        const user = getUser();
        if (user && user.roleId === ROLE_PATIENT) {
            setPatients([user]);
            setSelectedPatientId(user.id);
            return;
        }
        if (!user || user.roleId !== ROLE_ADMIN) {
            setResponseData({ success: false, message: t('add.onlyPatientAdmin') });
            return;
        }
        const fetchPatients = async () => {
            try {
                const response = await apiClient.get('patients');
                if (response.data.success) {
                    setPatients(response.data.data);
                }
            } catch (error) {
                handleRequestError(error);
            }
        };

        fetchPatients();
    }, []);

    const handleSave = async () => {
        const newErrors = {};

        if (!selectedPatientId) {
            newErrors.patient = t('add.selectPatientError');
        }

        if (bloodSugar < 0 || bloodSugar > 200) {
            newErrors.bloodSugar = t('add.rangeError', { field: t('add.bloodSugar') });
        }

        if (bloodPressure < 0 || bloodPressure > 200) {
            newErrors.bloodPressure = t('add.rangeError', { field: t('add.bloodPressure') });
        }

        if (calcium < 0 || calcium > 200) {
            newErrors.calcium = t('add.rangeError', { field: t('add.calcium') });
        }

        if (magnesium < 0 || magnesium > 200) {
            newErrors.magnesium = t('add.rangeError', { field: t('add.magnesium') });
        }

        setErrors(newErrors);

        if (Object.keys(newErrors).length === 0) {
            try {
                const response = await apiClient.post('bloodresults', {
                    patientId: Number(selectedPatientId),
                    bloodSugar: Number(bloodSugar),
                    bloodPressure: Number(bloodPressure),
                    calcium: Number(calcium),
                    magnesium: Number(magnesium),
                });
                setResponseData({ success: response.data.success, message: response.data.success ? t('add.saved') : response.data.message });
            } catch (error) {
                handleRequestError(error);
            }
        }
      
    };

    return (
        <div className="add-blood-result">
            <h2>{t('add.title')}</h2>
            <div className="input-group">
                <div className="input-label">
                    <label>{t('add.patient')}</label>
                </div>
                <select
                    className="input-group-listview"
                    value={selectedPatientId || ''}
                    onChange={(e) => setSelectedPatientId(e.target.value)}
                >
                    <option value="">{t('add.selectPatient')}</option>
                    {patients.map(patient => (
                        <option key={patient.id} value={patient.id}>
                            {patient.name} {patient.lastname}
                        </option>
                    ))}
                </select>
                {errors.patient && <span className="error">{errors.patient}</span>}
            </div>
            <div className="input-group">
                <div className="input-label">
                    <label>{t('add.bloodSugar')} (0-200)</label>
                </div>
                <input
                    type="number"
                    value={bloodSugar}
                    onChange={(e) => setBloodSugar(e.target.value)}
                    min="0"
                    max="200"
                />
                {errors.bloodSugar && <span className="error">{errors.bloodSugar}</span>}
            </div>
            <div className="input-group">
                <div className="input-label">
                    <label>{t('add.bloodPressure')} (0-200)</label>
                </div>
                <input
                    type="number"
                    value={bloodPressure}
                    onChange={(e) => setBloodPressure(e.target.value)}
                    min="0"
                    max="200"
                />
                {errors.bloodPressure && <span className="error">{errors.bloodPressure}</span>}
            </div>
            <div className="input-group">
                <div className="input-label">
                    <label>{t('add.calcium')} (0-200)</label>
                </div>
                <input
                    type="number"
                    value={calcium}
                    onChange={(e) => setCalcium(e.target.value)}
                    min="0"
                    max="200"
                />
                {errors.calcium && <span className="error">{errors.calcium}</span>}
            </div>
            <div className="input-group">
                <div className="input-label">
                    <label>{t('add.magnesium')} (0-200)</label>
                </div>
                <input
                    type="number"
                    value={magnesium}
                    onChange={(e) => setMagnesium(e.target.value)}
                    min="0"
                    max="200"
                />
                {errors.magnesium && <span className="error">{errors.magnesium}</span>}
            </div>
            <button onClick={handleSave}>{t('add.save')}</button>
            <label style={{ color: responseData && responseData.success === true ? 'green' : 'red' }}>
                {responseData && <p>{responseData.message}</p>}
            </label>
        </div>
    );
};

export default AddBloodResult;