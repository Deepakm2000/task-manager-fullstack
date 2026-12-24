import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import Navbar from '../components/Navbar';
import { useAuth } from '../context/AuthContext';

export default function ProjectsPage() {
  const { isAdmin } = useAuth();
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');

  useEffect(() => {
    api.get('/projects')
      .then((res) => setProjects(res.data))
      .catch(() => setError('Could not load projects'))
      .finally(() => setLoading(false));
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const { data } = await api.post('/projects', { name, description });
      setProjects((prev) => [...prev, data]);
      setName('');
      setDescription('');
    } catch (err) {
      const fieldErrors = err.response?.data?.errors;
      setError(fieldErrors ? Object.values(fieldErrors).join(', ')
                           : err.response?.data?.message ?? 'Could not create project');
    }
  };

  return (
    <>
      <Navbar />
      <main className="container">
        <h2>Projects</h2>

        {isAdmin && (
          <form className="card inline-form" onSubmit={handleCreate}>
            <input placeholder="Project name" value={name}
                   onChange={(e) => setName(e.target.value)} required />
            <input placeholder="Description (optional)" value={description}
                   onChange={(e) => setDescription(e.target.value)} />
            <button type="submit">Add project</button>
          </form>
        )}

        {error && <p className="error">{error}</p>}
        {loading && <p className="muted">Loading...</p>}
        {!loading && projects.length === 0 && (
          <p className="muted">No projects yet{isAdmin ? ' - create one above.' : '.'}</p>
        )}

        <div className="grid">
          {projects.map((p) => (
            <Link key={p.id} to={`/projects/${p.id}`} className="card project-card">
              <h3>{p.name}</h3>
              <p className="muted">{p.description || 'No description'}</p>
            </Link>
          ))}
        </div>
      </main>
    </>
  );
}