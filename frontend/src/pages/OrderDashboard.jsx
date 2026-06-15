import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';

export default function OrderDashboard() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [countdown, setCountdown] = useState(2);
  
  const pollTimerRef = useRef(null);
  const countdownTimerRef = useRef(null);

  const fetchOrders = async (showLoading = false) => {
    if (showLoading) setLoading(true);
    try {
      // Connect to Order Service on port 8081
      const response = await axios.get('http://localhost:8081/api/orders');
      
      // Sort orders by timestamp descending if present, otherwise keep original sorting
      const sortedOrders = Array.isArray(response.data)
        ? response.data.sort((a, b) => new Date(b.createdAt || 0) - new Date(a.createdAt || 0))
        : [];
      
      setOrders(sortedOrders);
      setCountdown(2); // Reset countdown on successful load
      setError('');
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError('Failed to fetch orders. Ensure the Order Service is running.');
    } finally {
      if (showLoading) setLoading(false);
    }
  };

  useEffect(() => {
    // Initial fetch on component load
    fetchOrders(true);

    // Auto-refresh every 2 seconds (2000ms)
    pollTimerRef.current = setInterval(() => {
      fetchOrders(false);
    }, 2000);

    // Countdown indicator ticks down every 1 second
    countdownTimerRef.current = setInterval(() => {
      setCountdown((prev) => (prev > 1 ? prev - 1 : 2));
    }, 1000);

    return () => {
      if (pollTimerRef.current) clearInterval(pollTimerRef.current);
      if (countdownTimerRef.current) clearInterval(countdownTimerRef.current);
    };
  }, []);

  const handleManualRefresh = () => {
    fetchOrders(true);
  };

  // Calculations for Stats Card Panel
  const totalOrders = orders.length;
  const activeOrders = orders.filter(o => !['DELIVERED', 'CANCELLED', 'FAILED'].includes(o.status)).length;
  const completedOrders = orders.filter(o => o.status === 'DELIVERED').length;

  return (
    <div className="view-container">
      {/* Summary Cards */}
      <div className="stats-container">
        <div className="stat-card">
          <span className="stat-title">Total Orders</span>
          <span className="stat-value">{totalOrders}</span>
        </div>
        <div className="stat-card" style={{ borderLeft: '4px solid var(--color-placed)' }}>
          <span className="stat-title">Active Orders</span>
          <span className="stat-value">{activeOrders}</span>
        </div>
        <div className="stat-card" style={{ borderLeft: '4px solid var(--color-ready)' }}>
          <span className="stat-title">Completed Orders</span>
          <span className="stat-value">{completedOrders}</span>
        </div>
      </div>

      {/* Live Table Panel */}
      <div className="panel-card">
        <div className="panel-header">
          <div>
            <h2 className="panel-title">Live Order Monitor</h2>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
              Refreshing in {countdown}s...
            </p>
          </div>
          <div>
            <button 
              className="refresh-button" 
              onClick={handleManualRefresh} 
              title="Refresh Stream"
              disabled={loading}
            >
              {loading ? (
                <div className="spinner" style={{ width: '16px', height: '16px', borderSize: '2.5px' }}></div>
              ) : (
                '↻'
              )}
            </button>
          </div>
        </div>

        {error && (
          <div className="alert alert-error" style={{ marginBottom: '1.5rem' }}>
            <span>⚠️</span>
            <span>{error}</span>
          </div>
        )}

        {/* Live Orders Table */}
        <div className="table-responsive">
          {orders.length === 0 ? (
            <div className="empty-state">
              <span className="empty-state-icon">📋</span>
              <p>No orders in the system. Go to "New Order" to place your first order!</p>
            </div>
          ) : (
            <table className="orders-table">
              <thead>
                <tr>
                  <th>Order ID</th>
                  <th>Customer</th>
                  <th>Item</th>
                  <th>Amount</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.id}>
                    <td style={{ fontFamily: 'ui-monospace, monospace', fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-muted)' }}>
                      #{order.id ? order.id.substring(0, 8) : 'N/A'}...
                    </td>
                    <td style={{ fontWeight: 600 }}>{order.customerName}</td>
                    <td>{order.item}</td>
                    <td style={{ color: 'var(--primary)', fontWeight: 600 }}>₹{order.amount}</td>
                    <td>
                      <span className={`status-badge ${order.status?.toLowerCase() || 'placed'}`}>
                        {order.status || 'PLACED'}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}
