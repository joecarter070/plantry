/* [Demo 3]
This is the top navigation bar component using React Router links to switch between Meals, Planner, Grocery List, and Login/Logout.
*/
import { useState, useEffect } from 'react';
import { Link, useNavigate, useLocation} from 'react-router-dom';

export default function Navbar() {
    const navigate = useNavigate();
    const location = useLocation();
    const [user, setUser] = useState(null);
    useEffect(() => {
        const storedUser = localStorage.getItem('plantryUser');
        setUser(storedUser ? JSON.parse(storedUser) : null);
    }, [location]);

    const handleLogout = () => {
        localStorage.removeItem('plantryUser');
        setUser(null);
        navigate('/login')
    };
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