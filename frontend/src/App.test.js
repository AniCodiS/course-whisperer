import {render, screen} from '@testing-library/react';
import App from './App';

test('shows the login page first', () => {
    render(<App/>);
    expect(screen.getByRole('button', {name: 'Login'})).toBeInTheDocument();
});
