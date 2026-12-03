const KEY = 'onboarding_current_user';

export const getCurrentUser = () => {
  try { return JSON.parse(localStorage.getItem(KEY)); } catch { return null; }
};

export const setCurrentUser = (user) => {
  localStorage.setItem(KEY, JSON.stringify(user));
};

export const clearCurrentUser = () => {
  localStorage.removeItem(KEY);
};
