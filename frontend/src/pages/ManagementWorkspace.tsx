import { useEffect, useState, type FormEvent } from 'react'
import { api } from '../services/apiClient'

export function ManagementWorkspace({ admin }: { admin: boolean }) {
  const [items, setItems] = useState<{ _id: string, name: string, enabled: boolean }[]>([])
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const refresh = () => { if (!admin) api<typeof items>('/applications').then(setItems).catch(failed => setError(failed.message)) }
  useEffect(refresh, [admin])
  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const id = String(data.get('id'))
    const action = String(data.get('action'))
    const name = String(data.get('name'))
    setError('')
    setNotice('')
    try {
      if (admin) await api('/admin/' + (action === 'approve' ? 'organisations/' : 'applications/') + encodeURIComponent(id) + '/' + action, {})
      else if (action === 'organisation') await api('/organisations', { id, name })
      else await api('/applications', { id, name, organisationId: data.get('organisation'),
        kind: action, fields: ['cgpa_at_least_8'] })
      setNotice(admin ? 'Change saved.' : 'Registration submitted.')
      refresh()
    } catch (failed) { setError(failed instanceof Error ? failed.message : 'Request failed.') }
  }
  const [action, setAction] = useState(admin ? 'approve' : 'organisation')
  useEffect(() => setAction(admin ? 'approve' : 'organisation'), [admin])
  return <><div className="page-heading"><div><p className="eyebrow">ConsentHub management</p><h1>{admin ? 'Administration' : 'Developer console'}</h1></div></div>
    {error && <p role="alert" className="alert alert-danger">{error}</p>}
    {notice && <p role="status" className="alert alert-success">{notice}</p>}
    <div className="workspace-grid"><form className="panel request-card" onSubmit={submit}>
      <label className="field-label">Action<select name="action" value={action} onChange={event => setAction(event.target.value)}>
        {admin ? <><option value="approve">Approve organisation</option><option value="enable">Enable application</option><option value="disable">Disable application</option></>
          : <><option value="organisation">Register organisation</option><option value="provider">Register provider</option><option value="consumer">Register consumer</option></>}
      </select></label>
      <p className="form-help">{admin ? (action === 'approve' ? 'First register an organisation as the developer, then enter that same organisation ID here.' : 'Enter the ID of an application registered by a developer. Example: demo-provider.') : (action === 'organisation' ? 'Example: ID = demo-university, Name = Demo University. An administrator must approve it before you register an application.' : 'Example: ID = demo-provider, Name = Demo Provider, Approved organisation ID = demo-university. Ask the administrator to enable the application after registration.')}</p>
      <label className="field-label">ID<input name="id" placeholder={admin && action !== 'approve' || !admin && action !== 'organisation' ? 'demo-provider' : 'demo-university'} required /></label>
      {!admin && <label className="field-label">Name<input name="name" placeholder={action === 'organisation' ? 'Demo University' : 'Demo Provider'} required /></label>}
      {!admin && action !== 'organisation' && <label className="field-label">Approved organisation ID<input name="organisation" placeholder="demo-university" required /></label>}
      <button className="primary-button">{admin ? 'Save change' : 'Register'}</button>
    </form>{!admin && <section><h2>Your applications</h2>{items.length ? items.map(item => <article className="panel grant-card" key={item._id}>
      <h3>{item.name}</h3><p>{item._id} · {item.enabled ? 'Enabled' : 'Disabled'}</p></article>) : <p className="panel empty">No applications registered.</p>}</section>}</div>
  </>
}
