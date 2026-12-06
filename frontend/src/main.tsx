import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import 'bootstrap/dist/css/bootstrap.min.css'
import './style.css'

function App() {
  const [status, setStatus] = useState('Checking connection…')
  useEffect(() => {
    const controller = new AbortController()
    fetch('/actuator/health', { signal: controller.signal })
      .then(response => setStatus(response.ok ? 'Connected' : 'Service unavailable'))
      .catch(() => { if (!controller.signal.aborted) setStatus('Service unavailable') })
    return () => controller.abort()
  }, [])
  return <div className="shell"><header><div className="brand"><span className="brand-mark">C</span> ConsentHub</div><span className="environment">ACADEMIC PROTOTYPE</span></header>
    <main className="container"><div className="eyebrow">YOUR PRIVACY, YOUR CONTROL</div><h1>Share permission,<br/><em>not unnecessary information.</em></h1><p className="intro">ConsentHub is being built to help you decide what independent applications can access and for how long.</p>
    <section className="status-panel" aria-labelledby="status-heading"><div><div className="eyebrow">SYSTEM STATUS</div><h2 id="status-heading">Building the foundation</h2><p>The consent workflow is not available yet. No permissions can be granted from this screen.</p></div><div className="connection" role="status"><span className="dot"/>Backend: {status}</div></section>
    <section className="steps" aria-labelledby="journey-heading"><div className="section-title"><h2 id="journey-heading">How it will work</h2><span>THE CONSENT JOURNEY</span></div><div className="row g-4">{[['01','Review','See who is asking, why they need access, and which details they request.'],['02','Choose','Approve only the information and duration you are comfortable sharing.'],['03','Stay in control','Review access history and revoke future access through participating providers.']].map(([n,title,description]) => <article className="col-md-4" key={n}><div className="step"><span>{n}</span><h3>{title}</h3><p>{description}</p></div></article>)}</div></section></main><footer>ConsentHub <span>·</span> Built for thoughtful sharing</footer></div>
}

createRoot(document.getElementById('root')!).render(<React.StrictMode><App /></React.StrictMode>)
