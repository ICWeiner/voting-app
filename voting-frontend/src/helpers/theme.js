export const getStoredTheme = () => {
  const stored = window.localStorage.getItem("theme");
  return stored === "dark" || stored === "light" ? stored : null;
};

export const applyTheme = (theme) => {
  document.documentElement.setAttribute("data-bs-theme", theme);
  window.localStorage.setItem("theme", theme);
};
