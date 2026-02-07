import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { useSelector } from 'react-redux';
import EventService from '../services/event.service';
import ReservationService from '../services/reservation.service';

const EventDetails = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const { user } = useSelector((state) => state.auth);
    const [event, setEvent] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [reservationError, setReservationError] = useState(null);
    const [isReserving, setIsReserving] = useState(false);

    const { register, handleSubmit, watch, formState: { errors } } = useForm({
        defaultValues: {
            nombrePlaces: 1
        }
    });

    const nombrePlaces = watch('nombrePlaces', 1);

    useEffect(() => {
        const fetchEvent = async () => {
            try {
                const data = await EventService.getEvent(id);
                setEvent(data);
            } catch (err) {
                setError("Impossible de charger les détails de l'événement.");
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchEvent();
    }, [id]);

    const onSubmitReservation = async (data) => {
        if (!user) {
            navigate('/login', { state: { from: `/events/${id}` } });
            return;
        }

        setReservationError(null);
        setIsReserving(true);

        try {
            const reservationData = {
                eventId: parseInt(id), // Ensure ID is Long (number)
                nombrePlaces: parseInt(data.nombrePlaces),
                prixUnitaire: event.price
            };

            const response = await ReservationService.createReservation(reservationData);

            // Redirect to confirmation or show success message
            // For now, redirect to my reservations or a success page
            // navigate('/my-reservations'); 
            alert("Réservation réussie!");
            navigate('/events');

        } catch (err) {
            console.error("Erreur réservation:", err);
            // Handle backend error messages nicely if possible
            const message = err.response?.data?.message || err.response?.data || "Erreur lors de la réservation.";
            setReservationError(typeof message === 'string' ? message : JSON.stringify(message));
        } finally {
            setIsReserving(false);
        }
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center min-h-screen">
                <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="container mx-auto px-4 py-8 text-center text-red-600">
                <h2 className="text-2xl font-bold">Erreur</h2>
                <p>{error}</p>
                <button onClick={() => navigate('/events')} className="mt-4 text-indigo-600 hover:underline">
                    Retour aux événements
                </button>
            </div>
        );
    }

    if (!event) return null;

    const totalPrice = event.price ? (event.price * nombrePlaces).toFixed(2) : "Gratuit";

    return (
        <div className="bg-gray-50 min-h-screen py-8">
            <div className="container mx-auto px-4 max-w-5xl">
                <button
                    onClick={() => navigate(-1)}
                    className="mb-6 text-gray-600 hover:text-indigo-600 flex items-center transition-colors"
                >
                    ← Retour
                </button>

                <div className="bg-white rounded-xl shadow-lg overflow-hidden grid grid-cols-1 md:grid-cols-2">
                    {/* Image Section */}
                    <div className="h-64 md:h-auto relative">
                        <img
                            src={event.imageUrl || "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80"}
                            alt={event.titre}
                            className="w-full h-full object-cover"
                        />
                        <div className="absolute top-4 right-4 bg-white/90 backdrop-blur-sm px-3 py-1 rounded-full text-indigo-600 font-semibold shadow-sm">
                            {event.categorie}
                        </div>
                    </div>

                    {/* Content Section */}
                    <div className="p-8">
                        <h1 className="text-3xl font-bold text-gray-900 mb-2">{event.titre}</h1>

                        <div className="flex items-center text-gray-600 mb-6 space-x-4">
                            <span className="flex items-center">
                                📅 {new Date(event.dateHeure).toLocaleDateString()} à {new Date(event.dateHeure).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                            </span>
                            <span className="flex items-center">
                                📍 {event.lieu}
                            </span>
                        </div>

                        <p className="text-gray-700 mb-8 leading-relaxed">
                            {event.description}
                        </p>

                        <div className="border-t border-gray-100 pt-6">
                            <div className="flex justify-between items-center mb-6">
                                <div>
                                    <p className="text-sm text-gray-500">Prix par place</p>
                                    <p className="text-2xl font-bold text-indigo-600">
                                        {event.price ? `${event.price} €` : "Gratuit"}
                                    </p>
                                </div>
                                <div className="text-right">
                                    <p className="text-sm text-gray-500">Places disponibles</p>
                                    <p className={`text-xl font-semibold ${event.placesDisponibles > 0 ? 'text-green-600' : 'text-red-500'}`}>
                                        {event.placesDisponibles}
                                    </p>
                                </div>
                            </div>

                            {/* Reservation Form */}
                            {user ? (
                                <form onSubmit={handleSubmit(onSubmitReservation)} className="bg-gray-50 p-6 rounded-lg border border-gray-200">
                                    <h3 className="font-semibold text-gray-900 mb-4">Réserver vos places</h3>

                                    {reservationError && (
                                        <div className="mb-4 p-3 bg-red-100 border border-red-200 text-red-700 rounded text-sm">
                                            {reservationError}
                                        </div>
                                    )}

                                    <div className="flex items-end gap-4">
                                        <div className="flex-1">
                                            <label htmlFor="nombrePlaces" className="block text-sm font-medium text-gray-700 mb-1">
                                                Quantité
                                            </label>
                                            <input
                                                type="number"
                                                id="nombrePlaces"
                                                min="1"
                                                max={Math.min(10, event.placesDisponibles)}
                                                {...register("nombrePlaces", {
                                                    required: "Requis",
                                                    min: { value: 1, message: "Min 1" },
                                                    max: { value: Math.min(10, event.placesDisponibles), message: "Max atteint" }
                                                })}
                                                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-indigo-500 focus:border-indigo-500"
                                            />
                                            {errors.nombrePlaces && (
                                                <span className="text-xs text-red-500 mt-1">{errors.nombrePlaces.message}</span>
                                            )}
                                        </div>

                                        <div className="flex-1 text-right pb-2">
                                            <span className="text-gray-500 text-sm">Total: </span>
                                            <span className="text-xl font-bold text-gray-900">{totalPrice} €</span>
                                        </div>
                                    </div>

                                    <button
                                        type="submit"
                                        disabled={isReserving || event.placesDisponibles === 0}
                                        className={`mt-4 w-full py-2 px-4 border border-transparent rounded-md shadow-sm text-white font-medium 
                      ${isReserving || event.placesDisponibles === 0
                                                ? 'bg-gray-400 cursor-not-allowed'
                                                : 'bg-indigo-600 hover:bg-indigo-700 focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500'
                                            } transition-colors`}
                                    >
                                        {isReserving ? 'Réservation en cours...' : (event.placesDisponibles === 0 ? 'Complet' : 'Confirmer la réservation')}
                                    </button>
                                </form>
                            ) : (
                                <div className="bg-indigo-50 p-4 rounded-lg text-center">
                                    <p className="text-indigo-800 mb-2">Connectez-vous pour réserver des places</p>
                                    <button
                                        onClick={() => navigate('/login', { state: { from: `/events/${id}` } })}
                                        className="text-indigo-600 font-semibold hover:text-indigo-800 underline"
                                    >
                                        Se connecter
                                    </button>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default EventDetails;
