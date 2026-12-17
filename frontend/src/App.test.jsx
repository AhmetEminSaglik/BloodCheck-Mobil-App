import { render, screen } from '@testing-library/react';
import App from './App';
import { clearSession, saveSession } from './auth/auth';

describe('App routing', () => {
  afterEach(() => {
    clearSession();
    window.history.pushState({}, '', '/');
  });

  test('shows login page by default', () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: /login/i })).toBeInTheDocument();
  });

  test('redirects add blood result page to login when there is no token', () => {
    window.history.pushState({}, '', '/blood-results/add');
    render(<App />);
    expect(screen.getByRole('heading', { name: /login/i })).toBeInTheDocument();
  });

  test('opens add blood result page when a token exists', () => {
    saveSession('test-token', { id: 7, username: 'patient1', name: 'Test', lastname: 'User', roleId: 3 });
    window.history.pushState({}, '', '/blood-results/add');
    render(<App />);
    expect(screen.getByRole('heading', { name: /add blood result/i })).toBeInTheDocument();
  });
});
