import React, { useState, useEffect } from 'react';
import { Line, Bar } from 'react-chartjs-2';
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Title,
    Tooltip,
    Legend
} from 'chart.js';
import EventService from '../services/event.service';
import ExportService from '../services/export.service';

// Register Chart.js components
ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    Title,
    Tooltip,
    Legend
);

const EventStats = ({ mode }) => {
    const [stats, setStats] = useState(null);
    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchStatistics();
    }, []);

    const fetchStatistics = async () => {
        try {
            // Fetch statistics from backend
            const statsData = await EventService.getStatistics();
            setStats(statsData);

            // Fetch events for export
            const eventsData = await EventService.getAllEvents(0, 100);
            setEvents(eventsData.content || []);
        } catch (error) {
            console.error("Failed to fetch statistics", error);
            // Fallback to mock data if API fails
            setStats({
                totalEvents: 0,
                totalReservations: 0,
                totalRevenue: 0,
                topEvents: []
            });
        } finally {
            setLoading(false);
        }
    };

    const handleExport = () => {
        if (stats && events) {
            ExportService.exportStatisticsToExcel(stats, events);
        }
    };

    if (loading) {
        return <div className="text-center py-8">Chargement des statistiques...</div>;
    }

    if (!stats) {
        return <div className="text-center py-8 text-red-600">Erreur lors du chargement des statistiques</div>;
    }

    // Chart data for revenue over time
    const revenueChartData = {
        labels: stats.revenueByMonth?.map(m => m.month) || ['Jan', 'Fév', 'Mar', 'Avr', 'Mai', 'Juin'],
        datasets: [
            {
                label: 'Revenu (€)',
                data: stats.revenueByMonth?.map(m => m.revenue) || [0, 0, 0, 0, 0, 0],
                borderColor: 'rgb(79, 70, 229)',
                backgroundColor: 'rgba(79, 70, 229, 0.1)',
                tension: 0.4
            }
        ]
    };

    // Chart data for reservations by category
    const categoryChartData = {
        labels: stats.reservationsByCategory?.map(c => c.category) || ['Concert', 'Sport', 'Théâtre', 'Conférence'],
        datasets: [
            {
                label: 'Réservations',
                data: stats.reservationsByCategory?.map(c => c.count) || [0, 0, 0, 0],
                backgroundColor: [
                    'rgba(79, 70, 229, 0.8)',
                    'rgba(99, 102, 241, 0.8)',
                    'rgba(129, 140, 248, 0.8)',
                    'rgba(165, 180, 252, 0.8)'
                ]
            }
        ]
    };

    const chartOptions = {
        responsive: true,
        plugins: {
            legend: {
                position: 'top'
            }
        }
    };

    return (
        <div>
            <h2 className="text-xl font-semibold mb-6">Statistiques & Performances</h2>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                <div className="bg-blue-50 p-6 rounded-lg shadow-sm border border-blue-100">
                    <p className="text-sm text-blue-600 font-medium">Total Événements</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalEvents || 0}</p>
                </div>
                <div className="bg-indigo-50 p-6 rounded-lg shadow-sm border border-indigo-100">
                    <p className="text-sm text-indigo-600 font-medium">Réservations Totales</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalReservations || 0}</p>
                </div>
                <div className="bg-green-50 p-6 rounded-lg shadow-sm border border-green-100">
                    <p className="text-sm text-green-600 font-medium">Revenu Total</p>
                    <p className="text-3xl font-bold text-gray-800">{stats.totalRevenue || 0} €</p>
                </div>
            </div>

            {/* Charts */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
                <div className="bg-white p-6 rounded-lg shadow border border-gray-100">
                    <h3 className="text-lg font-bold mb-4">Évolution du Revenu</h3>
                    <Line data={revenueChartData} options={chartOptions} />
                </div>
                <div className="bg-white p-6 rounded-lg shadow border border-gray-100">
                    <h3 className="text-lg font-bold mb-4">Réservations par Catégorie</h3>
                    <Bar data={categoryChartData} options={chartOptions} />
                </div>
            </div>

            {/* Top Events */}
            {stats.topEvents && stats.topEvents.length > 0 && (
                <div className="bg-white p-6 rounded-lg shadow border border-gray-100 mb-8">
                    <h3 className="text-lg font-bold mb-4">Top Événements (Revenus)</h3>
                    <div className="space-y-4">
                        {stats.topEvents.map((event, index) => (
                            <div key={index} className="flex items-center">
                                <span className="w-1/3 text-sm text-gray-600">{event.name || event.titre}</span>
                                <div className="w-2/3 flex items-center">
                                    <div className="w-full bg-gray-200 rounded-full h-2.5 mr-2">
                                        <div
                                            className="bg-indigo-600 h-2.5 rounded-full"
                                            style={{ width: `${Math.min((event.revenue / (stats.totalRevenue || 1)) * 100, 100)}%` }}
                                        ></div>
                                    </div>
                                    <span className="text-sm font-bold text-gray-700">{event.revenue}€</span>
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* Export Button */}
            <div className="mt-8">
                <button
                    className="bg-indigo-600 hover:bg-indigo-700 text-white font-semibold py-2 px-4 rounded shadow"
                    onClick={handleExport}
                >
                    📥 Exporter les données (Excel)
                </button>
            </div>
        </div>
    );
};

export default EventStats;
