import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import UserDashboard from './components/UserDashboard';
import ManagerDashboard from './components/ManagerDashboard';
import AuthService from './services/auth.service';

import EventsPage from './pages/EventsPage';
import EventDetails from './components/EventDetails';

const Home = () => (
  <div className="home-container">
    <h1>Bienvenue sur le système de gestion d'événements</h1>
    <p>Vous êtes connecté ! Découvrez nos événements et gérez vos réservations.</p>
    <div className="home-actions">
      <a href="/events">Voir les événements</a>
      <a href="/dashboard">Mon tableau de bord</a>
      <button onClick={() => {
        AuthService.logout();
        window.location.href = '/login';
      }}>Déconnexion</button>
    </div>
  </div>
);

const PrivateRoute = ({ children }) => {
  const user = AuthService.getCurrentUser();
  return user ? children : <Navigate to="/login" />;
};

const RoleBasedRoute = ({ children, requiredRole }) => {
  const user = AuthService.getCurrentUser();
  
  if (!user) {
    return <Navigate to="/login" />;
  }
  
  if (requiredRole && !user.roles?.includes(requiredRole)) {
    return (
      <div className="home-container">
        <h2 style={{ color: '#e53e3e' }}>⛔ Accès refusé</h2>
        <p>Vous n'avez pas les permissions nécessaires pour accéder à cette page.</p>
        <div style={{ background: '#fed7d7', padding: '15px', borderRadius: '8px', marginTop: '20px' }}>
          <p><strong>Rôle requis:</strong> {requiredRole}</p>
          <p><strong>Vos rôles:</strong> {user.roles?.join(', ') || 'Aucun'}</p>
        </div>
        <div className="home-actions" style={{ marginTop: '30px' }}>
          <a href="/">Retour à l'accueil</a>
        </div>
      </div>
    );
  }
  
  return children;
};

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route
          path="/"
          element={
            <PrivateRoute>
              <Home />
            </PrivateRoute>
          }
        />
        <Route
          path="/events"
          element={
            <PrivateRoute>
              <EventsPage />
            </PrivateRoute>
          }
        />
        <Route path="/events/:id" element={<EventDetails />} />
        <Route path="/dashboard" element={
          <PrivateRoute>
            <UserDashboard />
          </PrivateRoute>
        } />
        <Route path="/manager" element={
          <RoleBasedRoute requiredRole="ROLE_MANAGER">
            <ManagerDashboard />
          </RoleBasedRoute>
        } />
      </Routes>
    </Router>
  );
}

export default App;
