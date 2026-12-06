import { useEffect, useState, type FormEvent } from 'react'
import { api, identity } from '../services/apiClient'

export const fieldNames: Record<string, string> = {
  fullName: 'Full name', branch: 'Branch', graduationYear: 'Graduation year', cgpa: 'Exact CGPA',
  cgpa_at_least_8: 'CGPA is at least 8.0', no_pending_subjects: 'No pending subjects',
  branch_it_or_cse: 'Branch is IT or CSE', graduation_year_2029: 'Graduates in 2029',
}

type ConsentRequest = {
  id: string
  providerId: string
  consumerId: string
  requestedFields: string[]
  maximumExpiry: string
  maximumUses: number
  status: string
}
type Grant = {
  _id: string, approvedFields: string[], status: string, expiresAt: string, consumerId: string, remainingUses: number
}
type Audit = { _id: string, accessId: string, at: string, providerId: string, consumerId: string, allowed: boolean, reason?: string }

const displayName = (id: string) => id === 'talentportal' ? 'TalentPortal' : id === 'univault' ? 'UniVault' : id
const date = (value: string) => new Date(value).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' })

function RequestCard({ request, busy, act, shareAgain }: {
  request: ConsentRequest, busy: boolean, shareAgain: boolean, act: (path: string, data: object) => Promise<void>
}) {
  const [fields, setFields] = useState<string[]>(request.requestedFields.filter(field => field === 'cgpa_at_least_8'))
  const [hours, setHours] = useState(1)
  const [uses, setUses] = useState(1)
  const approve = (event: FormEvent) => {
    event.preventDefault()
    const expiresAt = new Date(Math.min(Date.now() + hours * 3600000, Date.parse(request.maximumExpiry))).toISOString()
    void act('/requests/' + request.id + '/approve', { fields, expiresAt, uses })
  }
  return <form className="panel request-card" data-testid={'request-' + request.id} onSubmit={approve}>
    <div className="panel-head"><div><span className="eyebrow">Internship eligibility</span><h3>{displayName(request.consumerId)}</h3>
      <p>Requested from {displayName(request.providerId)}</p></div><span className="badge status">Pending</span></div>
    <fieldset className="permissions"><legend>Choose information to share</legend>
      {request.requestedFields.map(field => <label className="choice" key={field}>
        <input type="checkbox" checked={fields.includes(field)} onChange={event =>
          setFields(event.target.checked ? [...fields, field] : fields.filter(item => item !== field))} />
        <span>{fieldNames[field] ?? field}{field === 'cgpa_at_least_8' && <small>Only a yes or no result is shared.</small>}</span>
      </label>)}
    </fieldset>
    <div className="limits">
      <label>Permission validity<select value={hours} onChange={event => setHours(Number(event.target.value))}>
        <option value={1}>Up to 1 hour</option><option value={24}>Up to 24 hours</option><option value={168}>Up to 7 days</option>
      </select></label>
      <label>Access limit<select value={uses} onChange={event => setUses(Number(event.target.value))}>
        <option value={1}>One time</option>{(request.maximumUses >= 5 || request.maximumUses === -1) && <option value={5}>Five times</option>}
      {request.maximumUses === -1 && <option value={-1}>Unlimited</option>}
      </select></label>
    </div>
    <div className="action-row"><button className="primary-button" disabled={busy || !fields.length}>{shareAgain ? 'Share again' : 'Approve selected'}</button>
      <button type="button" className="secondary-button" disabled={busy} onClick={() => void act('/requests/' + request.id + '/reject', {})}>Reject request</button></div>
  </form>
}

