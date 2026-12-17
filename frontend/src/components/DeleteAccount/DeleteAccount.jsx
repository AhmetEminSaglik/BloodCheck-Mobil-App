import React, { useState } from 'react';
import apiClient from '../../api/apiClient';
import './DeleteAccount.css';
import { clearSession, getUser } from '../../auth/auth';

const DeleteAccount = () => {
  const user = getUser();
  const username = user ? user.username : undefined;
  const [message, setMessage] = useState('');
  const [messageClass, setMessageClass] = useState('');

  const handleDelete = async () => {
    try {
      const response = await apiClient.delete('users', { data: { username } });
      if (response.status === 200) {
        clearSession();
        setMessageClass('success');
        setMessage('Account deleted');
      }
    } catch (e) {
      setMessageClass('error');
      setMessage('Account could not be deleted. Please log in again and retry.');
    }
  };

  return (
    <div className="delete-container">
      <div className="delete-card">
        <h2 className="delete-title">Delete Account</h2>
        <p>Are you sure you want to delete your account?</p>
        <p>(This process can not be undone.)</p>
        <button className="delete-button" onClick={handleDelete}>Delete My Account</button>
        {message && <p className={`delete-message ${messageClass}`}>{message}</p>}
      </div>
    </div>
  );
};

export default DeleteAccount;
