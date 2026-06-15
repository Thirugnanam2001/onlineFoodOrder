import React, { useState } from 'react';
import OrderForm from './pages/OrderForm';
import OrderDashboard from './pages/OrderDashboard';

export default function App() {
  const [currentView, setCurrentView] = useState('dashboard'); // Default to dashboard to see live orders

  return (
    <div className="app-container">
      {/* Navigation Header */}
      <header className="navbar">
        <a href="#" className="logo-container" onClick={() => setCurrentView('dashboard')}>
          <span className="logo-icon">🔥</span>
          <span>FeastFlow</span>
        </a>
        <nav className="nav-links">
          <button
            className={`nav-button ${currentView === 'dashboard' ? 'active' : ''}`}
            onClick={() => setCurrentView('dashboard')}
          >
            📋 Live Dashboard
          </button>
          <button
            className={`nav-button ${currentView === 'form' ? 'active' : ''}`}
            onClick={() => setCurrentView('form')}
          >
            🍔 New Order
          </button>
        </nav>
      </header>

      {/* Main Container View */}
      <main style={{ width: '100%' }}>
        {currentView === 'form' ? (
          <OrderForm onViewDashboard={() => setCurrentView('dashboard')} />
        ) : (
          <OrderDashboard />
        )}
      </main>
    </div>
  );
}
