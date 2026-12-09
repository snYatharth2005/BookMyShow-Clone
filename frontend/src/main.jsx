import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Link, Route, Routes, useParams } from 'react-router-dom';
import './styles.css';
import './seat.css';
import './booking.css';

async function readJson(path, signal) {
  const response = await fetch(path, { signal });
  if (!response.ok) throw new Error(`Request failed (${response.status})`);
  return response.json();
}

function useResource(path) {
  const [state, setState] = useState({ loading: true, data: null, error: null });
  useEffect(() => {
    const request = new AbortController();
    setState({ loading: true, data: null, error: null });
    readJson(path, request.signal)
      .then(data => setState({ loading: false, data, error: null }))
      .catch(error => {
        if (error.name !== 'AbortError') setState({ loading: false, data: null, error });
      });
    return () => request.abort();
  }, [path]);
  return state;
}

function Header() {
  return <header className="header"><div className="shell header-inner">
    <Link className="brand" to="/">cine<span>book</span><small>LIGHTS. CAMERA. YOU.</small></Link>
    <nav aria-label="Main navigation"><Link to="/">Movies</Link><span>Events — coming soon</span></nav>
    <div className="location" aria-label="Demo city">Mumbai · Demo city</div>
  </div></header>;
}

function Status({ resource, empty }) {
  if (resource.loading) return <p className="state" role="status">Loading…</p>;
  if (resource.error) return <p className="state error" role="alert">Unable to load this page. Please refresh and try again.</p>;
  if (Array.isArray(resource.data) && resource.data.length === 0) return <p className="state">{empty}</p>;
  return null;
}

function Home() {
  const movies = useResource('/api/movies');
  const [query, setQuery] = useState('');
  const visible = (movies.data || []).filter(movie =>
    `${movie.title} ${movie.language}`.toLowerCase().includes(query.trim().toLowerCase()));
  return <>
    <section className="hero"><div className="shell hero-inner"><div>
      <p className="eyebrow">YOUR NEXT STORY STARTS HERE</p>
      <h1>Feel more.<br/><em>Watch together.</em></h1>
      <p className="hero-copy">Discover a film, find a show and make a night of it.</p>
      <a className="button" href="#movies">Explore movies <span aria-hidden="true">↗</span></a>
    </div><div className="hero-art" aria-hidden="true"><div className="reel">✦</div><span>THE BIG SCREEN AWAITS</span></div></div></section>
    <main className="shell section" id="movies">
      <div className="section-top"><div><p className="eyebrow accent">NOW SHOWING</p><h2>Find your movie</h2></div>
        <label className="search">Search movies <input value={query} onChange={event => setQuery(event.target.value)} placeholder="Title or language" /></label></div>
      <Status resource={movies} empty="No movies are available yet." />
      {!movies.loading && !movies.error && <div className="movie-grid">
        {visible.map((movie, index) => <Link className="movie-card" key={movie.id} to={`/movies/${movie.id}`}>
          <div className={`poster poster-${index % 3}`}><span className="poster-kicker">CINEBOOK ORIGINAL</span><strong>{movie.title}</strong><span>IN CINEMAS</span></div>
          <h3>{movie.title}</h3><p>{movie.language} · {movie.durationMinutes} min</p>
        </Link>)}
      </div>}
      {!movies.loading && !movies.error && visible.length === 0 && movies.data.length > 0 && <p className="state">No movies match your search.</p>}
    </main>
  </>;
}

