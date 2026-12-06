import { useEffect, useState, type FormEvent } from 'react'
import { api } from '../services/apiClient'
import { fieldNames } from './StudentWorkspace'

type Application = { _id: string, title: string, candidate: string, fields: string[] }

export function TalentPortal() {
  const [applications, setApplications] = useState<Application[]>([])
  const [requestFields, setRequestFields] = useState(['cgpa_at_least_8'])
  const [uses, setUses] = useState(5)
  const [messages, setMessages] = useState<Record<string, string>>({})
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => { api<Application[]>('/talentportal').then(setApplications).catch(failed => setError(failed.message)) }, [])
  const request = async (event: FormEvent) => {
    event.preventDefault()
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const application = await api<Application>('/talentportal/requests', { fields: requestFields, hours: 24, uses })
      setApplications(current => [application, ...current])
      setNotice('Request sent to Mira Rao.')
    } catch (failed) { setError(failed instanceof Error ? failed.message : 'Request failed.') }
    finally { setBusy(false) }
  }
  const verify = async (id: string, field: string) => {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const result = await api<Record<string, unknown>>('/talentportal/verify', { grantId: id, fields: [field], accessId: crypto.randomUUID() })
      const value = result.result ?? result[field]
      const message = field === 'cgpa_at_least_8' ? 'Eligibility result: ' + (value ? 'Eligible' : 'Not eligible') :
        (fieldNames[field] ?? field) + ': ' + String(value)
      setMessages(current => ({ ...current, [id]: message }))
    } catch (failed) { setMessages(current => ({ ...current, [id]: failed instanceof Error ? failed.message : 'Verification failed.' })) }
    finally { setBusy(false) }
  }
  const requestAgain = async (application: Application) => {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      const next = await api<Application>('/talentportal/requests', { fields: application.fields, hours: 24, uses })
      setApplications(current => [next, ...current])
      setNotice('New request sent. The student must approve it before sharing again.')
    } catch (failed) { setError(failed instanceof Error ? failed.message : 'Request failed.') }
    finally { setBusy(false) }
  }
  return <>
    <div className="page-heading"><div><p className="eyebrow">Recruiter workspace</p><h1>TalentPortal</h1>
      <p>Request academic verification for a fictional internship applicant.</p></div></div>
    {error && <p className="alert alert-danger" role="alert">{error}</p>}
    {notice && <p className="alert alert-success" role="status">{notice}</p>}
    <div className="workspace-grid">
      <section><h2>New verification</h2><form className="panel request-card" onSubmit={request}>
        <h3>Software Engineering Internship</h3><p>Applicant · Mira Rao</p>
        <fieldset className="permissions"><legend>Choose requested fields</legend>
          {Object.entries(fieldNames).map(([field, name]) => <label className="choice" key={field}>
            <input type="checkbox" checked={requestFields.includes(field)} onChange={event => setRequestFields(event.target.checked
              ? [...requestFields, field] : requestFields.filter(item => item !== field))} />{name}</label>)}
        </fieldset>
        <label className="field-label">Requested access limit<select value={uses} onChange={event => setUses(Number(event.target.value))}>
          <option value={1}>One time</option><option value={5}>Five times</option><option value={-1}>Unlimited</option>
        </select></label>
        <button className="primary-button" disabled={busy || !requestFields.length}>Send consent request</button>
      </form></section>
      <section><h2>Submitted requests</h2>{applications.length ? applications.map(application => <article className="panel grant-card" data-testid={'application-' + application._id} key={application._id}>
        <h3>{application.title}</h3><p>{application.candidate}</p>
        <div className="action-row">
          {(application.fields ?? []).map(field => <button className={field === 'cgpa_at_least_8' ? 'primary-button' : 'secondary-button'} key={field} disabled={busy} onClick={() => void verify(application._id, field)}>Check {fieldNames[field] ?? field}</button>)}
          {application.fields?.length > 0 && <button className="secondary-button" disabled={busy} onClick={() => void requestAgain(application)}>Request to share again</button>}
        </div>
        <small>A new request uses the access limit selected above and requires student approval.</small>
        {messages[application._id] && <p className="result" role="status">{messages[application._id]}</p>}
      </article>) : <p className="panel empty">No requests submitted.</p>}</section>
    </div>
  </>
}

export function UniVault() {
  const [record, setRecord] = useState('')
  const [error, setError] = useState('')
  useEffect(() => { api<{ record: string }>('/univault').then(result => setRecord(result.record)).catch(failed => setError(failed.message)) }, [])
  return <><div className="page-heading"><div><p className="eyebrow">University records</p><h1>UniVault</h1>
    <p>UniVault holds the academic record and checks ConsentHub before sharing any approved information.</p></div></div>
    {error && <p className="alert alert-danger" role="alert">{error}</p>}
    <section className="panel grant-card"><h2>Linked identity</h2><p role="status">{record || 'Checking provider connection…'}</p></section>
  </>
}
