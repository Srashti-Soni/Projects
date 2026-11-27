import React, { useState } from 'react';

const BANKS = ['okaxis', 'ybl', 'oksbi', 'okicici', 'paytm', 'apl'];

const randomVPA = () => {
    const names = ['rahul.sharma', 'priya.patel', 'amit.kumar',
        'sneha.singh', 'rohan.gupta', 'neha.verma'];
    const bank = BANKS[Math.floor(Math.random() * BANKS.length)];
    const name = names[Math.floor(Math.random() * names.length)];
    return `${name}@${bank}`;
};

const TransactionForm = ({ onSubmit }) => {
    const [form, setForm] = useState({
        senderId: '',
        receiverId: '',
        amount: '',
        currency: 'INR',
        paymentType: 'UPI',
        location: 'DOMESTIC'
    });

    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        await onSubmit({ ...form, amount: parseFloat(form.amount) });
        setLoading(false);
        setForm({
            senderId: '',
            receiverId: '',
            amount: '',
            currency: 'INR',
            paymentType: 'UPI',
            location: 'DOMESTIC'
        });
    };

    const fillRandom = () => {
        const amounts = [499, 1200, 5000, 12000, 50000, 150000, 8500, 999];
        setForm({
            senderId: randomVPA(),
            receiverId: randomVPA(),
            amount: amounts[Math.floor(Math.random() * amounts.length)],
            currency: 'INR',
            paymentType: ['UPI', 'CARD', 'WALLET'][Math.floor(Math.random() * 3)],
            location: Math.random() > 0.7 ? 'INTERNATIONAL' : 'DOMESTIC'
        });
    };

    return (
        <div className="panel">
            <div className="panel-header">
                <span className="panel-title">
                    💸 New Transaction
                </span>
                <button
                    onClick={fillRandom}
                    style={{
                        fontSize: '12px',
                        padding: '4px 10px',
                        background: '#1e2030',
                        color: '#94a3b8',
                        border: '1px solid #2d3050',
                        borderRadius: '6px',
                        cursor: 'pointer'
                    }}
                >
                    Auto-fill
                </button>
            </div>

            <div className="panel-body">
                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label">Sender VPA</label>
                        <input
                            className="form-input"
                            name="senderId"
                            placeholder="rahul.sharma@okaxis"
                            value={form.senderId}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Receiver VPA</label>
                        <input
                            className="form-input"
                            name="receiverId"
                            placeholder="priya.patel@ybl"
                            value={form.receiverId}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Amount (INR)</label>
                        <div className="amount-wrap">
                            <span className="amount-prefix">₹</span>
                            <input
                                className="form-input amount-input"
                                name="amount"
                                type="number"
                                placeholder="0.00"
                                value={form.amount}
                                onChange={handleChange}
                                required
                                min="1"
                            />
                        </div>
                    </div>

                    <div className="form-row-2">
                        <div className="form-group">
                            <label className="form-label">Payment Type</label>
                            <select
                                className="form-select"
                                name="paymentType"
                                value={form.paymentType}
                                onChange={handleChange}
                            >
                                <option value="UPI">UPI</option>
                                <option value="CARD">Card</option>
                                <option value="WALLET">Wallet</option>
                            </select>
                        </div>

                        <div className="form-group">
                            <label className="form-label">Location</label>
                            <select
                                className="form-select"
                                name="location"
                                value={form.location}
                                onChange={handleChange}
                            >
                                <option value="DOMESTIC">Domestic</option>
                                <option value="INTERNATIONAL">International</option>
                            </select>
                        </div>
                    </div>

                    <button
                        className="submit-btn"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? 'Processing...' : '⚡ Send Transaction'}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default TransactionForm;