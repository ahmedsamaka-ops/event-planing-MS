import React, { useState } from 'react';
import EventManagement from './EventManagement';
import EventStats from './EventStats';
import PromotionManagement from './PromotionManagement';
import ManagerCalendar from './ManagerCalendar';
import ManagerNotifications from './ManagerNotifications';

const ManagerDashboard = () => {
    const [activeTab, setActiveTab] = useState('overview');

    return (
        <div className="container mx-auto px-4 py-8">
            <h1 className="text-3xl font-bold mb-6 text-gray-800">Tableau de Bord Manager</h1>

            <div className="flex flex-wrap border-b border-gray-200 mb-6">
                <button
                    className={`py-2 px-4 font-medium transition-colors ${activeTab === 'overview' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('overview')}
                >
                    Vue d'ensemble
                </button>
                <button
                    className={`py-2 px-4 font-medium transition-colors ${activeTab === 'events' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('events')}
                >
                    Gestion Événements
                </button>
                <button
                    className={`py-2 px-4 font-medium transition-colors ${activeTab === 'promotions' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('promotions')}
                >
                    Promotions
                </button>
                <button
                    className={`py-2 px-4 font-medium transition-colors ${activeTab === 'calendar' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('calendar')}
                >
                    Calendrier
                </button>
                <button
                    className={`py-2 px-4 font-medium transition-colors ${activeTab === 'notifications' ? 'border-b-2 border-indigo-600 text-indigo-600' : 'text-gray-500 hover:text-gray-700'}`}
                    onClick={() => setActiveTab('notifications')}
                >
                    Notifications
                </button>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
                {activeTab === 'overview' && <EventStats mode="overview" />}
                {activeTab === 'events' && <EventManagement />}
                {activeTab === 'promotions' && <PromotionManagement />}
                {activeTab === 'calendar' && <ManagerCalendar />}
                {activeTab === 'notifications' && <ManagerNotifications />}
            </div>
        </div>
    );
};

export default ManagerDashboard;
