import React, { useState } from 'react';
import axios from 'axios';

export default function OrderForm({ onViewDashboard }) {
  const [customerName, setCustomerName] = useState('');
  const [foodItem, setFoodItem] = useState('');
  const [amount, setAmount] = useState('');
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState({ type: '', text: '' });

  const validateForm = () => {
    const newErrors = {};
    
    if (!customerName.trim()) {
      newErrors.customerName = 'Customer Name is required.';
    } else if (customerName.trim().length < 2) {
      newErrors.customerName = 'Customer Name must be at least 2 characters.';
    }

    if (!foodItem.trim()) {
      newErrors.foodItem = 'Food Item is required.';
    } else if (foodItem.trim().length < 2) {
      newErrors.foodItem = 'Food Item name must be at least 2 characters.';
    }

    const amountNum = parseFloat(amount);
    if (!amount) {
      newErrors.amount = 'Amount is required.';
    } else if (isNaN(amountNum) || amountNum <= 0) {
      newErrors.amount = 'Amount must be a positive number greater than 0.';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ type: '', text: '' });

    if (!validateForm()) {
      return;
    }

    setLoading(true);

    try {
      // POST request to Order Service (port 8081)
      const response = await axios.post('http://localhost:8081/api/orders', {
        customerName: customerName.trim(),
        item: foodItem.trim(),
        amount: parseFloat(amount)
      });

      setMessage({
        type: 'success',
        text: `Order successfully placed! ID: ${response.data.id}`
      });

      // Clear form inputs
      setCustomerName('');
      setFoodItem('');
      setAmount('');
      setErrors({});

      // Auto redirect to dashboard after 1.5 seconds
      setTimeout(() => {
        onViewDashboard();
      }, 1500);

    } catch (error) {
      console.error('Error placing order:', error);
      setMessage({
        type: 'error',
        text: error.response?.data?.message || 'Failed to place order. Ensure the Order Service is running.'
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="view-container">
      <div className="form-layout">
        <div className="panel-card">
          <h2 style={{ marginBottom: '1.5rem', fontSize: '1.75rem', fontWeight: 700 }}>
            Place a New Food Order
          </h2>

          {message.text && (
            <div className={`alert alert-${message.type}`}>
              <span>{message.type === 'success' ? '✨' : '⚠️'}</span>
              <span>{message.text}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} noValidate>
            {/* Customer Name Input */}
            <div className="form-group">
              <label className="form-label" htmlFor="customerName">
                Customer Name
              </label>
              <input
                id="customerName"
                className="form-input"
                type="text"
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                placeholder="e.g. John Doe"
                disabled={loading}
              />
              {errors.customerName && (
                <span style={{ color: 'var(--color-cancelled)', fontSize: '0.85rem', marginTop: '0.25rem' }}>
                  {errors.customerName}
                </span>
              )}
            </div>

            {/* Food Item Input */}
            <div className="form-group">
              <label className="form-label" htmlFor="foodItem">
                Food Item
              </label>
              <input
                id="foodItem"
                className="form-input"
                type="text"
                value={foodItem}
                onChange={(e) => setFoodItem(e.target.value)}
                placeholder="e.g. Cheese Pizza"
                disabled={loading}
              />
              {errors.foodItem && (
                <span style={{ color: 'var(--color-cancelled)', fontSize: '0.85rem', marginTop: '0.25rem' }}>
                  {errors.foodItem}
                </span>
              )}
            </div>

            {/* Amount Input */}
            <div className="form-group">
              <label className="form-label" htmlFor="amount">
                Amount (₹)
              </label>
              <input
                id="amount"
                className="form-input"
                type="number"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                placeholder="e.g. 500"
                disabled={loading}
                min="1"
                step="0.01"
              />
              {errors.amount && (
                <span style={{ color: 'var(--color-cancelled)', fontSize: '0.85rem', marginTop: '0.25rem' }}>
                  {errors.amount}
                </span>
              )}
            </div>

            {/* Submit Button */}
            <button className="submit-btn" type="submit" disabled={loading} style={{ marginTop: '1.5rem' }}>
              {loading ? (
                <>
                  <div className="spinner"></div>
                  Placing Order...
                </>
              ) : (
                <>Place Order</>
              )}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
