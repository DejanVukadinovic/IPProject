import { useEffect, useMemo, useState } from 'react';
import { api } from './api';

const initialCv = { summary: '', education: '', skills: '', experience: '' };
const weekStart = () => { const d = new Date(); const offset = (d.getDay() + 6) % 7; d.setDate(d.getDate() - offset); return d.toISOString().slice(0, 10); };

function Login({ onLogin }) {
  const [email, setEmail] = useState('student@internships.local');
  const [password, setPassword] = useState('DevPassword123!');
  const [error, setError] = useState(''); const [busy, setBusy] = useState(false);
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); try { await onLogin(email, password); } catch (err) { setError(err.message); } finally { setBusy(false); } }
  return <main className="login-shell"><section className="login-copy"><span className="brand-mark">PH</span><p className="eyebrow">STUDENT PORTAL</p><h1>Find the practice that moves you forward.</h1><p>Manage your CV, discover opportunities, and keep your internship progress in one thoughtful workspace.</p></section><section className="login-card"><h2>Welcome back</h2><p>Sign in to continue your internship journey.</p><form onSubmit={submit}><label>Email<input type="email" value={email} onChange={e => setEmail(e.target.value)} required /></label><label>Password<input type="password" value={password} onChange={e => setPassword(e.target.value)} required /></label>{error && <div className="error">{error}</div>}<button disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button></form><small>Development student credentials are prefilled.</small></section></main>;
}

function App() {
  const [session, setSession] = useState(() => JSON.parse(localStorage.getItem('student-session') || 'null'));
  const [student, setStudent] = useState(null); const [tab, setTab] = useState('discover');
  const [data, setData] = useState({ internships: [], companies: [], technologies: [], applications: [], recommendations: [], diary: [] });
  const [error, setError] = useState(''); const [loading, setLoading] = useState(false);

  const request = (path, options) => api(path, { token: session?.accessToken, ...options });
  async function login(email, password) {
    const next = await api('/api/auth/login', { method: 'POST', body: { email, password } });
    if (next.role !== 'STUDENT') throw new Error('This portal is available to student accounts only.');
    localStorage.setItem('student-session', JSON.stringify(next)); setSession(next);
  }
  function logout() { localStorage.removeItem('student-session'); setSession(null); setStudent(null); }
  async function refresh() {
    if (!session) return; setLoading(true); setError('');
    try {
      const students = await request('/api/students'); const mine = students.find(s => s.user?.id === session.userId);
      if (!mine) throw new Error('Your student profile could not be found.');
      setStudent(mine);
      const [internships, companies, technologies, applications, recommendations, diary] = await Promise.all([
        request('/api/internships/available'), request('/api/companies'), request('/api/technologies'), request(`/api/applications/student/${mine.id}`), request(`/api/ai-recommendations/student/${mine.id}/top`), request(`/api/diary/student/${mine.id}`)
      ]);
      setData({ internships, companies, technologies, applications, recommendations: recommendations.slice(0, 5), diary });
    } catch (err) { setError(err.message); } finally { setLoading(false); }
  }
  useEffect(() => { refresh(); }, [session]); // eslint-disable-line react-hooks/exhaustive-deps
  if (!session) return <Login onLogin={login} />;
  const nav = [['discover', 'Discover'], ['applications', 'My applications'], ['cv', 'My CV'], ['diary', 'Weekly diary']];
  return <div className="app"><nav className="topbar"><div className="logo"><span className="brand-mark">PH</span><span>PracticeHub</span></div><div className="nav-links">{nav.map(([id, label]) => <button className={tab === id ? 'active' : ''} key={id} onClick={() => setTab(id)}>{label}</button>)}</div><div className="account"><div className="avatar">{student ? `${student.firstName?.[0] || ''}${student.lastName?.[0] || ''}` : '…'}</div><button className="signout" onClick={logout}>Sign out</button></div></nav><main className="content"><header><div><p className="eyebrow">STUDENT WORKSPACE</p><h1>{tab === 'discover' ? 'Discover opportunities' : tab === 'applications' ? 'My applications' : tab === 'cv' ? 'My Europass CV' : 'Weekly diary'}</h1></div></header>{error && <div className="error"><span>{error}</span><button onClick={refresh}>Try again</button></div>}{loading && !student ? <div className="empty">Loading your workspace…</div> : <Page tab={tab} data={data} student={student} request={request} refresh={refresh} />}</main></div>;
}