function MovieDetail() {
  const { id } = useParams();
  const movie = useResource(`/api/movies/${id}`);
  const shows = useResource(`/api/shows?movieId=${id}`);
  return <main className="shell detail">
    <Link className="back" to="/">← All movies</Link>
    <Status resource={movie} />
    {movie.data && <><div className="detail-heading"><div className="detail-symbol" aria-hidden="true">✦</div><div>
      <p className="eyebrow accent">NOW SHOWING</p><h1>{movie.data.title}</h1>
      <p className="metadata">{movie.data.language} · {movie.data.durationMinutes} min</p>
      <p className="synopsis">{movie.data.synopsis}</p>
    </div></div><section className="show-section"><p className="eyebrow accent">PICK YOUR MOMENT</p><h2>Upcoming shows</h2>
      <Status resource={shows} empty="No upcoming shows for this movie." />
      {shows.data?.length > 0 && <div className="show-list">{shows.data.map(show =>
        <div className="show" key={show.id}><div><strong>{show.cinemaName}</strong><p>{show.screenName}</p></div>
          <div className="show-action"><time dateTime={show.startsAt}>{new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short', timeZone: 'Asia/Kolkata' }).format(new Date(show.startsAt))}</time>
            <Link className="show-link" to={`/shows/${show.id}/seats`}>Choose seats →</Link></div>
        </div>)}</div>}
      <p className="note">Demo showtimes and seats. A seat hold is temporary and is not a paid ticket.</p>
    </section></>}
  </main>;
}

function SeatPage() {
  const { showId } = useParams();
  const resource = useResource(`/api/inventory/shows/${showId}/seats`);
  const [seats, setSeats] = useState([]);
  const [selected, setSelected] = useState([]);
  const [hold, setHold] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [remaining, setRemaining] = useState(0);
  const [email, setEmail] = useState('');
  const [requestKey, setRequestKey] = useState(null);
  const [unknown, setUnknown] = useState(false);

  useEffect(() => { if (resource.data) setSeats(resource.data); }, [resource.data]);
  useEffect(() => {
    if (!hold) return;
    const tick = () => setRemaining(Math.max(0, Math.ceil((new Date(hold.expiresAt).getTime() - Date.now()) / 1000)));
    tick();
    const timer = setInterval(tick, 1000);
    return () => clearInterval(timer);
  }, [hold]);

  function toggle(id) {
    if (unknown) return;
    setSelected(current => current.includes(id) ? current.filter(value => value !== id) : current.length < 8 ? [...current, id] : current);
  }

  async function reserve() {
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) {
      setError('Enter a valid email address before holding seats.');
      return;
    }
    setBusy(true);
    setError('');
    const key = requestKey || crypto.randomUUID();
    setRequestKey(key);
    try {
      const response = await fetch('/api/bookings', {
        method: 'POST', headers: { 'Content-Type': 'application/json', 'Idempotency-Key': key },
        body: JSON.stringify({ showId: Number(showId), seatIds: selected, customerEmail: email.trim() }),
      });
      const booking = await response.json();
      if (response.status === 202) {
        setUnknown(true);
        setError('The outcome is still being checked. Use the button again to retry the same request.');
        return;
      }
      if (response.status === 409) {
        setUnknown(false);
        setRequestKey(null);
        setError('A seat was taken. Please choose again.');
        readJson(`/api/inventory/shows/${showId}/seats`).then(setSeats).catch(() => {});
        return;
      }
      if (!response.ok) throw new Error('Could not hold these seats.');
      setUnknown(false);
      setHold(booking);
      setSelected([]);
      readJson(`/api/inventory/shows/${showId}/seats`).then(setSeats).catch(() => {});
    } catch (cause) {
      setUnknown(true);
      setError('The request outcome is unknown. Retry with the same selection to check it.');
      readJson(`/api/inventory/shows/${showId}/seats`).then(setSeats).catch(() => {});
    } finally { setBusy(false); }
  }

  const total = selected.reduce((sum, id) => sum + Number(seats.find(seat => seat.id === id)?.price || 0), 0);
  const rows = [...new Set(seats.map(seat => seat.rowLabel))];
  return <main className="shell detail seat-page"><Link className="back" to="/">← Movies</Link>
    <p className="eyebrow accent">SHOW #{showId}</p><h1>Choose your seats</h1>
    <p className="metadata">Select up to eight seats. Prices are shown in Indian rupees.</p>
    <Status resource={resource} empty="No seats are configured for this show." />
    {seats.length > 0 && <div className="seat-map"><div className="seat-legend"><span>□ Available</span><span>■ Selected</span><span>▣ Held or sold</span></div>
      {rows.map(row => <div className="seat-row" key={row}><strong>{row}</strong>{seats.filter(seat => seat.rowLabel === row).map(seat =>
        <button key={seat.id} className={`seat ${selected.includes(seat.id) ? 'chosen' : seat.status.toLowerCase()}`}
          disabled={seat.status !== 'AVAILABLE' || Boolean(hold) || unknown} onClick={() => toggle(seat.id)}
          aria-label={`${row}${seat.seatNumber}, ₹${seat.price}, ${seat.status.toLowerCase()}`}
          aria-pressed={selected.includes(seat.id)}>{seat.seatNumber}</button>)}</div>)}
      <div className="screen">SCREEN THIS WAY</div></div>}
    <label className="email-input">Email for booking updates<input type="email" value={email} onChange={event => setEmail(event.target.value)}
      placeholder="you@example.com" disabled={Boolean(hold) || unknown} autoComplete="email" /></label>
    {error && <p className="state error" role="alert">{error}</p>}
    {hold && <div className="state success" role="status"><strong>Seats held temporarily.</strong> Your hold expires in {Math.floor(remaining / 60)}:{String(remaining % 60).padStart(2, '0')}. This is not a confirmed booking or payment.</div>}
    <div className="reserve-bar"><div><strong>{selected.length} seat{selected.length === 1 ? '' : 's'}</strong><p>₹{total.toLocaleString('en-IN')}</p></div>
      <button className="button" disabled={!selected.length || busy || Boolean(hold)} onClick={reserve}>{busy ? 'Checking…' : unknown ? 'Retry same request' : 'Hold seats'}</button></div>
  </main>;
}

function App() {
  return <><Header /><Routes><Route path="/" element={<Home />} /><Route path="/movies/:id" element={<MovieDetail />} /><Route path="/shows/:showId/seats" element={<SeatPage />} /></Routes>
    <footer className="footer"><div className="shell">CineBook · An independent engineering project · Fictional films and cinemas</div></footer></>;
}

createRoot(document.getElementById('root')).render(<BrowserRouter><App /></BrowserRouter>);
