import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import 'bootstrap/dist/css/bootstrap.min.css'
import './style.css'
import { identity, session } from './services/apiClient'
import { role, StudentWorkspace } from './pages/StudentWorkspace'
import { TalentPortal, UniVault } from './pages/IntegrationWorkspace'
import { ManagementWorkspace } from './pages/ManagementWorkspace'

function App() {
  const [ready, setReady] = useState(false)
  const [signedIn, setSignedIn] = useState(false)
  const [error, setError] = useState(false)
  const page = window.location.pathname
  useEffect(() => { session.then(setSignedIn).catch(() => setError(true)).finally(() => setReady(true)) }, [])
  const title = page === '/talentportal' ? 'TalentPortal' : page === '/univault' ? 'UniVault' : 'ConsentHub'
  return <div className="shell">
    <header className="site-header">
      <a className="brand" href="/"><span className="brand-mark" aria-hidden="true">C</span>ConsentHub</a>
      <nav aria-label="Applications"><a aria-current={page === '/' ? 'page' : undefined} href="/">ConsentHub</a>
        <a aria-current={page === '/univault' ? 'page' : undefined} href="/univault">UniVault</a>
        <a aria-current={page === '/talentportal' ? 'page' : undefined} href="/talentportal">TalentPortal</a>
      </nav>
      {signedIn && <button className="secondary-button" onClick={() => void identity.logout({ redirectUri: window.location.origin + page })}>Sign out</button>}
    </header>
    <main className="container">
      {!ready ? <p role="status">Connecting to sign-in…</p> : error ? <p role="alert">Sign-in is unavailable. Confirm Keycloak is running and reload.</p> :
        !signedIn ? <div className="sign-in"><p className="eyebrow">Education and recruitment demo</p><h1>{title}</h1>
          <p>{page === '/talentportal' ? 'Sign in as the demo recruiter to request academic verification.' :
            page === '/univault' ? 'Sign in as the demo student to check your linked academic record.' :
            'Sign in to review and manage requests to share academic information.'}</p>
          <div className="action-row"><button className="primary-button" onClick={() => void identity.login()}>Sign in</button>
          <button className="secondary-button" onClick={() => void identity.register()}>Create account</button></div></div> :
        page === '/talentportal' && role('recruiter') ? <TalentPortal /> :
        page === '/univault' && role('student') ? <UniVault /> :
        page === '/' && role('student') ? <StudentWorkspace /> :
        page === '/' && (role('developer') || role('administrator')) ? <ManagementWorkspace admin={role('administrator')} /> :
        <div className="sign-in"><h1>{title}</h1><p>{page === '/talentportal' ? 'TalentPortal requires the recruiter account.' :
          'This page requires a student or ConsentHub management account.'} Sign out to switch accounts.</p></div>}
    </main>
    <footer>ConsentHub <span aria-hidden="true">·</span> Academic prototype with fictional records
      <span aria-hidden="true">·</span><a href="/api-docs.html">API reference</a></footer>
  </div>
}

createRoot(document.getElementById('root')!).render(<App />)
