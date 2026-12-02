import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';

vi.mock('../helpers/axios_helper', () => ({
  request: vi.fn(),
  setAuthHeader: vi.fn(),
  setAuthUser: vi.fn(),
}));

import { request, setAuthHeader, setAuthUser } from '../helpers/axios_helper';
import LoginRegisterPage from './LoginRegisterPage';

function renderPage() {
  return render(
    <MemoryRouter initialEntries={['/auth']}>
      <LoginRegisterPage />
    </MemoryRouter>
  );
}

describe('LoginRegisterPage', () => {
  beforeEach(() => {
    request.mockReset();
    request.mockImplementation(async () => ({
      status: 200,
      data: { token: 'test-token', username: 'diogo', role: 'USER' },
    }));
    setAuthHeader.mockClear();
    setAuthUser.mockClear();
  });

  it('shows the login form by default', () => {
    renderPage();

    expect(screen.getAllByRole('tab', { name: 'Entrar' }).length).toBe(1);
    expect(screen.getByLabelText('Utilizador ou Email')).toBeInTheDocument();
    expect(screen.queryByLabelText('Email')).not.toBeInTheDocument();
  });

  it('switches to the register form', () => {
    renderPage();

    fireEvent.click(screen.getByRole('tab', { name: 'Registar' }));

    expect(screen.getByLabelText('Nome de utilizador')).toBeInTheDocument();
    expect(screen.getByLabelText('Email')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('mínimo 8 caracteres')).toBeInTheDocument();
  });

  it('submits the login form and stores the session', async () => {
    renderPage();

    fireEvent.change(screen.getByLabelText('Utilizador ou Email'), {
      target: { value: 'diogo' },
    });
    fireEvent.change(screen.getByLabelText('Password'), {
      target: { value: 'secret123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));

    await waitFor(() => {
      expect(request).toHaveBeenCalledWith('post', '/auth/login', {
        identifier: 'diogo',
        password: 'secret123',
      });
    });
    await waitFor(() => {
      expect(setAuthHeader).toHaveBeenCalledWith('test-token');
      expect(setAuthUser).toHaveBeenCalledWith(
        expect.objectContaining({ username: 'diogo', role: 'USER' })
      );
    });
  });

  it('shows the backend error message on failed login', async () => {
    request.mockImplementation(async () => {
      const err = new Error('fail');
      err.response = { data: { message: 'Invalid password' } };
      throw err;
    });

    renderPage();

    fireEvent.change(screen.getByLabelText('Utilizador ou Email'), {
      target: { value: 'diogo' },
    });
    fireEvent.change(screen.getByLabelText('Password'), {
      target: { value: 'wrongpass' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));

    await waitFor(() => {
      expect(screen.getByText('Invalid password')).toBeInTheDocument();
    });
  });
});
