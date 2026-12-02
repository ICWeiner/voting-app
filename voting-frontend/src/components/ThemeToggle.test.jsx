import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import ThemeToggle from './ThemeToggle';
import { applyTheme, getStoredTheme } from '../helpers/theme';

function currentTheme() {
  return document.documentElement.getAttribute('data-bs-theme');
}

describe('ThemeToggle', () => {
  beforeEach(() => {
    window.localStorage.clear();
    document.documentElement.setAttribute('data-bs-theme', 'light');
  });

  afterEach(() => {
    document.documentElement.setAttribute('data-bs-theme', 'light');
  });

  it('toggles between light and dark and persists the choice', () => {
    render(<ThemeToggle />);

    // light -> dark
    fireEvent.click(screen.getByTitle('Mudar para tema escuro'));
    expect(currentTheme()).toBe('dark');
    expect(window.localStorage.getItem('theme')).toBe('dark');

    // dark -> light
    fireEvent.click(screen.getByTitle('Mudar para tema claro'));
    expect(currentTheme()).toBe('light');
    expect(window.localStorage.getItem('theme')).toBe('light');
  });

  it('helpers apply and read the stored theme', () => {
    applyTheme('dark');
    expect(currentTheme()).toBe('dark');
    expect(getStoredTheme()).toBe('dark');

    window.localStorage.setItem('theme', 'nonsense');
    expect(getStoredTheme()).toBeNull();
  });
});
