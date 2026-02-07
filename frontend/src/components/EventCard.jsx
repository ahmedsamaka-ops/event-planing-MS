import PropTypes from 'prop-types';

import { useNavigate } from 'react-router-dom';

const EventCard = ({ event }) => {
    const navigate = useNavigate();

    // Format date readable
    const formatDate = (dateString) => {
        if (!dateString) return '';
        const date = new Date(dateString);
        return date.toLocaleDateString('fr-FR', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    };

    return (
        <div className="event-card">
            <div className="event-image-placeholder">
                {/* Placeholder for event image using category */}
                <img
                    src={event.imageUrl || "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80"}
                    alt={event.titre}
                    className="w-full h-48 object-cover"
                />
                <div className="absolute top-2 right-2 bg-white/90 px-2 py-1 rounded text-xs font-bold text-gray-700">
                    {event.categorie}
                </div>
            </div>
            <div className="event-content">
                <h3 className="event-title">{event.titre}</h3>
                <div className="event-details">
                    <p className="event-date">📅 {formatDate(event.dateHeure)}</p>
                    <p className="event-location">📍 {event.lieu}</p>
                    <p className="event-price">💰 {event.price > 0 ? `${event.price} €` : 'Gratuit'}</p>
                </div>
                <button
                    className="event-button"
                    onClick={() => navigate(`/events/${event.id}`)}
                >
                    Voir détails
                </button>
            </div>
        </div>
    );
};

EventCard.propTypes = {
    event: PropTypes.shape({
        id: PropTypes.number,
        titre: PropTypes.string,
        categorie: PropTypes.string,
        dateDebut: PropTypes.string,
        lieu: PropTypes.string,
        prix: PropTypes.number
    }).isRequired
};

export default EventCard;
