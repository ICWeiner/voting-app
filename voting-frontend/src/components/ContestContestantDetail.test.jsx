import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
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

const contestFixture = {
  id: 1,
  title: 'Joker - Episódio de hoje',
  description: 'Episódio diário',
  startDateTime: '2026-12-01T21:00:00',
  endDateTime: '2026-12-01T22:00:00',
  prize: 3000,
  contestContestants: [
    {
      isSuperJoker: false,
      voteCount: 4,
      contestant: { id: 10, name: 'Ana', profession: 'Engenheira', age: 30, studies: 'MASTER', notes: '' },
    },
    {
      isSuperJoker: true,
      voteCount: 2,
      contestant: { id: 11, name: 'Bruno', profession: 'Médico', age: 40, studies: 'PHD', notes: '' },
    },
  ],
};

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

  it('renders the contest and both contestants with their vote counts', async () => {
    renderDetail();

    await waitFor(() => {
      expect(screen.getByText('Joker - Episódio de hoje')).toBeInTheDocument();
    });

    expect(screen.getByText('Ana')).toBeInTheDocument();
    expect(screen.getByText('Bruno')).toBeInTheDocument();
    expect(screen.getByText('Concorrente Principal')).toBeInTheDocument();
    expect(screen.getByText('Concorrente Super Joker')).toBeInTheDocument();

    expect(screen.getAllByText(/Votos:/).length).toBe(2);
    expect(screen.getByText('4')).toBeInTheDocument();
    expect(screen.getByText('2')).toBeInTheDocument();
  });

  it('shows vote buttons when the user has not voted yet', async () => {
    renderDetail();

    await waitFor(() => {
      expect(screen.getAllByRole('button', { name: 'Votar' }).length).toBe(2);
    });
  });

  it('casts a vote for a contestant and marks it as the user vote', async () => {
    renderDetail();

    let voteButton;
    await waitFor(() => {
      voteButton = screen.getAllByRole('button', { name: 'Votar' })[0];
    });
    voteButton.click();

    await waitFor(() => {
      expect(request).toHaveBeenCalledWith('post', '/vote', { contestId: 1, contestantId: 10 });
    });
    await waitFor(() => {
      expect(screen.getByText('O meu voto')).toBeInTheDocument();
    });
    expect(screen.getByText('Já votou neste concurso')).toBeInTheDocument();
  });

  it('disables voting when the user has already voted in this contest', async () => {
    request.mockImplementation(async (method, url) => {
      if (method === 'get' && url === '/contests/1') {
        return { status: 200, data: contestFixture };
      }
      if (method === 'get' && url.startsWith('/vote/my')) {
        return { status: 200, data: { contestId: 1, contestantId: 11, date: '2026-12-01' } };
      }
      return { status: 200, data: {} };
    });

    renderDetail();

    await waitFor(() => {
      expect(screen.getByText('O meu voto')).toBeInTheDocument();
    });
    expect(screen.queryByRole('button', { name: 'Votar' })).not.toBeInTheDocument();
    expect(screen.queryByText('Já votou neste concurso')).toBeInTheDocument();
  });

  it('shows the winner and my outcome once the result is published', async () => {
    const finished = {
      ...contestFixture,
      winnerContestantId: 10, // Ana won
    };
    request.mockImplementation(async (method, url) => {
      if (method === 'get' && url === '/contests/1') {
        return { status: 200, data: finished };
      }
      if (method === 'get' && url.startsWith('/vote/my')) {
        return { status: 200, data: { contestId: 1, contestantId: 10, date: '2026-12-01' } };
      }
      return { status: 200, data: {} };
    });

    renderDetail();

    await waitFor(() => {
      expect(screen.getByText(/🏆 Vencedor/)).toBeInTheDocument();
    });
    expect(screen.getByText('Acertaste! ✔')).toBeInTheDocument();
    expect(screen.getByText('Erraste ✘')).toBeInTheDocument();
    // voting is closed once the result is out
    expect(screen.queryByRole('button', { name: 'Votar' })).not.toBeInTheDocument();
  });

  it('lets an admin publish the result', async () => {
    getAuthUser.mockImplementation(() => ({ username: 'diogo', role: 'ADMIN' }));

    renderDetail();

    let markWinnerButtons;
    await waitFor(() => {
      markWinnerButtons = screen.getAllByRole('button', { name: 'Marcar como vencedor' });
    });
    expect(markWinnerButtons.length).toBe(2);

    markWinnerButtons[0].click();
    await waitFor(() => {
      expect(request).toHaveBeenCalledWith('put', '/contests/result/1', { contestantId: 10 });
    });
  });
});
