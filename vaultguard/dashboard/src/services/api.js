import axios from 'axios';

const BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
    baseURL: BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    }
});

// Naya transaction create karo
export const createTransaction = async (transaction) => {
    const response = await api.post('/transactions', transaction);
    return response.data;
};

// Saare transactions fetch karo
export const getAllTransactions = async () => {
    const response = await api.get('/transactions');
    return response.data;
};

// Sirf flagged transactions fetch karo
export const getFlaggedTransactions = async () => {
    const response = await api.get('/transactions/flagged');
    return response.data;
};