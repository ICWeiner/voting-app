import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import ComingSoon from './ComingSoon';

function renderAt(path) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <Routes>
        <Route path="/soon/:feature" element={<ComingSoon />} />
        <Route path="/" element={<div>home</div>} />
      </Routes>
    </MemoryRouter>
  );
}

describe('ComingSoon', () => {
  it('shows the feature name and a way back', () => {
    renderAt('/soon/ranking');

    expect(screen.getByRole('heading', { name: 'Ranking' })).toBeInTheDocument();
    expect(screen.getByText(/brevemente/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Voltar aos concursos' })).toHaveAttribute('href', '/');
  });

  it('falls back gracefully for unknown features', () => {
    renderAt('/soon/whatever-new-idea');

    expect(screen.getByText('Esta página')).toBeInTheDocument();
  });
});
