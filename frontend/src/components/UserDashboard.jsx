import React, { useState } from 'react';
import UserProfile from './UserProfile';
import ReservationHistory from './ReservationHistory';
import NotificationList from './NotificationList';

const UserDashboard = () => {
    const [activeTab, setActiveTab] = useState('profile');

    return (
        <div className="container mx-auto px-4 py-8">
            <h1 className="text-3xl font-bold mb-6">Tableau de bord</h1>

            <div className="flex border-b border-gray-200 mb-6">
                <button
                    className={`py-2 px-4 font-medium ${activeTab === 'profile' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('profile')}
                >
                    Profil
                </button>
                <button
                    className={`py-2 px-4 font-medium ${activeTab === 'reservations' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('reservations')}
                >
                    Historique Réservations
                </button>
                <button
                    className={`py-2 px-4 font-medium ${activeTab === 'notifications' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('notifications')}
                >
                    Notifications
                </button>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
                {activeTab === 'profile' && <UserProfile />}
                {activeTab === 'reservations' && <ReservationHistory />}
                {activeTab === 'notifications' && <NotificationList />}
            </div>
        </div>
    );
};

export default UserDashboard;
