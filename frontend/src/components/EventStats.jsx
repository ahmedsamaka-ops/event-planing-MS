import React from 'react';
// import { Bar, Line } from 'react-chartjs-2'; // Would need chart.js installed
// Mocking charts for now or using simple HTML bars

const EventStats = ({ mode }) => {
    // Mock data
    const stats = {
        totalEvents: 12,
        totalReservations: 450,
        totalRevenue: 15300,
        topEvents: [
            { name: 'Concert Rock 2024', reservations: 120, revenue: 5000 },
            { name: 'Festival Jazz', reservations: 90, revenue: 3500 },
            { name: 'Théâtre Moderne', reservations: 85, revenue: 2500 }
        ]
    };

    return (
        <div>
            <h2 className="text-xl font-semibold mb-6">Statistiques & Performances</h2>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                <div className="bg-blue-50 p-6 rounded-lg shadow-sm border border-blue-100">
                    <p className="text-sm text-blue-600 font-medium">Total Événements</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalEvents}</p>
                </div>
                <div className="bg-indigo-50 p-6 rounded-lg shadow-sm border border-indigo-100">
                    <p className="text-sm text-indigo-600 font-medium">Réservations Totales</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalReservations}</p>
                </div>
                <div className="bg-green-50 p-6 rounded-lg shadow-sm border border-green-100">
                    <p className="text-sm text-green-600 font-medium">Revenu Total</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalRevenue} €</p>
                </div>
            </div>

            <div className="bg-white p-6 rounded-lg shadow border border-gray-100">
                <h3 className="text-lg font-bold mb-4">Top Événements (Revenus)</h3>
                <div className="space-y-4">
                    {stats.topEvents.map((event, index) => (
                        <div key={index} className="flex items-center">
                            <span className="w-1/3 text-sm text-gray-600">{event.name}</span>
                            <div className="w-2/3 flex items-center">
                                <div className="w-full bg-gray-200 rounded-full h-2.5 mr-2">
                                    <div
                                        className="bg-indigo-600 h-2.5 rounded-full"
                                        style={{ width: `${(event.revenue / 6000) * 100}%` }}
                                    ></div>
                                </div>
                                <span className="text-sm font-bold text-gray-700">{event.revenue}€</span>
                            </div>
                        </div>
                    ))}
                </div>
            </div>

            <div className="mt-8">
                <button
                    className="bg-gray-100 hover:bg-gray-200 text-gray-800 font-semibold py-2 px-4 border border-gray-300 rounded shadow"
                    onClick={() => alert("Simulating export to CSV/Excel...")}
                >
                    📥 Exporter les données
                </button>
            </div>
        </div>
    );
};

export default EventStats;
