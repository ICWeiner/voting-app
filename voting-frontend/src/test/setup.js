import '@testing-library/jest-dom/vitest';

// jsdom does not implement window.confirm / window.alert
window.confirm = () => true;
window.alert = () => {};
