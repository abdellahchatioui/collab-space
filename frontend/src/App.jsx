import { useEffect, useState } from 'react';
import { useAuth } from './auth/AuthProvider.jsx';
import { apiRequest } from './services/api.js';

const services = [
  {
    name: 'Jakarta EE API',
    description: 'Open the first backend health endpoint.',
    href: 'http://localhost:9080/api/health',
    action: 'Open health endpoint',
  },
  {
    name: 'Keycloak',
    description: 'Open the local identity and access management console.',
    href: 'http://localhost:8081',
    action: 'Open Keycloak',
  },
];

function App() {
  const {
  authenticated,
  user,
  login,
  logout,
  getToken,
  } = useAuth();

  const [backendUser, setBackendUser] = useState(null);
  const [backendStatus, setBackendStatus] = useState('idle');
  const [backendError, setBackendError] = useState(null);

  useEffect(() => {
  if (!authenticated) {
    setBackendUser(null);
    setBackendStatus('idle');
    setBackendError(null);

    return;
  }

  const controller = new AbortController();
  let active = true;

  async function loadBackendUser() {
    setBackendStatus('loading');
    setBackendError(null);

    try {
      const data = await apiRequest('/me', {
        getToken,
        signal: controller.signal,
      });

      if (active) {
        setBackendUser(data);
        setBackendStatus('success');

        console.info('[API] Backend authentication successful.', data);
      }
    } catch (error) {
      if (active && error.name !== 'AbortError') {
        setBackendError(error.message);
        setBackendStatus('error');

        console.error('[API] Backend request failed:', error);
      }
    }
  }

  loadBackendUser();

  return () => {
    active = false;
    controller.abort();
  };
  }, [authenticated, getToken]);

  const handleLogin = async () => {
    try {
      await login();
    } catch (error) {
      console.error('[Auth] Login failed:', error);
    }
  };

  const handleLogout = async () => {
    try {
      await logout();
    } catch (error) {
      console.error('[Auth] Logout failed:', error);
    }
  };

  return (
    <main className="page-shell">
      <nav className="topbar" aria-label="Main navigation">
        <a className="brand" href="/" aria-label="CollabSpace home">
          <span className="brand-mark">C</span>
          <span>CollabSpace</span>
        </a>

        <div className="nav-actions">
          <span className="environment-pill">
            <span />
            Local development
          </span>

          {authenticated ? (
            <div className="auth-session">
              <span className="auth-username">
                {user?.username ?? 'Authenticated user'}
              </span>

              <button
                type="button"
                className="auth-button auth-button-secondary"
                onClick={handleLogout}
              >
                Sign out
              </button>
            </div>
          ) : (
            <button
              type="button"
              className="auth-button auth-button-primary"
              onClick={handleLogin}
            >
              Sign in
            </button>
          )}
        </div>
      </nav>

      <section className="hero">
        <p className="eyebrow">PROJECT WORKSPACE</p>

        <h1>
          Build better work, <span>together.</span>
        </h1>

        <p className="intro">
          A collaborative workspace for teams, projects, tasks, and real-time
          communication. The platform is being built step by step with React
          and Jakarta EE.
        </p>

        <div className="status-card">
          {authenticated && (
            <section className="api-verification-card" aria-live="polite">
              <p className="eyebrow">BACKEND AUTHENTICATION</p>

              <h2>API identity verification</h2>

              {backendStatus === 'loading' && (
                <p>Verifying your identity with Open Liberty...</p>
              )}

              {backendStatus === 'success' && (
                <div className="api-result">
                  <p>
                    <strong>Backend status:</strong> Authenticated
                  </p>

                  <p>
                    <strong>Username:</strong> {backendUser?.username}
                  </p>

                  <p>
                    <strong>Groups:</strong> {backendUser?.groups?.join(', ')}
                  </p>

                  <p>
                    <strong>Issuer:</strong> {backendUser?.issuer}
                  </p>
                </div>
              )}

              {backendStatus === 'error' && (
                <p className="api-error">
                  Backend request failed: {backendError}
                </p>
              )}
            </section>
          )}
          <div className="status-icon" aria-hidden="true">
            ✓
          </div>

          <div>
            <strong>
              {authenticated
                ? `Welcome, ${user?.firstName || user?.username}!`
                : 'Development environment initialized'}
            </strong>

            <p>
              {authenticated
                ? 'You are signed in. Next, we will connect your session to the backend APIs.'
                : 'React is running in Docker. Sign in with your CollabSpace account to test authentication.'}
            </p>
          </div>
        </div>
      </section>

      <section className="services" aria-labelledby="services-title">
        <div className="section-heading">
          <div>
            <p className="eyebrow">LOCAL SERVICES</p>
            <h2 id="services-title">Development endpoints</h2>
          </div>

          <span className="service-count">02 links</span>
        </div>

        <div className="service-grid">
          {services.map((service) => (
            <article className="service-card" key={service.name}>
              <div className="service-dot" />

              <h3>{service.name}</h3>

              <p>{service.description}</p>

              <a href={service.href} target="_blank" rel="noreferrer">
                {service.action} <span aria-hidden="true">↗</span>
              </a>
            </article>
          ))}
        </div>
      </section>

      <footer>
        <span>CollabSpace</span>
        <span>Authentication · Keycloak + Open Liberty</span>
      </footer>
    </main>
  );
}

export default App;