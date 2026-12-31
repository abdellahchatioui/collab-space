import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL,
  realm: import.meta.env.VITE_KEYCLOAK_REALM,
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID,
});

// Subscribers interested in authentication changes.
const authListeners = new Set();

function notifyAuthListeners() {
  authListeners.forEach((listener) => listener());
}

// Register callbacks before keycloak.init() is called.
keycloak.onAuthSuccess = notifyAuthListeners;
keycloak.onAuthRefreshSuccess = notifyAuthListeners;
keycloak.onAuthRefreshError = notifyAuthListeners;
keycloak.onAuthLogout = notifyAuthListeners;
keycloak.onAuthError = notifyAuthListeners;

// Refresh the token when it expires.
keycloak.onTokenExpired = async () => {
  try {
    await keycloak.updateToken(30);
  } catch (error) {
    console.error('[Auth] Failed to refresh expired token:', error);
    keycloak.clearToken();
  }

  notifyAuthListeners();
};

export function subscribeToAuthChanges(listener) {
  authListeners.add(listener);

  // Return an unsubscribe function.
  return () => {
    authListeners.delete(listener);
  };
}

export function getAuthSnapshot() {
  const authenticated = Boolean(keycloak.authenticated);
  const claims = keycloak.tokenParsed;

  const user = authenticated && claims
    ? {
        id: claims.sub ?? null,
        username: claims.preferred_username ?? null,
        email: claims.email ?? null,
        firstName: claims.given_name ?? null,
        lastName: claims.family_name ?? null,
        fullName: claims.name ?? null,
        groups: Array.isArray(claims.groups) ? claims.groups : [],
      }
    : null;

  return {
    authenticated,
    user,
  };
}

export default keycloak;