function Page({ tab, ...props }) { return tab === 'discover' ? <Discover {...props} /> : tab === 'applications' ? <Applications {...props} /> : tab === 'cv' ? <Cv {...props} /> : <Diary {...props} />; }

function Discover({ data, student, request, refresh }) {
  const [search, setSearch] = useState(''); const [company, setCompany] = useState(''); const [technology, setTechnology] = useState(''); const [notice, setNotice] = useState('');
  const applied = new Map(data.applications.map(a => [a.internship?.id, a]));
  const internships = useMemo(() => data.internships.filter(i => (!search || `${i.title} ${i.description}`.toLowerCase().includes(search.toLowerCase())) && (!company || String(i.company?.id) === company) && (!technology || i.technologies?.some(t => String(t.id) === technology))), [data.internships, search, company, technology]);
  async function apply(internshipId) { setNotice(''); try { await request('/api/applications', { method: 'POST', body: { studentId: student.id, internshipId } }); setNotice('Application submitted.'); refresh(); } catch (e) { setNotice(e.message); } }
  return <><section className="intro"><div><p>Browse active placements matched to your interests and apply directly with your current CV.</p></div><div className="stats"><strong>{data.internships.length}</strong><span>open opportunities</span></div></section>{notice && <div className="notice">{notice}</div>}<section className="filters"><input placeholder="Search roles or keywords" value={search} onChange={e => setSearch(e.target.value)} /><select value={company} onChange={e => setCompany(e.target.value)}><option value="">All companies</option>{data.companies.map(c => <option value={c.id} key={c.id}>{c.name}</option>)}</select><select value={technology} onChange={e => setTechnology(e.target.value)}><option value="">All technologies</option>{data.technologies.map(t => <option value={t.id} key={t.id}>{t.name}</option>)}</select></section>{data.recommendations.length > 0 && <section className="recommendations"><div className="section-title"><div><p className="eyebrow">FOR YOU</p><h2>Recommended opportunities</h2></div><span>Top {data.recommendations.length} matches</span></div><div className="recommendation-grid">{data.recommendations.map(r => <article className="recommendation" key={r.id}><span className="score">{Math.round(Number(r.score) * 100)}% match</span><h3>{r.internship?.title}</h3><p>{r.explanation}</p></article>)}</div></section>}<section><div className="section-title"><h2>All opportunities</h2><span>{internships.length} results</span></div><div className="job-grid">{internships.map(i => { const application = applied.get(i.id); return <article className="job" key={i.id}><div className="job-top"><span>{i.company?.name || 'Company'}</span>{i.startDate && <small>{i.startDate} — {i.endDate}</small>}</div><h3>{i.title}</h3><p>{i.description}</p><div className="tags">{i.technologies?.map(t => <span key={t.id}>{t.name}</span>)}</div><footer>{application ? <span className={`status ${application.status?.toLowerCase()}`}>{application.status}</span> : <button onClick={() => apply(i.id)}>Apply now</button>}</footer></article>; })}</div>{internships.length === 0 && <div className="empty">No opportunities match those filters.</div>}</section></>;
}

function Applications({ data }) { return <section><p className="lead">Track every placement you have applied for. The company will update your status here.</p><div className="application-list">{data.applications.map(a => <article className="application" key={a.id}><div><h2>{a.internship?.title}</h2><p>{a.internship?.company?.name} · Applied {a.appliedAt?.slice(0, 10)}</p></div><span className={`status ${a.status?.toLowerCase()}`}>{a.status}</span></article>)}{!data.applications.length && <div className="empty">You have not applied to any internships yet.</div>}</div></section>; }

