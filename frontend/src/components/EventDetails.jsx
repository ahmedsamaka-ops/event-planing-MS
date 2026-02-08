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
    const [showConfirmation, setShowConfirmation] = useState(false);
    const [reservationDetails, setReservationDetails] = useState(null);
    const [selectedImageIndex, setSelectedImageIndex] = useState(0);

    const { register, handleSubmit, watch, formState: { errors } } = useForm({
        defaultValues: {
            nombrePlaces: 1
        }
    });

    const nombrePlaces = watch('nombrePlaces', 1);

    // Default images if event doesn't have gallery
    const defaultImages = [
        "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80",
        "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80",
        "https://images.unsplash.com/photo-1540039155733-5bb30b53aa14?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80"
    ];

    const images = event?.images?.length > 0 ? event.images : (event?.imageUrl ? [event.imageUrl, ...defaultImages.slice(1)] : defaultImages);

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
                eventId: parseInt(id),
                nombrePlaces: parseInt(data.nombrePlaces),
                prixUnitaire: event.prix
            };

            const response = await ReservationService.createReservation(reservationData);

            // Show confirmation modal instead of alert
            setReservationDetails(response);
            setShowConfirmation(true);

        } catch (err) {
            console.error("Erreur réservation:", err);
            const message = err.response?.data?.message || err.response?.data || "Erreur lors de la réservation.";
            setReservationError(typeof message === 'string' ? message : JSON.stringify(message));
        } finally {
            setIsReserving(false);
        }
    };

    const shareOnSocial = (platform) => {
        const url = window.location.href;
        const text = `Découvrez ${event.titre} - ${event.description?.substring(0, 100)}...`;

        const shareUrls = {
            facebook: `https://www.facebook.com/sharer/sharer.php?u=${encodeURIComponent(url)}`,
            twitter: `https://twitter.com/intent/tweet?url=${encodeURIComponent(url)}&text=${encodeURIComponent(text)}`,
            linkedin: `https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(url)}`,
            whatsapp: `https://wa.me/?text=${encodeURIComponent(text + ' ' + url)}`
        };

        window.open(shareUrls[platform], '_blank', 'width=600,height=400');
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

    const totalPrice = event.prix ? (event.prix * nombrePlaces).toFixed(2) : "Gratuit";

    return (
        <div className="bg-gray-50 min-h-screen py-8">
            <div className="container mx-auto px-4 max-w-6xl">
                <button
                    onClick={() => navigate(-1)}
                    className="mb-6 text-gray-600 hover:text-indigo-600 flex items-center transition-colors"
                >
                    ← Retour
                </button>

                <div className="bg-white rounded-xl shadow-lg overflow-hidden">
                    {/* Image Gallery Section */}
                    <div className="relative h-96">
                        <img
                            src={images[selectedImageIndex]}
                            alt={event.titre}
                            className="w-full h-full object-cover"
                        />
                        <div className="absolute top-4 right-4 bg-white/90 backdrop-blur-sm px-3 py-1 rounded-full text-indigo-600 font-semibold shadow-sm">
                            {event.categorie}
                        </div>

                        {/* Image Navigation */}
                        {images.length > 1 && (
                            <>
                                <button
                                    onClick={() => setSelectedImageIndex((prev) => (prev - 1 + images.length) % images.length)}
                                    className="absolute left-4 top-1/2 -translate-y-1/2 bg-white/80 hover:bg-white p-2 rounded-full shadow-lg transition"
                                >
                                    ←
                                </button>
                                <button
                                    onClick={() => setSelectedImageIndex((prev) => (prev + 1) % images.length)}
                                    className="absolute right-4 top-1/2 -translate-y-1/2 bg-white/80 hover:bg-white p-2 rounded-full shadow-lg transition"
                                >
                                    →
                                </button>

                                {/* Thumbnail Gallery */}
                                <div className="absolute bottom-4 left-1/2 -translate-x-1/2 flex gap-2">
                                    {images.map((img, idx) => (
                                        <button
                                            key={idx}
                                            onClick={() => setSelectedImageIndex(idx)}
                                            className={`w-16 h-16 rounded-lg overflow-hidden border-2 transition ${idx === selectedImageIndex ? 'border-white scale-110' : 'border-transparent opacity-70'
                                                }`}
                                        >
                                            <img src={img} alt={`${event.titre} ${idx + 1}`} className="w-full h-full object-cover" />
                                        </button>
                                    ))}
                                </div>
                            </>
                        )}
                    </div>

                    <div className="p-8">
                        <div className="flex justify-between items-start mb-4">
                            <h1 className="text-3xl font-bold text-gray-900">{event.titre}</h1>

                            {/* Social Sharing */}
                            <div className="flex gap-2">
                                <button
                                    onClick={() => shareOnSocial('facebook')}
                                    className="p-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
                                    title="Partager sur Facebook"
                                >
                                    📘
                                </button>
                                <button
                                    onClick={() => shareOnSocial('twitter')}
                                    className="p-2 bg-sky-500 text-white rounded-lg hover:bg-sky-600 transition"
                                    title="Partager sur Twitter"
                                >
                                    🐦
                                </button>
                                <button
                                    onClick={() => shareOnSocial('linkedin')}
                                    className="p-2 bg-blue-700 text-white rounded-lg hover:bg-blue-800 transition"
                                    title="Partager sur LinkedIn"
                                >
                                    💼
                                </button>
                                <button
                                    onClick={() => shareOnSocial('whatsapp')}
                                    className="p-2 bg-green-500 text-white rounded-lg hover:bg-green-600 transition"
                                    title="Partager sur WhatsApp"
                                >
                                    💬
                                </button>
                            </div>
                        </div>

                        <div className="flex items-center text-gray-600 mb-6 space-x-4">
                            <span className="flex items-center">
                                📅 {new Date(event.dateDebut).toLocaleDateString('fr-FR', {
                                    weekday: 'long',
                                    year: 'numeric',
                                    month: 'long',
                                    day: 'numeric'
                                })} à {new Date(event.dateDebut).toLocaleTimeString('fr-FR', {
                                    hour: '2-digit',
                                    minute: '2-digit'
                                })}
                            </span>
                            <span className="flex items-center">
                                📍 {event.lieu}
                            </span>
                        </div>

                        <p className="text-gray-700 mb-8 leading-relaxed">
                            {event.description}
                        </p>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            {/* Event Info */}
                            <div className="border-t border-gray-100 pt-6">
                                <div className="flex justify-between items-center mb-6">
                                    <div>
                                        <p className="text-sm text-gray-500">Prix par place</p>
                                        <p className="text-2xl font-bold text-indigo-600">
                                            {event.prix ? `${event.prix} €` : "Gratuit"}
                                        </p>
                                    </div>
                                    <div className="text-right">
                                        <p className="text-sm text-gray-500">Places disponibles</p>
                                        <p className={`text-xl font-semibold ${event.placesDisponibles > 0 ? 'text-green-600' : 'text-red-500'}`}>
                                            {event.placesDisponibles}
                                        </p>
                                    </div>
                                </div>
                            </div>

                            {/* Reservation Form */}
                            <div className="border-t border-gray-100 pt-6">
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

            {/* Confirmation Modal */}
            {showConfirmation && reservationDetails && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
                    <div className="bg-white rounded-xl shadow-2xl max-w-md w-full p-8 animate-fade-in">
                        <div className="text-center">
                            <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100 mb-4">
                                <span className="text-4xl">✓</span>
                            </div>
                            <h2 className="text-2xl font-bold text-gray-900 mb-2">Réservation Confirmée!</h2>
                            <p className="text-gray-600 mb-6">Votre réservation a été enregistrée avec succès.</p>

                            <div className="bg-gray-50 rounded-lg p-4 mb-6 text-left">
                                <div className="space-y-2">
                                    <div className="flex justify-between">
                                        <span className="text-gray-600">Événement:</span>
                                        <span className="font-semibold">{event.titre}</span>
                                    </div>
                                    <div className="flex justify-between">
                                        <span className="text-gray-600">Places:</span>
                                        <span className="font-semibold">{reservationDetails.nombrePlaces}</span>
                                    </div>
                                    <div className="flex justify-between">
                                        <span className="text-gray-600">Prix total:</span>
                                        <span className="font-semibold text-indigo-600">{reservationDetails.prixTotal} €</span>
                                    </div>
                                    <div className="flex justify-between">
                                        <span className="text-gray-600">Statut:</span>
                                        <span className="font-semibold text-green-600">{reservationDetails.status}</span>
                                    </div>
                                </div>
                            </div>

                            <div className="flex gap-3">
                                <button
                                    onClick={() => navigate('/events')}
                                    className="flex-1 px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50 transition"
                                >
                                    Retour aux événements
                                </button>
                                <button
                                    onClick={() => navigate('/my-reservations')}
                                    className="flex-1 px-4 py-2 bg-indigo-600 text-white rounded-md hover:bg-indigo-700 transition"
                                >
                                    Mes réservations
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default EventDetails;
