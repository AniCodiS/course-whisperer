// The same rules as in UserService.java
export const PASSWORD_RULES = 'The password needs at least 8 characters with an uppercase letter, ' +
    'a lowercase letter, a digit and a special character.';

export const isStrongPassword = (password) =>
    password.length >= 8 &&
    /[A-Z]/.test(password) &&
    /[a-z]/.test(password) &&
    /[0-9]/.test(password) &&
    /[^A-Za-z0-9\s]/.test(password);
