import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, {errorMessage, saveLogin} from '../api';
import '../styles/Auth.css';

const Login = () => {
    const [formData, setFormData] = useState({
        username: '',
        password: ''
    });
    const [error, setError] = useState('');
    const navigate = useNavigate();

    const handleInputChange = event => {
        const { name, value } = event.target;
        setFormData({ ...formData, [name]: value });
    };

    const handleSubmit = async event => {
        event.preventDefault();
        setError('');
        try {
            const response = await api.post('/user/login', formData);
            saveLogin(response.data);
            navigate('/homepage');
        } catch (error) {
            setError(errorMessage(error));
        }
    };

    return (
        <div className="auth-container">
            <h2>Login</h2>
            <form className="auth-form" onSubmit={handleSubmit}>
                <label htmlFor="username">Username:</label>
                <input
                    type="text"
                    id="username"
                    name="username"
                    value={formData.username}
                    onChange={handleInputChange}
                />
                <label htmlFor="password">Password:</label>
                <input
                    type="password"
                    id="password"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                />
                {error && <p className="error">{error}</p>}
                <button type="submit">Login</button>
            </form>
            <div className="auth-footer">
                <Link to="/signup">Sign Up</Link>
            </div>
        </div>
    );
};

export default Login;
