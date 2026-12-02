import axios from 'axios';


export const getAuthToken = () => {
    return window.localStorage.getItem('auth_token');
};

export const setAuthHeader = (token) => {
    if (token !== null && token !== undefined) {
      window.localStorage.setItem("auth_token", token);
    } else {
      window.localStorage.removeItem("auth_token");
    }
};

export const getAuthUser = () => {
    const username = window.localStorage.getItem('auth_username');
    const role = window.localStorage.getItem('auth_role');
    if (!username) return null;
    return { username, role: role || 'USER' };
};

export const setAuthUser = (user) => {
    if (user) {
      window.localStorage.setItem("auth_username", user.username);
      window.localStorage.setItem("auth_role", user.role || "USER");
    } else {
      window.localStorage.removeItem("auth_username");
      window.localStorage.removeItem("auth_role");
    }
};

export const logout = () => {
    setAuthHeader(null);
    setAuthUser(null);
};

axios.defaults.baseURL = 'http://localhost:8000';
axios.defaults.headers.post['Content-Type'] = 'application/json';

export const request = (method, url, data) => {

    let headers = {};
    if (getAuthToken() !== null && getAuthToken() !== "null") {
        headers = {'Authorization': `Bearer ${getAuthToken()}`};
    }

    return axios({
        method: method,
        url: url,
        headers: headers,
        data: data});
};
