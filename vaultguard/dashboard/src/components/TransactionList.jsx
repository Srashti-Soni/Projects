import React from 'react';

const TransactionList = ({ transactions }) => {

    const getRiskClass = (score) => {
        if (!score) return '';
        if (score >= 0.8) return 'risk-high';
        if (score >= 0.5) return 'risk-medium';
        return 'risk-low';
    };

    return (
        <div className="panel full-panel">
            <div className="panel-header">
                <span className="panel-title">
                    📋 Transaction Feed
                </span>
                <span className="panel-badge">
                    {transactions.length} total
                </span>
            </div>

            {transactions.length === 0 ? (
                <div className="empty-state" style={{ padding: '40px' }}>
                    <div className="empty-state-icon">💳</div>
                    <p>No transactions yet</p>
                </div>
            ) : (
                <div style={{ overflowX: 'auto', maxHeight: '460px', overflowY: 'auto' }}>
                    <table className="tx-table">
                        <thead>
                            <tr>
                                <th>Sender VPA</th>
                                <th>Receiver VPA</th>
                                <th>Amount</th>
                                <th>Type</th>
                                <th>Location</th>
                                <th>Status</th>
                                <th>Risk Score</th>
                            </tr>
                        </thead>
                        <tbody>
                            {transactions.map((tx, index) => (
                                <tr key={index}>
                                    <td>
                                        <div className="vpa-text">{tx.senderId}</div>
                                    </td>
                                    <td>
                                        <div className="vpa-text">{tx.receiverId}</div>
                                    </td>
                                    <td>
                                        <div className="amount-text">
                                            ₹{tx.amount?.toLocaleString('en-IN')}
                                        </div>
                                    </td>
                                    <td>
                                        <span className="type-chip">{tx.paymentType}</span>
                                    </td>
                                    <td>{tx.location}</td>
                                    <td>
                                        <span className={`status-pill ${tx.status}`}>
                                            {tx.status || 'PENDING'}
                                        </span>
                                    </td>
                                    <td>
                                        <span className={`risk-score ${getRiskClass(tx.fraudScore)}`}>
                                            {tx.fraudScore
                                                ? `${(tx.fraudScore * 100).toFixed(0)}%`
                                                : '—'}
                                        </span>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};

export default TransactionList;