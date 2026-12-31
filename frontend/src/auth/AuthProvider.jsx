import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react';

import keycloak, {
  getAuthSnapshot,
  subscribeToAuthChanges,
} from './keycloak.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [authState, setAuthState] = useState(
    () => getAuthSnapshot()
  );

  // Subscribe to Keycloak authentication events.
  useEffect(() => {
    const syncAuthState = () => {
      setAuthState(getAuthSnapshot());
    };

    const unsubscribe = subscribeToAuthChanges(syncAuthState);

    // Synchronize state when the provider mounts.
    syncAuthState();

    return unsubscribe;
  }, []);

  // Redirect the user to Keycloak login.
  const login = useCallback((options = {}) => {
    return keycloak.login({
      ...options,
      redirectUri: options.redirectUri ?? window.location.origin,
    });
  }, []);

  // Redirect the user to Keycloak logout.
  const logout = useCallback((options = {}) => {
    return keycloak.logout({
      ...options,
      redirectUri: options.redirectUri ?? window.location.origin,
    });
  }, []);

  // Obtain a valid access token.
  const getToken = useCallback(async () => {
    if (!keycloak.authenticated) {
      throw new Error('User is not authenticated.');
    }

    try {
      await keycloak.updateToken(30);

      return keycloak.token;
    } catch (error) {
      keycloak.clearToken();
      throw error;
    }
  }, []);

  const value = useMemo(
    () => ({
      authenticated: authState.authenticated,
      user: authState.user,
      login,
      logout,
      getToken,
    }),
    [authState, login, logout, getToken]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

// Custom hook for consuming authentication context.
export function useAuth() {
  const context = useContext(AuthContext);

  if (context === null) {
    throw new Error(
      'useAuth must be used inside an AuthProvider.'
    );
  }

  return context;
}