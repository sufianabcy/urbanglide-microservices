import { useEffect, useState } from 'react'
import { api, getSession, saveSession } from './api'

// A few preset places so booking doesn't need raw coordinates
const PLACES = [
  { name: 'KL University', lat: 16.4419, lng: 80.6226 },
  { name: 'Vijayawada Railway Station', lat: 16.5185, lng: 80.6199 },
  { name: 'Benz Circle', lat: 16.4997, lng: 80.6563 },
  { name: 'Gannavaram Airport', lat: 16.5304, lng: 80.7968 },
  { name: 'Prakasam Barrage', lat: 16.5062, lng: 80.6050 },
]

const roleOf = (session) => (session?.role || '').replace('ROLE_', '')
const money = (v) => (v == null ? '-' : `₹${Number(v).toFixed(2)}`)

export default function App() {
  const [session, setSession] = useState(getSession())

  const logout = () => {
    saveSession(null)
    setSession(null)
  }

  return (
    <div className="page">
      <header className="topbar">
        <div className="brand">
          <span className="logo">UG</span> UrbanGlide
        </div>
        {session && (
          <div className="who">
            <span className="tag">{roleOf(session)}</span>
            <span className="muted">{session.email}</span>
            <button className="link" onClick={logout}>Log out</button>
          </div>
        )}
      </header>

      <main className="content">
        {!session && <Auth onLogin={(s) => { saveSession(s); setSession(s) }} />}
        {session && roleOf(session) === 'RIDER' && <Rider />}
        {session && roleOf(session) === 'DRIVER' && <Driver />}
        {session && roleOf(session) === 'ADMIN' && <Admin />}
      </main>

      <footer className="footer muted">
        React → API Gateway → Eureka → Spring Boot microservices
      </footer>
    </div>
  )
}

/* ---------------- Auth ---------------- */

function Auth({ onLogin }) {
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ email: '', password: '', role: 'RIDER' })
  const [msg, setMsg] = useState(null)
  const [busy, setBusy] = useState(false)

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setMsg(null)
    try {
      if (mode === 'register') {
        await api('/users/add', { method: 'POST', body: form })
      }
      const user = await api('/users/login', {
        method: 'POST',
        body: { email: form.email, password: form.password },
      })
      onLogin(user)
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="card narrow">
      <div className="tabs">
        <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Log in</button>
        <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Sign up</button>
      </div>
      <form onSubmit={submit} className="form">
        <label>Email<input type="email" required value={form.email} onChange={set('email')} /></label>
        <label>Password<input type="password" required value={form.password} onChange={set('password')} /></label>
        {mode === 'register' && (
          <label>I am a
            <select value={form.role} onChange={set('role')}>
              <option value="RIDER">Rider</option>
              <option value="DRIVER">Driver</option>
            </select>
          </label>
        )}
        <button className="primary" disabled={busy}>
          {busy ? 'Please wait…' : mode === 'login' ? 'Log in' : 'Create account'}
        </button>
        <Message msg={msg} />
      </form>
      <p className="muted small">A JWT is issued by UserService on login and sent as a Bearer token on every request.</p>
    </div>
  )
}

/* ---------------- Rider ---------------- */

