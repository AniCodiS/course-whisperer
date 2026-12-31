import React from 'react';
import {Navigate, Outlet} from 'react-router-dom';
import {isLoggedIn} from '../api';

/** Shows the page only after login. The server checks the token again on every request. */
const PrivateRoutes = () => isLoggedIn() ? <Outlet/> : <Navigate to="/" replace/>;

export default PrivateRoutes;
