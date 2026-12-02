import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';

vi.mock('../helpers/axios_helper', () => ({
  request: vi.fn(),
  getAuthUser: vi.fn(() => null),
}));

// Layout pulls in the joker logo asset; keep tests focused on the detail page.
vi.mock('../pages/Layout', () => ({
  default: ({ children }) => <div data-testid="layout">{children}</div>,
}));

import { getAuthUser, request } from '../helpers/axios_helper';
import ContestContestantDetail from './ContestContestantDetail';

// same formatting the component uses, so assertions stay locale-stable
const fmt = (v) => `${Number(v).toLocaleString('pt-PT')} €`;

// labels live in <strong> children, so match the whole paragraph text
const byParagraph = (text) =>
  screen.getByText((content, el) => el?.tagName === 'P' && el.textContent.trim() === text);

const contestFixture = {
  id: 1,
  title: 'Joker - Episódio de hoje',
  description: 'concurso aberto para testar a aposta',
  startDateTime: '2026-12-02T21:00:00',
  endDateTime: '2026-12-02T22:00:00',
  prize: null,
  contestContestants: [
    {
      isSuperJoker: false,
      contestant: { id: 10, name: 'Carla', profession: 'Advogada', age: 29, studies: 'BACHELOR', notes: '' },
    },
    {
      isSuperJoker: true,
      contestant: { id: 11, name: 'Eduardo', profession: 'Professor', age: 45, studies: 'PHD', notes: '' },
    },
  ],
};

const PRIZE_OPTIONS = [0, 200, 500, 1000, 3000, 10000, 50000];

function renderDetail() {
  return render(
    <MemoryRouter initialEntries={['/contest-contestants/detail/1']}>
      <Routes>
        <Route path="/contest-contestants/detail/:id" element={<ContestContestantDetail />} />
      </Routes>
    </MemoryRouter>
  );
}

describe('ContestContestantDetail', () => {
  beforeEach(() => {
    request.mockReset();
    request.mockImplementation(async (method, url) => {
      if (method === 'get' && url === '/contests/1') {
        return { status: 200, data: contestFixture };
      }
      if (method === 'get' && url.startsWith('/vote/my')) {
        return { status: 204, data: null };
      }
      return { status: 200, data: {} };
    });
    getAuthUser.mockReset();
    getAuthUser.mockImplementation(() => ({ username: 'diogo', role: 'USER' }));
  });

  it('renders the contest and the team', async () => {
    renderDetail();

    await waitFor(() => {
      expect(screen.getByText('Joker - Episódio de hoje')).toBeInTheDocument();
    });

    expect(screen.getByText('Carla')).toBeInTheDocument();
    expect(screen.getByText('Eduardo')).toBeInTheDocument();
    expect(screen.getByText('Concorrente Principal')).toBeInTheDocument();
    expect(screen.getByText('Concorrente Super Joker')).toBeInTheDocument();

    // regular users can look and bet, but not manage the contest
    expect(screen.queryByRole('button', { name: 'Editar' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Eliminar' })).not.toBeInTheDocument();
  });

  it('offers the whole prize ladder and submits the selected bet', async () => {
    renderDetail();

    await waitFor(() => {
      // all seven ladder values are offered
      expect(PRIZE_OPTIONS.filter((v) => screen.getByRole('button', { name: fmt(v) })).length).toBe(7);
    });

    // Apostar is disabled until a value is picked
    expect(screen.getByRole('button', { name: 'Apostar' })).toBeDisabled();

    fireEvent.click(screen.getByRole('button', { name: fmt(3000) }));
    fireEvent.click(screen.getByRole('button', { name: 'Apostar' }));

    await waitFor(() => {
      expect(request).toHaveBeenCalledWith('post', '/vote', { contestId: 1, prize: 3000 });
    });
    await waitFor(() => {
      expect(byParagraph(`A sua aposta: ${fmt(3000)}`)).toBeInTheDocument();
    });
    // the ladder is gone once the bet is placed
    expect(screen.queryByRole('button', { name: 'Apostar' })).not.toBeInTheDocument();
  });

  it('shows the outcome once the result is published', async () => {
    const finished = { ...contestFixture, prize: 3000 };
    request.mockImplementation(async (method, url) => {
      if (method === 'get' && url === '/contests/1') {
        return { status: 200, data: finished };
      }
      if (method === 'get' && url.startsWith('/vote/my')) {
        return { status: 200, data: { contestId: 1, prize: 3000, date: '2026-12-02' } };
      }
      return { status: 200, data: {} };
    });

    renderDetail();

    await waitFor(() => {
      expect(byParagraph(`Resultado final: ${fmt(3000)}`)).toBeInTheDocument();
    });
    expect(screen.getByText('Acertaste! ✔')).toBeInTheDocument();
    // betting is closed once the result is out
    expect(screen.queryByRole('button', { name: 'Apostar' })).not.toBeInTheDocument();
  });

  it('shows the wrong outcome when the bet missed', async () => {
    const finished = { ...contestFixture, prize: 50000 };
    request.mockImplementation(async (method, url) => {
      if (method === 'get' && url === '/contests/1') {
        return { status: 200, data: finished };
      }
      if (method === 'get' && url.startsWith('/vote/my')) {
        return { status: 200, data: { contestId: 1, prize: 1000, date: '2026-12-02' } };
      }
      return { status: 200, data: {} };
    });

    renderDetail();

    await waitFor(() => {
      expect(screen.getByText('Erraste ✘')).toBeInTheDocument();
    });
  });

  it('lets an admin publish the result', async () => {
    getAuthUser.mockImplementation(() => ({ username: 'diogo', role: 'ADMIN' }));
    window.confirm = () => true;

    renderDetail();

    // admins also get the management buttons
    await waitFor(() => {
      expect(screen.getByRole('button', { name: 'Editar' })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: 'Eliminar' })).toBeInTheDocument();
    });

    const select = await waitFor(() => screen.getByLabelText(/Valor final do prémio/));
    fireEvent.change(select, { target: { value: '50000' } });
    fireEvent.click(screen.getByRole('button', { name: 'Publicar resultado' }));

    await waitFor(() => {
      expect(request).toHaveBeenCalledWith('put', '/contests/result/1', { prize: 50000 });
    });
  });

  it('tells anonymous visitors to log in instead of betting', async () => {
    getAuthUser.mockImplementation(() => null);

    renderDetail();

    await waitFor(() => {
      expect(screen.getByText(/Entre ou registe-se/)).toBeInTheDocument();
    });
    expect(screen.queryByRole('button', { name: 'Apostar' })).not.toBeInTheDocument();
  });
});
