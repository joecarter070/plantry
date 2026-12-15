/* [Demo 3]
This is the top navigation bar component using React Router links to switch between Meals, Planner, Grocery List, and Login/Logout.
*/
import { useState, useEffect, useCallback } from 'react';
import { Link, useNavigate, useLocation} from 'react-router-dom';
import axiosClient from '../api/axiosClient';

export default function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();
    const [user, setUser] = useState(null);
    
    const handleLogout = useCallback(async () => {
        try {
            await axiosClient.post('/users/logout');
        } catch {
        } finally {
            localStorage.removeItem('plantryUser');
            setUser(null);
            navigate('/login');
        }
    }, [navigate]);

    useEffect(() => {
        const storedUser = localStorage.getItem('plantryUser');
        if (!storedUser) {
            setUser(null);
            return;
        }

        const parsedUser = JSON.parse(storedUser);
        if (parsedUser.expiresAt && Date.now() >= parsedUser.expiresAt) {
            handleLogout();
            return;
        }

        setUser(parsedUser);

        if (parsedUser.expiresAt) {
            const remainingMs = parsedUser.expiresAt - Date.now();
            const timer = setTimeout(() => {
                handleLogout();
            }, remainingMs);
            return () => clearTimeout(timer);
        }
    }, [location, handleLogout]);

    return(
        <nav style={{
      display: 'flex',
      justifyContent: 'space-between',
      alignItems: 'center',
      padding: '0.75rem 1.5rem',
      backgroundColor: '#1f2937',
      color: '#ffffff'
        }}>
            <div style={{ display: 'flex', gap: '1.25rem', alignItems: 'center'}}>
                <strong>Plantry</strong>
                <Link to="/meals">Meals</Link>
                <Link to="/planner">Planner</Link>
                <Link to="/grocery-list">Grocery List</Link>


            </div>
            <div>
                {user ? (
                    <>
                        <span>Hi, {user.name}</span>
                        <button onClick={handleLogout} >
                            Logout
                        </button>
                    </>
                ) : (
                    <Link to="/login">Login/Register</Link>
                )}
            </div>
        </nav>     



    );
}