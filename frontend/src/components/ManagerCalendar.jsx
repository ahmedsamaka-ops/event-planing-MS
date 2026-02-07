import React from 'react';

const ManagerCalendar = () => {
    // Simple list view sorted by date as a calendar placeholder
    // In a real app, integrate 'react-big-calendar' or 'fullcalendar'
    const upcomingEvents = [
        { date: '2024-06-15', title: 'Concert Rock', time: '20:00' },
        { date: '2024-06-20', title: 'Conférence Tech', time: '09:00' },
        { date: '2024-07-01', title: 'Festival Été', time: '14:00' },
    ];

    return (
        <div>
            <h2 className="text-xl font-semibold mb-6">Calendrier des Événements</h2>
            <p className="text-sm text-gray-500 mb-6">Vue simplifiée des événements à venir.</p>

            <div className="space-y-4">
                {upcomingEvents.map((evt, idx) => (
                    <div key={idx} className="flex items-center p-4 border rounded hover:bg-gray-50 transition-colors">
                        <div className="w-32 flex-shrink-0 text-center bg-gray-100 p-2 rounded">
                            <p className="text-xs text-gray-500 font-bold uppercase">{new Date(evt.date).toLocaleString('default', { month: 'short' })}</p>
                            <p className="text-2xl font-bold text-gray-800">{new Date(evt.date).getDate()}</p>
                        </div>
                        <div className="ml-4 flex-grow">
                            <h3 className="text-lg font-bold text-gray-900">{evt.title}</h3>
                            <p className="text-gray-600">🕘 {evt.time}</p>
                        </div>
                        <button className="text-sm text-indigo-600 border border-indigo-600 px-3 py-1 rounded hover:bg-indigo-50">
                            Détails
                        </button>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ManagerCalendar;
