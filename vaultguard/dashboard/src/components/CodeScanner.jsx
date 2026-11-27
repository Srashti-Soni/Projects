import React, { useState } from 'react';
import axios from 'axios';

const CodeScanner = () => {
    const [code, setCode] = useState('');
    const [developerId, setDeveloperId] = useState('');
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);

    const scanCode = async () => {
        if (!code.trim() || !developerId.trim()) return;
        setLoading(true);
        try {
            const response = await axios.post(
                'http://localhost:8082/api/aegis/scan',
                { developerId, code, context: 'manual scan' }
            );
            setResult(response.data);
        } catch (error) {
            console.error('Scan error:', error);
        }
        setLoading(false);
    };

    const getResultEmoji = (res) => {
        if (res === 'BLOCKED') return '🚨';
        if (res === 'SENSITIVE') return '⚠️';
        return '✅';
    };

    const fillSensitiveExample = () => {
        setDeveloperId('dev001');
        setCode(`spring.datasource.url=jdbc:mysql://prod-db.company.com:3306/customers
spring.datasource.password=ProdDB@Secret123
AWS_ACCESS_KEY_ID=AKIAIOSFODNN7EXAMPLE
api_key=sk-abc123xyz789def456ghi`);
    };

    const fillSafeExample = () => {
        setDeveloperId('dev002');
        setCode(`public int calculateSum(int a, int b) {
    return a + b;
}

public String formatName(String first, String last) {
    return first + " " + last;
}`);
    };

    return (
        <div className="panel" style={{ marginBottom: '20px' }}>
            <div className="panel-header">
                <span className="panel-title">
                    🛡️ Aegis — Code Privacy Scanner
                </span>
                <div style={{ display: 'flex', gap: '8px' }}>
                    <button onClick={fillSafeExample} style={{
                        fontSize: '11px', padding: '4px 10px',
                        background: '#052e16', color: '#4ade80',
                        border: '1px solid #166534', borderRadius: '6px',
                        cursor: 'pointer'
                    }}>
                        Safe Example
                    </button>
                    <button onClick={fillSensitiveExample} style={{
                        fontSize: '11px', padding: '4px 10px',
                        background: '#1c0a0a', color: '#f87171',
                        border: '1px solid #7f1d1d', borderRadius: '6px',
                        cursor: 'pointer'
                    }}>
                        Sensitive Example
                    </button>
                </div>
            </div>

            <div className="panel-body">
                <div className="form-group">
                    <label className="form-label">Developer ID</label>
                    <input
                        className="form-input"
                        placeholder="dev001"
                        value={developerId}
                        onChange={(e) => setDeveloperId(e.target.value)}
                    />
                </div>

                <div className="form-group">
                    <label className="form-label">
                        Paste code to scan before sending to AI
                    </label>
                    <textarea
                        className="form-input"
                        placeholder="Paste your code here..."
                        value={code}
                        onChange={(e) => setCode(e.target.value)}
                        style={{
                            minHeight: '160px',
                            resize: 'vertical',
                            fontFamily: 'monospace',
                            fontSize: '12px',
                            lineHeight: '1.6'
                        }}
                    />
                </div>

                <button
                    className="submit-btn"
                    onClick={scanCode}
                    disabled={loading}
                >
                    {loading ? 'Scanning...' : '🔍 Scan Code'}
                </button>

                {result && (
                    <div style={{
                        marginTop: '16px',
                        background: '#070809',
                        borderRadius: '10px',
                        padding: '16px',
                        border: `1px solid ${
                            result.result === 'BLOCKED' ? '#7f1d1d' :
                            result.result === 'SENSITIVE' ? '#7c2d12' : '#166534'
                        }`
                    }}>
                        <div style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            marginBottom: '12px'
                        }}>
                            <span style={{
                                fontSize: '15px',
                                fontWeight: '600',
                                color: result.result === 'BLOCKED' ? '#f87171' :
                                       result.result === 'SENSITIVE' ? '#fb923c' : '#4ade80'
                            }}>
                                {getResultEmoji(result.result)} {result.result}
                            </span>
                            <span style={{ fontSize: '12px', color: '#64748b' }}>
                                Risk: {(result.riskScore * 100).toFixed(0)}%
                            </span>
                        </div>

                        <p style={{
                            fontSize: '13px',
                            color: '#94a3b8',
                            marginBottom: '12px'
                        }}>
                            {result.action}
                        </p>

                        {result.detectedPatterns?.length > 0 && (
                            <div style={{ marginBottom: '12px' }}>
                                <p style={{
                                    fontSize: '11px',
                                    color: '#475569',
                                    marginBottom: '6px',
                                    textTransform: 'uppercase',
                                    letterSpacing: '0.05em'
                                }}>
                                    Detected Issues
                                </p>
                                <div style={{
                                    display: 'flex',
                                    flexWrap: 'wrap',
                                    gap: '6px'
                                }}>
                                    {result.detectedPatterns.map((p, i) => (
                                        <span key={i} style={{
                                            fontSize: '11px',
                                            padding: '3px 8px',
                                            background: '#1c0a0a',
                                            color: '#f87171',
                                            borderRadius: '6px'
                                        }}>
                                            {p}
                                        </span>
                                    ))}
                                </div>
                            </div>
                        )}

                        <div>
                            <p style={{
                                fontSize: '11px',
                                color: '#475569',
                                marginBottom: '6px',
                                textTransform: 'uppercase',
                                letterSpacing: '0.05em'
                            }}>
                                ✅ Safe version — copy this to use with AI
                            </p>
                            <div style={{ position: 'relative' }}>
                                <pre style={{
                                    fontSize: '12px',
                                    color: '#4ade80',
                                    background: '#052e16',
                                    padding: '12px',
                                    borderRadius: '8px',
                                    overflow: 'auto',
                                    maxHeight: '200px',
                                    whiteSpace: 'pre-wrap',
                                    fontFamily: 'monospace'
                                }}>
                                    {result.redactedCode}
                                </pre>
                                <button
                                    onClick={() => navigator.clipboard
                                        .writeText(result.redactedCode)}
                                    style={{
                                        position: 'absolute',
                                        top: '8px',
                                        right: '8px',
                                        fontSize: '11px',
                                        padding: '4px 10px',
                                        background: '#1e2030',
                                        color: '#94a3b8',
                                        border: '1px solid #2d3050',
                                        borderRadius: '6px',
                                        cursor: 'pointer'
                                    }}
                                >
                                    Copy
                                </button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
};

export default CodeScanner;