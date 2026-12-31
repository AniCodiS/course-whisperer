import React, {useEffect, useState} from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, {errorMessage, saveLogin} from '../api';
import {isStrongPassword, PASSWORD_RULES} from '../password';
import '../styles/Auth.css';

const SignUp = () => {
    const [formData, setFormData] = useState({
        firstName: '',
        lastName: '',
        email: '',
        year: '',
        faculty: '',
        username: '',
        password: '',
        confirmPassword: ''
    });
    const [error, setError] = useState('');
    const navigate = useNavigate();

    useEffect(() => {
        // Reset the error when form data changes
        setError('');
    }, [formData]);

    const handleInputChange = event => {
        const { name, value } = event.target;
        setFormData({ ...formData, [name]: value });
    };

    const validatePassword = () => {
        if (!isStrongPassword(formData.password)) {
            setError(PASSWORD_RULES);
            return false;
        }
        if (formData.password !== formData.confirmPassword) {
            setError('The passwords do not match.');
            return false;
        }
        return true;
    };

    const handleSubmit = async event => {
        event.preventDefault();
        if (!validatePassword()) {
            return;
        }
        const {username, password, email, firstName, lastName, year, faculty} = formData;
        try {
            await api.post('/user/create', {email, username, password});
            const login = await api.post('/user/login', {username, password});
            saveLogin(login.data);
            await api.post('/personal-information/me', {firstName, lastName, year: year || null, faculty});
            navigate('/homepage');
        } catch (error) {
            setError(errorMessage(error));
        }
    };

    return (
        <div className="auth-container">
            <h2>Sign Up</h2>
            <form className="auth-form" onSubmit={handleSubmit}>
                <label htmlFor="firstName">First Name:</label>
                <input
                    type="text"
                    id="firstName"
                    required
                    name="firstName"
                    value={formData.firstName}
                    onChange={handleInputChange}
                />
                <label htmlFor="lastName">Last Name:</label>
                <input
                    type="text"
                    id="lastName"
                    required
                    name="lastName"
                    value={formData.lastName}
                    onChange={handleInputChange}
                />
                <label htmlFor="email">Email:</label>
                <input
                    type="email"
                    id="email"
                    required
                    name="email"
                    value={formData.email}
                    onChange={handleInputChange}
                />
                <label htmlFor="year">Year:</label>
                <input
                    type="number"
                    id="year"
                    name="year"
                    value={formData.year}
                    onChange={handleInputChange}
                />
                <label htmlFor="faculty">Faculty:</label>
                <input
                    type="text"
                    id="faculty"
                    name="faculty"
                    value={formData.faculty}
                    onChange={handleInputChange}
                />
                <label htmlFor="username">Username:</label>
                <input
                    type="text"
                    id="username"
                    required
                    name="username"
                    value={formData.username}
                    onChange={handleInputChange}
                />
                <label htmlFor="password">Enter Password:</label>
                <input
                    type="password"
                    id="password"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                />
                <label htmlFor="confirmPassword">Confirm Password:</label>
                <input
                    type="password"
                    id="confirmPassword"
                    name="confirmPassword"
                    value={formData.confirmPassword}
                    onChange={handleInputChange}
                />
                {error && <p className="error">{error}</p>}
                <button type="submit">Sign Up</button>
            </form>
            <div className="auth-footer">
                <Link to="/">Back to Login</Link>
            </div>
        </div>
    );
};

export default SignUp;
