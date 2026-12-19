import { fireEvent, render, screen } from '@testing-library/react';
import App from './App';
import { clearSession, saveSession } from './auth/auth';

// Testlerde gercek API'ye gidilmez
vi.mock('./api/apiClient', () => ({
  default: {
    get: vi.fn(() => Promise.resolve({ data: { data: [] } })),
    post: vi.fn(() => Promise.resolve({ data: {} })),
    delete: vi.fn(() => Promise.resolve({ data: {} })),
  },
}));

describe('App routing', () => {
  afterEach(() => {
    clearSession();
    localStorage.removeItem('lang');
    window.history.pushState({}, '', '/');
  });

  test('shows public landing page by default', () => {
    render(<App />);
    expect(screen.getByRole('heading', { level: 1, name: /bloodcheck/i })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /login/i }).length).toBeGreaterThan(0);
  });

  test('language switch shows Turkish texts', () => {
    render(<App />);
    fireEvent.click(screen.getByRole('button', { name: 'TR' }));
    expect(screen.getAllByRole('link', { name: /giriş/i }).length).toBeGreaterThan(0);
    expect(screen.getByRole('heading', { name: /deneyin/i })).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'EN' }));
  });

  test('delete account page is public and asks for credentials', () => {
    window.history.pushState({}, '', '/delete-account');
    render(<App />);
    expect(screen.getByRole('heading', { name: /delete account/i })).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/username/i)).toBeInTheDocument();
  });

  test('logged in user deletes account without typing credentials', () => {
    saveSession('t', { id: 7, username: 'patient1', name: 'Test', lastname: 'User', roleId: 3 });
    window.history.pushState({}, '', '/delete-account');
    render(<App />);
    expect(screen.queryByPlaceholderText(/username/i)).not.toBeInTheDocument();
    expect(screen.getByRole('button', { name: /delete my account/i })).toBeInTheDocument();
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
    localStorage.removeItem('lang');
    window.history.pushState({}, '', '/');
  });

  test('admin sees add blood result and delete account', () => {
    saveSession('t', { id: 1, username: 'AES', name: 'Admin', lastname: 'User', roleId: 1 });
    window.history.pushState({}, '', '/home');
    render(<App />);
    expect(screen.getByRole('link', { name: /add blood result/i })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /delete my account/i })).toBeInTheDocument();
  });

  test('admin opens admin panel with database reset', () => {
    saveSession('t', { id: 1, username: 'AES', name: 'Admin', lastname: 'User', roleId: 1 });
    window.history.pushState({}, '', '/admin');
    render(<App />);
    expect(screen.getByRole('button', { name: /reset database/i })).toBeInTheDocument();
  });

  test('patient can not open admin panel', () => {
    saveSession('t', { id: 7, username: 'patient1', name: 'Test', lastname: 'User', roleId: 3 });
    window.history.pushState({}, '', '/admin');
    render(<App />);
    expect(screen.queryByRole('button', { name: /reset database/i })).not.toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /welcome/i })).toBeInTheDocument();
  });

  test('doctor does not see add blood result', () => {
    saveSession('t', { id: 2, username: 'doctor1', name: 'Doc', lastname: 'Tor', roleId: 2 });
    window.history.pushState({}, '', '/home');
    render(<App />);
    expect(screen.queryByRole('link', { name: /add blood result/i })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: /delete my account/i })).toBeInTheDocument();
  });
});
