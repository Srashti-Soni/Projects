import React, { useState, useEffect } from 'react';
import TransactionForm from './TransactionForm';
import FraudAlerts from './FraudAlerts';
import TransactionList from './TransactionList';
import { connectWebSocket, disconnectWebSocket } from '../services/websocket';
import { createTransaction, getAllTransactions } from '../services/api';
import CodeScanner from './CodeScanner';
const Dashboard = () => {
    const [transactions, setTransactions] = useState([]);
    const [fraudAlerts, setFraudAlerts] = useState([]);
    const [connected, setConnected] = useState(false);
    const [time, setTime] = useState(new Date());
    const [stats, setStats] = useState({
        total: 0, approved: 0, flagged: 0, held: 0
    });

    useEffect(() => {
        loadTransactions();

        connectWebSocket(
            (alert) => {
                setFraudAlerts(prev => [alert, ...prev]);
                setConnected(true);
            },
            (transaction) => {
                setTransactions(prev => {
                    const exists = prev.find(
                        t => t.transactionId === transaction.transactionId
                    );
                    if (exists) {
                        return prev.map(t =>
                            t.transactionId === transaction.transactionId
                                ? transaction : t
                        );
                    }
                    return [transaction, ...prev];
                });
                setStats(prev => ({
                    total: prev.total + 1,
                    approved: transaction.status === 'APPROVED'
                        ? prev.approved + 1 : prev.approved,
                    flagged: transaction.status === 'FLAGGED'
                        ? prev.flagged + 1 : prev.flagged,
                    held: transaction.status === 'HELD'
                        ? prev.held + 1 : prev.held
                }));
                setConnected(true);
            }
        );

        const timer = setInterval(() => setTime(new Date()), 1000);
        return () => {
            disconnectWebSocket();
            clearInterval(timer);
        };
    }, []);

    const loadTransactions = async () => {
        try {
            const data = await getAllTransactions();
            setTransactions(data);
        } catch (error) {
            console.error('Error:', error);
        }
    };

    const handleSubmit = async (formData) => {
        try {
            await createTransaction(formData);
        } catch (error) {
            console.error('Error:', error);
        }
    };

    return (
        <div className="dashboard">
            <div className="topbar">
                <div className="topbar-left">
                    <div className="topbar-logo">🛡️</div>
                    <div>
                        <div className="topbar-title">VaultGuard</div>
                        <div className="topbar-subtitle">
                            FinTech Fraud Detection Engine
                        </div>
                    </div>
                </div>
                <div className="topbar-right">
                    <div className={`live-badge ${connected ? 'connected' : 'disconnected'}`}>
                        <div className="live-dot" />
                        {connected ? 'Live Monitoring' : 'Connecting...'}
                    </div>
                    <div className="time-display">
                        {time.toLocaleTimeString('en-IN')}
                    </div>
                </div>
            </div>

            <div className="main-content">
                <div className="stats-grid">
                    <div className="stat-card">
                        <div className="stat-top">
                            <div className="stat-icon total">📊</div>
                        </div>
                        <div className="stat-value">{stats.total}</div>
                        <div className="stat-label">Total Transactions</div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-top">
                            <div className="stat-icon approved">✅</div>
                        </div>
                        <div className="stat-value"
                            style={{ color: '#4ade80' }}>
                            {stats.approved}
                        </div>
                        <div className="stat-label">Approved</div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-top">
                            <div className="stat-icon flagged">⚠️</div>
                        </div>
                        <div className="stat-value"
                            style={{ color: '#fb923c' }}>
                            {stats.flagged}
                        </div>
                        <div className="stat-label">Flagged</div>
                    </div>
                    <div className="stat-card">
                        <div className="stat-top">
                            <div className="stat-icon held">🚨</div>
                        </div>
                        <div className="stat-value"
                            style={{ color: '#f87171' }}>
                            {stats.held}
                        </div>
                        <div className="stat-label">Held for Review</div>
                    </div>
                </div>

                <div className="content-grid">
                    <div>
                        <TransactionForm onSubmit={handleSubmit} />
                        <div style={{ marginTop: '20px' }}>
                            <FraudAlerts alerts={fraudAlerts} />
                        </div>
                    </div>

                    <TransactionList transactions={transactions} />
                </div>
                 <div style={{ marginTop: '20px' }}>
                        <CodeScanner />
                    </div>
            </div>

        </div>
    );
};

export default Dashboard;