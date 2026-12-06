import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import 'bootstrap/dist/css/bootstrap.min.css'
import './style.css'
import { identity, session } from './services/apiClient'
import { role, StudentWorkspace } from './pages/StudentWorkspace'
import { TalentPortal } from './pages/IntegrationWorkspace'
import { ManagementWorkspace } from './pages/ManagementWorkspace'

const demos = [
  { username: 'student', title: 'Student', description: 'Manage permissions and records' },
  { username: 'recruiter', title: 'Recruiter', description: 'Request verification' },
  { username: 'developer', title: 'Developer', description: 'Register applications' },
  { username: 'administrator', title: 'Administrator', description: 'Manage organisations and access' },
]

function App() {
  const [ready, setReady] = useState(false)
  const [signedIn, setSignedIn] = useState(false)
  const [error, setError] = useState(false)
  useEffect(() => { session.then(setSignedIn).catch(() => setError(true)).finally(() => setReady(true)) }, [])
  const workspace = signedIn ? (role('administrator') ? 'administrator' : role('developer') ? 'developer' : role('recruiter') ? 'recruiter' : role('student') ? 'student' : '') : ''
  useEffect(() => {
    if (ready && signedIn && workspace) window.history.replaceState(null, '', '/workspace/' + workspace)
    else if (ready && !signedIn && window.location.pathname !== '/') window.history.replaceState(null, '', '/')
  }, [ready, signedIn, workspace])
  const redirectUri = window.location.origin + '/'
  const login = (loginHint?: string) => void identity.login({ redirectUri, ...(loginHint ? { loginHint } : {}) })
  return <div className="shell">
    <header className="site-header">
      <a className="brand" href="/"><span className="brand-mark" aria-hidden="true">C</span>ConsentHub</a>
      <span className="header-label">CONSENT / CONTROL / TRUST</span>
      {signedIn && <button className="secondary-button" onClick={() => void identity.logout({ redirectUri })}>Sign out</button>}
    </header>
    <main className="container">
      {!ready ? <p role="status">Connecting to sign-in…</p> : error ? <p role="alert">Sign-in is unavailable. Confirm Keycloak is running and reload.</p> :
        !signedIn ? <div className="sign-in">
          <div className="intro"><p className="eyebrow">A clearer way to share</p><h1>Your information.<br /><span>Your choice.</span></h1>
            <p>Manage academic permissions, request verification, and keep access under control in one place.</p>
            <div className="action-row"><button className="primary-button" onClick={() => login()}>Sign in <span aria-hidden="true">↗</span></button>
              <button className="secondary-button" onClick={() => void identity.register({ redirectUri })}>Create account</button></div>
          </div>
          <section className="demo-section" aria-labelledby="demo-title"><div className="demo-heading"><div><p className="eyebrow">Explore the prototype</p><h2 id="demo-title">Try a demo account</h2></div><span className="demo-indicator">● DEMO</span></div>
            <p>Choose a role to sign in. The demo password is available in your local setup.</p>
            <div className="demo-list">{demos.map((demo, i) => <button key={demo.username} className="demo-option" onClick={() => login(demo.username)}>
              <span className="demo-number">0{i + 1}</span><span><strong>{demo.title}</strong><small>{demo.description}</small></span><span className="demo-arrow" aria-hidden="true">↗</span>
            </button>)}</div>
          </section>
        </div> : workspace === 'student' ? <StudentWorkspace /> : workspace === 'recruiter' ? <TalentPortal /> :
        workspace === 'developer' || workspace === 'administrator' ? <ManagementWorkspace admin={workspace === 'administrator'} /> :
        <div className="sign-in"><h1>Workspace unavailable</h1><p>This account has no supported role. Contact an administrator.</p></div>}
    </main>
    <footer>ConsentHub <span aria-hidden="true">/</span> Academic prototype with fictional records
      <span aria-hidden="true">/</span><a href="/api-docs.html">API reference</a></footer>
  </div>
}

createRoot(document.getElementById('root')!).render(<App />)
