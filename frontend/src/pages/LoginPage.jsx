/* [Demo 3]
This page provides the user login and account registration forms, storing the active user session once authenticated.
*/
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axiosClient from '../api/axiosClient';

export default function LoginPage() {
    const [isRegister, setIsRegister] = useState(false);
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        try {
            const endpoint = isRegister ? '/users/register' : 'users/login';
            const payload = isRegister ? { name, email, password } : { email, password};
            const response = await axiosClient.post(endpoint, payload);

            localStorage.setItem('plantryUser', JSON.stringify(response.data));
            navigate('/meals');
        } catch (err) {
            setError(err.response?.data?.message || 'Authentication failed. Verify your credentials')
        }
    };
    return(
        <div>
            <h2>{isRegister ? 'create a Plantry account' : 'sign into Plantry'}</h2>
            {error && <p>{error}</p>}
            <form onSubmit={handleSubmit}>
                {isRegister && (
                    <div>
                        <input
                            type="text"
                            placeholder="Fullname"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            required
                        />
                    </div>
                )}
                <div>
                    <input
                        type="email"
                        placeholder="Email Address"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        required
                    />
                </div>
                <div>
                    <input
                    type="password"
                    placeholder="Password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                    />
                </div>
                <button type="submit">
                    {isRegister ? 'Register' : 'Login'}
                </button>

            </form>
            <p>
                {isRegister ? 'already have an account?' : "don't have an account? "}
                <button
                    type="button"
                    onClick={()=>{
                        setIsRegister(!isRegister);
                        setError('');
                    }}>
                    {isRegister ? 'Login here' : 'Register here'}
                </button>
            </p>
        </div>
    );
}