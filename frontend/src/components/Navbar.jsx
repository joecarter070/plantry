import { useEffect, useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import axiosClient from '../api/axiosClient';

/** Provides navigation and synchronizes logout with the server-side session. */
export default function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();
    const [user, setUser] = useState(null);
    const [error, setError] = useState('');
    const [processing, setProcessing] = useState(false);

    // Local storage is for displaying user details only, not backend authorization.
    useEffect(() => {
        try {
            const stored = localStorage.getItem('plantryUser');
            setUser(stored ? JSON.parse(stored) : null);
        } catch {
            setUser(null);
        }
    }, [location]);

    /** Invalidates the server session before clearing the local login state. */
    async function handleLogout() {
        if (processing) return;
        setProcessing(true);
        setError('');
        try {
            await axiosClient.post('/users/logout');
            localStorage.removeItem('plantryUser');
            setUser(null);
            navigate('/login');
        } catch {
            setError('Unable to log out. Please try again.');
        } finally {
            setProcessing(false);
        }
    }

    const linkStyle = { color: '#ffffff' };
    return (
        <nav style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: '1rem', padding: '0.75rem 1.5rem', backgroundColor: '#1f2937', color: '#ffffff' }}>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '1.25rem', alignItems: 'center' }}>
                <strong>Plantry</strong>
                <Link style={linkStyle} to="/meals">Meals</Link>
                <Link style={linkStyle} to="/planner">Planner</Link>
                <Link style={linkStyle} to="/grocery-list">Grocery List</Link>
                {/* Demo 4: pantry inventory navigation. */}
                <Link style={linkStyle} to="/pantry">My Pantry</Link>
            </div>
            <div>
                {user ? <><span>Hi, {user.name}</span>{' '}<button disabled={processing} onClick={handleLogout}>Logout</button></> : <Link style={linkStyle} to="/login">Login/Register</Link>}
                {error && <p role="alert">{error}</p>}
            </div>
        </nav>
    );
}
