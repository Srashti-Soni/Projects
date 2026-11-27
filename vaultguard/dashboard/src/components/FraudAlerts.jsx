import React from 'react';

const FraudAlerts = ({ alerts }) => {
    return (
        <div className="panel">
            <div className="panel-header">
                <span className="panel-title">
                    🚨 Live Fraud Alerts
                </span>
                <span className="panel-badge">
                    {alerts.length} alerts
                </span>
            </div>

            <div className="panel-body">
                {alerts.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-state-icon">🛡️</div>
                        <p>No fraud detected</p>
                        <p style={{ marginTop: '4px', fontSize: '12px' }}>
                            System is actively monitoring
                        </p>
                    </div>
                ) : (
                    <div className="alerts-scroll">
                        {alerts.map((alert, index) => (
                            <div
                                key={index}
                                className={`alert-card ${alert.status}`}
                            >
                                <div className="alert-top">
                                    <span className={`alert-status-chip ${alert.status}`}>
                                        {alert.status === 'HELD' ? '🚨' : '⚠️'} {alert.status}
                                    </span>
                                    <div className="risk-meter">
                                        <div className="risk-bar-bg">
                                            <div
                                                className="risk-bar-fill"
                                                style={{
                                                    width: `${(alert.fraudScore * 100).toFixed(0)}%`
                                                }}
                                            />
                                        </div>
                                        <span className="risk-pct">
                                            {(alert.fraudScore * 100).toFixed(0)}%
                                        </span>
                                    </div>
                                </div>

                                <div className="alert-vpa">
                                    <span>{alert.senderId}</span>
                                    {' → '}
                                    <span>{alert.receiverId}</span>
                                </div>

                                <div className="alert-amount">
                                    ₹{alert.amount?.toLocaleString('en-IN')}
                                    <span style={{
                                        fontSize: '12px',
                                        color: '#64748b',
                                        marginLeft: '8px',
                                        fontWeight: 400
                                    }}>
                                        via {alert.paymentType}
                                    </span>
                                </div>

                                <div className="alert-reason">
                                    {alert.fraudReason}
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
};

export default FraudAlerts;