function Cv({ student, request }) {
  const [cv, setCv] = useState(initialCv); const [photo, setPhoto] = useState(null); const [message, setMessage] = useState(''); const [busy, setBusy] = useState(false);
  function update(key, value) { setCv(current => ({ ...current, [key]: value })); }
  async function submit(e) { e.preventDefault(); setBusy(true); setMessage(''); try { const aiTextSnapshot = Object.entries(cv).map(([key, value]) => `${key}: ${value}`).join('\n'); let created; if (photo) { const form = new FormData(); form.append('cv', new Blob([JSON.stringify({ studentId: student.id, europassJson: JSON.stringify(cv), aiTextSnapshot })], { type: 'application/json' })); form.append('photo', photo); created = await request('/api/cvs/with-photo', { method: 'POST', body: form }); } else created = await request('/api/cvs', { method: 'POST', body: { studentId: student.id, europassJson: JSON.stringify(cv), aiTextSnapshot } }); const url = await request(`/api/cvs/${created.id}/pdf`); setMessage(<a href={url.downloadUrl} target="_blank" rel="noreferrer">Your Europass PDF is ready — open it.</a>); } catch (err) { setMessage(err.message); } finally { setBusy(false); } }
  return <section className="cv-layout"><div><p className="lead">Keep a concise, up-to-date profile. Saving creates a new active Europass PDF for your applications.</p><form className="cv-form" onSubmit={submit}>{[['summary', 'Professional summary'], ['education', 'Education'], ['skills', 'Skills & technologies'], ['experience', 'Experience']].map(([key, label]) => <label key={key}>{label}<textarea rows="4" value={cv[key]} onChange={e => update(key, e.target.value)} placeholder={`Add your ${label.toLowerCase()}…`} required /></label>)}<label>Profile photo <input type="file" accept="image/*" onChange={e => setPhoto(e.target.files?.[0] || null)} /></label><button disabled={busy}>{busy ? 'Creating PDF…' : 'Save CV & generate PDF'}</button>{message && <div className="notice">{message}</div>}</form></div><aside className="cv-tip"><p className="eyebrow">EUROPASS</p><h2>A CV companies can use.</h2><p>Include practical technologies, relevant coursework, and measurable project outcomes for stronger matches.</p></aside></section>;
}

function Diary({ data, student, request, refresh }) {
  const accepted = data.applications.filter(a => a.status === 'ACCEPTED'); const [entry, setEntry] = useState({ applicationId: '', weekStartDate: weekStart(), activities: '' }); const [editing, setEditing] = useState(null); const [message, setMessage] = useState('');
  async function submit(e) { e.preventDefault(); setMessage(''); try { const body = { ...entry, studentId: student.id, applicationId: Number(entry.applicationId) }; if (editing) await request(`/api/diary/${editing}`, { method: 'PUT', body: { weekStartDate: entry.weekStartDate, activities: entry.activities } }); else await request('/api/diary', { method: 'POST', body }); setEntry({ applicationId: '', weekStartDate: weekStart(), activities: '' }); setEditing(null); setMessage('Weekly entry saved.'); refresh(); } catch (err) { setMessage(err.message); } }
  function edit(item) { setEditing(item.id); setEntry({ applicationId: item.application?.id || '', weekStartDate: item.weekStartDate, activities: item.activities }); }
  async function remove(id) { if (!confirm('Delete this diary entry?')) return; try { await request(`/api/diary/${id}`, { method: 'DELETE' }); refresh(); } catch (err) { setMessage(err.message); } }
  if (!accepted.length) return <section className="empty"><h2>Your diary opens after acceptance.</h2><p>Once a company accepts one of your applications, you can record your weekly work here.</p></section>;
  return <section className="diary-layout"><form className="diary-form" onSubmit={submit}><h2>{editing ? 'Edit weekly entry' : 'Add weekly entry'}</h2><label>Placement<select value={entry.applicationId} onChange={e => setEntry({ ...entry, applicationId: e.target.value })} required disabled={Boolean(editing)}><option value="">Choose an accepted placement</option>{accepted.map(a => <option value={a.id} key={a.id}>{a.internship?.title} · {a.internship?.company?.name}</option>)}</select></label><label>Week starting<input type="date" value={entry.weekStartDate} onChange={e => setEntry({ ...entry, weekStartDate: e.target.value })} required /></label><label>Activities<textarea rows="6" value={entry.activities} onChange={e => setEntry({ ...entry, activities: e.target.value })} required placeholder="What did you work on this week?" /></label><button>{editing ? 'Update entry' : 'Save entry'}</button>{editing && <button className="secondary" type="button" onClick={() => { setEditing(null); setEntry({ applicationId: '', weekStartDate: weekStart(), activities: '' }); }}>Cancel</button>}{message && <div className="notice">{message}</div>}</form><div className="entries"><h2>Previous entries</h2>{data.diary.map(item => <article key={item.id}><div><strong>Week of {item.weekStartDate}</strong><p>{item.activities}</p></div><div><button className="text-button" onClick={() => edit(item)}>Edit</button><button className="text-button danger" onClick={() => remove(item.id)}>Delete</button></div></article>)}{!data.diary.length && <p className="muted">No entries yet.</p>}</div></section>;
}

export default App;
