import React, { useState } from 'react';
import UserProfile from './UserProfile';
import ReservationHistory from './ReservationHistory';
import NotificationList from './NotificationList';

const UserDashboard = () => {
    const [activeTab, setActiveTab] = useState('profile');

    return (
        <div className="container">
            <div className="dashboard-header">
                <h1>Tableau de bord</h1>
            </div>

            <div className="flex border-b">
                <button
                    className={`${activeTab === 'profile' ? 'border-indigo-600' : ''}`}
                    onClick={() => setActiveTab('profile')}
                >
                    Profil
                </button>
                <button
                    className={`${activeTab === 'reservations' ? 'border-indigo-600' : ''}`}
                    onClick={() => setActiveTab('reservations')}
                >
                    Historique Réservations
                </button>
                <button
                    className={`${activeTab === 'notifications' ? 'border-indigo-600' : ''}`}
                    onClick={() => setActiveTab('notifications')}
                >
                    Notifications
                </button>
            </div>

            <div className="bg-white rounded-lg shadow">
                {activeTab === 'profile' && <UserProfile />}
                {activeTab === 'reservations' && <ReservationHistory />}
                {activeTab === 'notifications' && <NotificationList />}
            </div>
        </div>
    );
};

export default UserDashboard;
