import React from 'react';
import ReactDOM from 'react-dom/client';

import App from './App.jsx';
import keycloak from './auth/keycloak.js';
import { AuthProvider } from './auth/AuthProvider.jsx';

import './style.css';

const root = ReactDOM.createRoot(
  document.getElementById('root')
);

async function bootstrap() {
  try {
    const authenticated = await keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
    });

    console.info(
      '[Auth] Keycloak initialized.',
      { authenticated }
    );

    root.render(
      <React.StrictMode>
        <AuthProvider>
          <App />
        </AuthProvider>
      </React.StrictMode>
    );
  } catch (error) {
    console.error(
      '[Auth] Keycloak initialization failed:',
      error
    );

    root.render(
      <main style={{ padding: '2rem', fontFamily: 'sans-serif' }}>
        <h1>Authentication initialization failed</h1>
        <p>
          Check that Keycloak is running and the frontend
          authentication configuration is correct.
        </p>
      </main>
    );
  }
}

bootstrap();