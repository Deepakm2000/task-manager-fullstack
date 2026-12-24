import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <Link to="/projects" className="brand">Task Manager</Link>
      <div className="navbar-right">
        <span>{user?.name} <span className="badge">{user?.role}</span></span>
        <button className="btn-secondary" onClick={handleLogout}>Logout</button>
      </div>
    </header>
  );
}