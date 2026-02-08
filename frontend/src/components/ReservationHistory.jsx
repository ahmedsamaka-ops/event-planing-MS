import React, { useState, useEffect } from 'react';
import ReservationService from '../services/reservation.service';
import EventService from '../services/event.service';
import PdfService from '../services/pdf.service';

const ReservationHistory = () => {
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchReservations();
    }, []);

    const fetchReservations = async () => {
        try {
            const data = await ReservationService.getMyReservations();
            const reservationsList = data.content || data || [];

            // Fetch event details for each reservation
            const enrichedReservations = await Promise.all(
                reservationsList.map(async (res) => {
                    try {
                        const event = await EventService.getEvent(res.eventId);
                        return { ...res, eventTitle: event.titre, eventDate: event.dateDebut };
                    } catch (error) {
                        console.error(`Failed to fetch event ${res.eventId}`, error);
                        return { ...res, eventTitle: `Event #${res.eventId}` };
                    }
                })
            );

            setReservations(enrichedReservations);
        } catch (error) {
            console.error("Failed to fetch reservations", error);
        } finally {
            setLoading(false);
        }
    };

    const handleCancel = async (id) => {
        if (window.confirm("Êtes-vous sûr de vouloir annuler cette réservation ?")) {
            try {
                await ReservationService.cancelReservation(id, "Annulation client");
                fetchReservations(); // Refresh list
                alert("Réservation annulée.");
            } catch (error) {
                alert("Erreur lors de l'annulation.");
            }
        }
    };

    const handleExportPdf = () => {
        PdfService.exportReservations(reservations);
    };

    if (loading) return <div>Chargement...</div>;

    const totalSpent = reservations
        .filter(r => r.status !== 'CANCELLED')
        .reduce((sum, r) => sum + (r.prixTotal || 0), 0);

    return (
        <div>
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-semibold">Historique des Réservations</h2>
                <button
                    onClick={handleExportPdf}
                    className="bg-gray-100 text-gray-700 px-3 py-1 rounded hover:bg-gray-200 border border-gray-300"
                >
                    📄 Exporter PDF
                </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
                <div className="bg-indigo-50 p-4 rounded-lg">
                    <p className="text-sm text-indigo-600">Total Réservations</p>
                    <p className="text-2xl font-bold">{reservations.length}</p>
                </div>
                <div className="bg-green-50 p-4 rounded-lg">
                    <p className="text-sm text-green-600">Dépenses Totales</p>
                    <p className="text-2xl font-bold">{totalSpent.toFixed(2)} €</p>
                </div>
                <div className="bg-yellow-50 p-4 rounded-lg">
                    <p className="text-sm text-yellow-600">Réservations Actives</p>
                    <p className="text-2xl font-bold">
                        {reservations.filter(r => ['CONFIRMED', 'PENDING'].includes(r.status)).length}
                    </p>
                </div>
            </div>

            {reservations.length === 0 ? (
                <p className="text-gray-500 text-center py-8">Aucune réservation trouvée.</p>
            ) : (
                <div className="overflow-x-auto">
                    <table className="min-w-full divide-y divide-gray-200">
                        <thead className="bg-gray-50">
                            <tr>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Date</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Événement</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Places</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Prix</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Statut</th>
                                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                            </tr>
                        </thead>
                        <tbody className="bg-white divide-y divide-gray-200">
                            {reservations.map((res) => (
                                <tr key={res.id}>
                                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                        {new Date(res.createdAt).toLocaleDateString()}
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                                        {res.eventTitle || `Event #${res.eventId}`}
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                        {res.nombrePlaces}
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                        {res.prixTotal} €
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap">
                                        <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full 
                      ${res.status === 'CONFIRMED' ? 'bg-green-100 text-green-800' :
                                                res.status === 'CANCELLED' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800'}`}>
                                            {res.status}
                                        </span>
                                    </td>
                                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                        {res.status !== 'CANCELLED' && (
                                            <button
                                                onClick={() => handleCancel(res.id)}
                                                className="text-red-600 hover:text-red-900"
                                            >
                                                Annuler
                                            </button>
                                        )}
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};

export default ReservationHistory;