function Rider() {
  const [pickup, setPickup] = useState(0)
  const [drop, setDrop] = useState(2)
  const [method, setMethod] = useState('UPI')
  const [rides, setRides] = useState([])
  const [payments, setPayments] = useState([])
  const [msg, setMsg] = useState(null)

  const load = async () => {
    try {
      const [r, p] = await Promise.all([api('/users/rides/my'), api('/users/payments/my')])
      setRides((r || []).sort((a, b) => b.id - a.id))
      setPayments((p || []).sort((a, b) => b.id - a.id))
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    }
  }

  useEffect(() => { load() }, [])

  const book = async (e) => {
    e.preventDefault()
    if (pickup === drop) return setMsg({ type: 'error', text: 'Pickup and drop must differ.' })
    try {
      const p = PLACES[pickup], d = PLACES[drop]
      const ride = await api('/users/rides/book', {
        method: 'POST',
        body: {
          pickupLatitude: p.lat, pickupLongitude: p.lng,
          dropoffLatitude: d.lat, dropoffLongitude: d.lng,
          paymentMethod: method,
        },
      })
      setMsg({ type: 'ok', text: `Ride #${ride.id} requested. Estimated fare ${money(ride.estimatedFare)}.` })
      load()
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    }
  }

  const act = async (id, action) => {
    try {
      await api(`/users/rides/${id}/${action}`, { method: 'PUT' })
      load()
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    }
  }

  return (
    <div className="grid">
      <section className="card">
        <h2>Book a ride</h2>
        <form onSubmit={book} className="form">
          <label>Pickup
            <select value={pickup} onChange={(e) => setPickup(+e.target.value)}>
              {PLACES.map((p, i) => <option key={p.name} value={i}>{p.name}</option>)}
            </select>
          </label>
          <label>Drop
            <select value={drop} onChange={(e) => setDrop(+e.target.value)}>
              {PLACES.map((p, i) => <option key={p.name} value={i}>{p.name}</option>)}
            </select>
          </label>
          <label>Payment
            <select value={method} onChange={(e) => setMethod(e.target.value)}>
              {['UPI', 'CARD', 'WALLET', 'CASH'].map((m) => <option key={m}>{m}</option>)}
            </select>
          </label>
          <button className="primary">Request ride</button>
          <Message msg={msg} />
        </form>
      </section>

      <section className="card wide">
        <div className="row-between">
          <h2>My rides</h2>
          <button className="link" onClick={load}>Refresh</button>
        </div>
        <RideTable
          rides={rides}
          actions={(r) => (
            <>
              {['REQUESTED', 'ACCEPTED'].includes(r.status) && (
                <button className="small-btn" onClick={() => act(r.id, 'cancel')}>Cancel</button>
              )}
              {r.status === 'COMPLETED' && (
                <button className="small-btn" onClick={() => act(r.id, 'pay')}>Pay</button>
              )}
            </>
          )}
        />
      </section>

      <section className="card wide">
        <h2>My payments</h2>
        {payments.length === 0 ? <p className="muted">No payments yet.</p> : (
          <table>
            <thead><tr><th>#</th><th>Ride</th><th>Amount</th><th>Method</th><th>Status</th><th>Txn</th></tr></thead>
            <tbody>
              {payments.map((p) => (
                <tr key={p.id}>
                  <td>{p.id}</td><td>{p.rideId}</td><td>{money(p.amount)}</td>
                  <td>{p.paymentMethod}</td><td><Status s={p.status} /></td>
                  <td className="mono">{p.transactionId}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}

/* ---------------- Driver ---------------- */

function Driver() {
  const [profile, setProfile] = useState(undefined)
  const [open, setOpen] = useState([])
  const [mine, setMine] = useState([])
  const [msg, setMsg] = useState(null)

  const load = async () => {
    try {
      const me = await api('/users/drivers/me')
      setProfile(me)
      const [o, m] = await Promise.all([api('/users/rides/open'), api('/users/drivers/rides')])
      setOpen(o || [])
      setMine((m || []).sort((a, b) => b.id - a.id))
    } catch (err) {
      if (err.status === 404) setProfile(null)
      else setMsg({ type: 'error', text: err.message })
    }
  }

  useEffect(() => { load() }, [])

  const run = async (fn) => {
    setMsg(null)
    try {
      await fn()
      load()
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    }
  }

  if (profile === undefined) return <p className="muted">Loading…</p>
  if (profile === null) return <DriverProfileForm onDone={load} />

  const online = profile.status === 'AVAILABLE'

  return (
    <div className="grid">
      <section className="card">
        <h2>{profile.name}</h2>
        <p className="muted">{profile.vehicleDetails} · {profile.licenseNumber}</p>
        <p>Status: <Status s={profile.status} /></p>
        {profile.status !== 'BUSY' && (
          <button
            className="primary"
            onClick={() => run(() => api(`/users/drivers/status?status=${online ? 'OFFLINE' : 'AVAILABLE'}`, { method: 'PUT' }))}
          >
            {online ? 'Go offline' : 'Go online'}
          </button>
        )}
        <Message msg={msg} />
      </section>

      <section className="card wide">
        <div className="row-between">
          <h2>Open ride requests</h2>
          <button className="link" onClick={load}>Refresh</button>
        </div>
        <RideTable
          rides={open}
          empty="No open requests right now."
          actions={(r) => online && (
            <button className="small-btn" onClick={() => run(() => api(`/users/rides/${r.id}/accept`, { method: 'PUT' }))}>Accept</button>
          )}
        />
      </section>

      <section className="card wide">
        <h2>My trips</h2>
        <RideTable
          rides={mine}
          actions={(r) => (
            <>
              {r.status === 'ACCEPTED' && (
                <button className="small-btn" onClick={() => run(() => api(`/users/rides/${r.id}/start`, { method: 'PUT' }))}>Start</button>
              )}
              {r.status === 'IN_PROGRESS' && (
                <button className="small-btn" onClick={() => run(() => api(`/users/rides/${r.id}/complete`, { method: 'PUT' }))}>Complete</button>
              )}
            </>
          )}
        />
      </section>
    </div>
  )
}

function DriverProfileForm({ onDone }) {
  const [form, setForm] = useState({ name: '', phone: '', licenseNumber: '', vehicleDetails: '' })
  const [msg, setMsg] = useState(null)
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    try {
      await api('/users/drivers/profile', { method: 'POST', body: form })
      onDone()
    } catch (err) {
      setMsg({ type: 'error', text: err.message })
    }
  }

  return (
    <div className="card narrow">
      <h2>Set up your driver profile</h2>
      <form onSubmit={submit} className="form">
        <label>Full name<input required value={form.name} onChange={set('name')} /></label>
        <label>Phone (10 digits)<input required value={form.phone} onChange={set('phone')} placeholder="9876543210" /></label>
        <label>License number<input required value={form.licenseNumber} onChange={set('licenseNumber')} /></label>
        <label>Vehicle<input required value={form.vehicleDetails} onChange={set('vehicleDetails')} placeholder="White Swift · AP16 AB 1234" /></label>
        <button className="primary">Save profile</button>
        <Message msg={msg} />
      </form>
    </div>
  )
}

/* ---------------- Admin ---------------- */

function Admin() {
  const [rides, setRides] = useState([])
  const [drivers, setDrivers] = useState([])
  const [msg, setMsg] = useState(null)

  useEffect(() => {
    Promise.all([api('/users/rides'), api('/users/drivers')])
      .then(([r, d]) => { setRides(r || []); setDrivers(d || []) })
      .catch((err) => setMsg({ type: 'error', text: err.message }))
  }, [])

  return (
    <div className="grid">
      <Message msg={msg} />
      <section className="card wide">
        <h2>All drivers</h2>
        <table>
          <thead><tr><th>#</th><th>Name</th><th>Vehicle</th><th>Status</th></tr></thead>
          <tbody>
            {drivers.map((d) => (
              <tr key={d.id}><td>{d.id}</td><td>{d.name}</td><td>{d.vehicleDetails}</td><td><Status s={d.status} /></td></tr>
            ))}
          </tbody>
        </table>
      </section>
      <section className="card wide">
        <h2>All rides</h2>
        <RideTable rides={rides} />
      </section>
    </div>
  )
}

/* ---------------- Shared bits ---------------- */

function RideTable({ rides, actions, empty = 'No rides yet.' }) {
  if (!rides.length) return <p className="muted">{empty}</p>
  return (
    <table>
      <thead>
        <tr><th>#</th><th>Distance</th><th>Fare</th><th>Payment</th><th>Status</th>{actions && <th></th>}</tr>
      </thead>
      <tbody>
        {rides.map((r) => (
          <tr key={r.id}>
            <td>{r.id}</td>
            <td>{r.distanceKm != null ? `${r.distanceKm.toFixed(1)} km` : '-'}</td>
            <td>{money(r.fare ?? r.estimatedFare)}</td>
            <td>{r.paymentMethod}</td>
            <td><Status s={r.status} /></td>
            {actions && <td className="actions">{actions(r)}</td>}
          </tr>
        ))}
      </tbody>
    </table>
  )
}

function Status({ s }) {
  return <span className={`status status-${(s || '').toLowerCase()}`}>{s}</span>
}

function Message({ msg }) {
  if (!msg) return null
  return <p className={`msg ${msg.type}`}>{msg.text}</p>
}
