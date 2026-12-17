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

describe('Home menu', () => {
  afterEach(() => {
    clearSession();
    window.history.pushState({}, '', '/');
  });

  test('admin sees add blood result and delete account', () => {
    saveSession('t', { id: 1, username: 'AES', name: 'Admin', lastname: 'User', roleId: 1 });
    window.history.pushState({}, '', '/home');
    render(<App />);
    expect(screen.getByRole('link', { name: /add blood result/i })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /delete my account/i })).toBeInTheDocument();
  });

  test('doctor does not see add blood result', () => {
    saveSession('t', { id: 2, username: 'doctor1', name: 'Doc', lastname: 'Tor', roleId: 2 });
    window.history.pushState({}, '', '/home');
    render(<App />);
    expect(screen.queryByRole('link', { name: /add blood result/i })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: /delete my account/i })).toBeInTheDocument();
  });
});