export function StudentWorkspace() {
  const [providerStatus, setProviderStatus] = useState('Connecting to UniVault…')
  const [requests, setRequests] = useState<ConsentRequest[]>([])
  const [grants, setGrants] = useState<Grant[]>([])
  const [audit, setAudit] = useState<Audit[]>([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const refresh = async () => {
    setBusy(true)
    try {
      const [inbox, permissions, history] = await Promise.all([
        api<ConsentRequest[]>('/consent-requests'), api<Grant[]>('/consents'), api<Audit[]>('/audit-events'),
      ])
      setRequests(inbox)
      setGrants(permissions)
      setAudit(history)
    } catch (failed) { setError(String(failed instanceof Error ? failed.message : failed)) }
    finally { setBusy(false) }
  }
  useEffect(() => { void refresh() }, [])
  useEffect(() => { api<{ provider: string }>('/univault').then(() => setProviderStatus('Provider connected')).catch(() => setProviderStatus('Provider unavailable')) }, [])
  const act = async (path: string, data: object) => {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await api(path, data)
      setNotice(path.endsWith('/approve') ? 'Permission approved.' : path.endsWith('/reject') ? 'Request rejected.' : 'Permission revoked.')
      await refresh()
    } catch (failed) { setError(failed instanceof Error ? failed.message : 'Request failed.') }
    finally { setBusy(false) }
  }
  const pending = requests.filter(request => request.status === 'PENDING' && Date.parse(request.maximumExpiry) > Date.now())
  return <>
    <div className="page-heading"><div><p className="eyebrow">Student workspace</p><h1>Your permissions</h1>
      <p>Review requests and control future access to your academic information.</p></div>
      <button className="secondary-button" disabled={busy} onClick={() => { setError(''); setNotice(''); void refresh() }}>Refresh</button></div>
    {error && <p className="alert alert-danger" role="alert">{error}</p>}
    {notice && <p className="alert alert-success" role="status">{notice}</p>}
    <section className="records-summary" aria-labelledby="records-title"><div><p className="eyebrow">University records</p><h2 id="records-title">My records</h2><p>UniVault is the university provider for the demo academic record. It checks your permission before sharing information.</p></div><span className="records-tag" role="status">{providerStatus}</span></section>
    <section className="sample-certificates" aria-labelledby="samples-title"><p className="eyebrow">Fictional examples</p><h2 id="samples-title">Sample certificates</h2><p>Illustrations for the prototype; these are not uploaded or verified records.</p><div className="certificate-list">{['Certificate of Achievement', 'Academic Merit Certificate', 'Course Completion Certificate'].map((title, index) => <article className="panel certificate" key={title}><span className="certificate-number">SAMPLE / 0{index + 1}</span><h3>{title}</h3><p>Awarded to Mira Rao</p><small>Demo University · Fictional specimen</small></article>)}</div></section>
    <div className="workspace-grid">
      <section aria-labelledby="requests"><h2 id="requests">Consent requests</h2>
        {pending.length ? pending.map(request => <RequestCard key={request.id} request={request} busy={busy} act={act} shareAgain={grants.some(grant => grant.consumerId === request.consumerId)} />) :
          <div className="panel empty">{busy ? 'Loading requests…' : 'No pending requests.'}</div>}
      </section>
      <section aria-labelledby="grants"><h2 id="grants">Permissions</h2>
        {grants.length ? grants.map(grant => {
          const state = grant.status === 'REVOKED' ? 'Revoked' : Date.parse(grant.expiresAt) <= Date.now() ? 'Expired' :
            grant.remainingUses === 0 ? 'Exhausted' : 'Active'
          return <article className="panel grant-card" key={grant._id} data-testid={'grant-' + grant._id}>
            <div className="panel-head"><h3>{displayName(grant.consumerId)}</h3><span className="badge status">{state}</span></div>
            <p>{grant.approvedFields.map(field => fieldNames[field] ?? field).join(', ')}</p>
            <p>{grant.remainingUses === -1 ? 'Unlimited access' : grant.remainingUses + ' remaining'} · Expires {date(grant.expiresAt)}</p>
            {state === 'Active' && <button className="secondary-button" disabled={busy}
              onClick={() => void act('/consents/' + grant._id + '/revoke', {})}>Revoke permission</button>}
          </article>
        }) : <div className="panel empty">No granted permissions.</div>}
      </section>
    </div>
    <section aria-labelledby="history" className="history"><h2 id="history">Access history</h2>
      <div className="panel">{audit.length ? <div className="table-responsive"><table className="table mb-0">
        <thead><tr><th scope="col">Application</th><th scope="col">Provider</th><th scope="col">Outcome</th><th scope="col">Details</th><th scope="col">Time</th></tr></thead>
        <tbody>{audit.map(event => <tr key={event._id}><td>{displayName(event.consumerId)}</td><td>{displayName(event.providerId)}</td>
          <td>{event.allowed ? 'Allowed' : 'Denied'}</td><td>{event.reason ?? '—'}</td><td>{date(event.at)}</td></tr>)}</tbody>
      </table></div> : <p className="empty">No access attempts yet.</p>}</div>
    </section>
  </>
}

export function role(name: string) { return identity.hasRealmRole(name) }
