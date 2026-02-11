import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import UserDashboard from './components/UserDashboard';
import ManagerDashboard from './components/ManagerDashboard';

import EventsPage from './pages/EventsPage';
import EventDetails from './components/EventDetails';

const Home = () => (
  <div style={{ padding: '20px' }}>
    <h1>Bienvenue sur le système de gestion d'événements</h1>
    <p>Vous êtes connecté !</p>
    <div style={{ marginTop: '20px' }}>
      <a href="/events" style={{ marginRight: '10px' }}>Voir les événements</a>
      <button onClick={() => {
        localStorage.removeItem('user');
        window.location.reload();
      }}>Déconnexion</button>
    </div>
  </div>
);

const PrivateRoute = ({ children }) => {
  const user = JSON.parse(localStorage.getItem('user'));
  return user ? children : <Navigate to="/login" />;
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
          <PrivateRoute>
            <ManagerDashboard />
          </PrivateRoute>
        } />
      </Routes>
    </Router>
  );
}

export default App;
