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
  return (
    <main className="page-shell">
      <nav className="topbar" aria-label="Main navigation">
        <a className="brand" href="/" aria-label="CollabSpace home">
          <span className="brand-mark">C</span>
          <span>CollabSpace</span>
        </a>
        <span className="environment-pill"><span /> Local development</span>
      </nav>

      <section className="hero">
        <p className="eyebrow">PROJECT WORKSPACE</p>
        <h1>Build better work, <span>together.</span></h1>
        <p className="intro">
          A collaborative workspace for teams, projects, tasks, and real-time communication.
          The platform is being built step by step with React and Jakarta EE.
        </p>
        <div className="status-card">
          <div className="status-icon">✓</div>
          <div>
            <strong>Development environment initialized</strong>
            <p>React is running in Docker. Next: verify the backend and infrastructure services.</p>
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
        <span>Milestone 0 · Infrastructure foundation</span>
      </footer>
    </main>
  );
}

export default App;
