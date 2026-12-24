import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import api from '../api/client';
import Navbar from '../components/Navbar';
import TaskCard from '../components/TaskCard';
import { useAuth } from '../context/AuthContext';

const COLUMNS = [
  { key: 'TODO', label: 'To do' },
  { key: 'IN_PROGRESS', label: 'In progress' },
  { key: 'DONE', label: 'Done' },
];

const emptyForm = { title: '', description: '', dueDate: '', assigneeId: '' };

function getErrorMessage(err, fallback) {
  const fieldErrors = err.response?.data?.errors;
  if (fieldErrors) return Object.values(fieldErrors).join(', ');
  return err.response?.data?.message ?? fallback;
}

export default function TaskBoardPage() {
  const { id } = useParams();                 // project id from the URL
  const { isAdmin } = useAuth();
  const [project, setProject] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Load project, its tasks and the user list in parallel
  useEffect(() => {
    Promise.all([
      api.get(`/projects/${id}`),
      api.get(`/projects/${id}/tasks`, { params: { size: 100 } }),
      api.get('/users'),
    ])
      .then(([projectRes, tasksRes, usersRes]) => {
        setProject(projectRes.data);
        setTasks(tasksRes.data.content);       // PageResponse -> content array
        setUsers(usersRes.data);
      })
      .catch((err) => setError(err.response?.status === 404
        ? 'Project not found' : 'Could not load the board'))
      .finally(() => setLoading(false));
  }, [id]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = {
        title: form.title,
        description: form.description || null,
        dueDate: form.dueDate || null,
        assigneeId: form.assigneeId ? Number(form.assigneeId) : null,
      };
      const { data } = await api.post(`/projects/${id}/tasks`, payload);
      setTasks((prev) => [data, ...prev]);
      setForm(emptyForm);
    } catch (err) {
      setError(getErrorMessage(err, 'Could not create task'));
    }
  };

  const handleStatusChange = async (task, status) => {
    try {
      const { data } = await api.patch(`/tasks/${task.id}/status`, null, { params: { status } });
      setTasks((prev) => prev.map((t) => (t.id === data.id ? data : t)));
    } catch (err) {
      setError(getErrorMessage(err, 'Could not update status'));
    }
  };

  const handleDelete = async (task) => {
    if (!window.confirm(`Delete "${task.title}"?`)) return;
    try {
      await api.delete(`/tasks/${task.id}`);
      setTasks((prev) => prev.filter((t) => t.id !== task.id));
    } catch (err) {
      setError(getErrorMessage(err, 'Could not delete task'));
    }
  };

  const today = new Date().toISOString().split('T')[0];

  return (
    <>
      <Navbar />
      <main className="container">
        <Link to="/projects" className="back-link">← All projects</Link>

        {loading && <p className="muted">Loading...</p>}

        {project && (
          <>
            <h2>{project.name}</h2>
            {project.description && <p className="muted">{project.description}</p>}

            <form className="card task-form" onSubmit={handleCreate}>
              <input name="title" placeholder="Task title" value={form.title}
                     onChange={handleChange} required />
              <input name="description" placeholder="Description" value={form.description}
                     onChange={handleChange} />
              <input name="dueDate" type="date" min={today} value={form.dueDate}
                     onChange={handleChange} />
              <select name="assigneeId" value={form.assigneeId} onChange={handleChange}>
                <option value="">Unassigned</option>
                {users.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
              </select>
              <button type="submit">Add task</button>
            </form>
          </>
        )}

        {error && <p className="error">{error}</p>}

        {project && (
          <div className="board">
            {COLUMNS.map((col) => {
              const columnTasks = tasks.filter((t) => t.status === col.key);
              return (
                <section key={col.key} className="column">
                  <h3>{col.label} <span className="count">{columnTasks.length}</span></h3>
                  {columnTasks.length === 0 && <p className="muted small">No tasks</p>}
                  {columnTasks.map((task) => (
                    <TaskCard key={task.id} task={task}
                              onStatusChange={handleStatusChange}
                              onDelete={handleDelete}
                              canDelete={isAdmin} />
                  ))}
                </section>
              );
            })}
          </div>
        )}
      </main>
    </>
  );
}