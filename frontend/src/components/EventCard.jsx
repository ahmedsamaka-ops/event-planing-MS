import PropTypes from 'prop-types';
import { useNavigate } from 'react-router-dom';

const EventCard = ({ event, viewMode = 'grid' }) => {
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

    const cardClass = `event-card ${viewMode}-mode`;

    return (
        <div className={cardClass}>
            <div className="event-image-placeholder">
                {/* Placeholder for event image using category */}
                <img
                    src={event.imageUrl || "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?ixlib=rb-4.0.3&auto=format&fit=crop&w=1770&q=80"}
                    alt={event.titre}
                    className="event-image"
                />
                <div className="event-badge">
                    {event.categorie}
                </div>
            </div>
            <div className="event-content">
                <h3 className="event-title">{event.titre}</h3>
                <div className="event-details">
                    <p className="event-date">📅 {formatDate(event.dateDebut)}</p>
                    <p className="event-location">📍 {event.lieu}</p>
                    <p className="event-price">💰 {event.prix > 0 ? `${event.prix} €` : 'Gratuit'}</p>
                    {viewMode === 'list' && event.description && (
                        <p className="event-description">{event.description.substring(0, 150)}...</p>
                    )}
                </div>
                <div className="event-footer">
                    {event.placesDisponibles !== undefined && (
                        <span className="places-available">
                            {event.placesDisponibles > 0
                                ? `${event.placesDisponibles} places`
                                : 'Complet'}
                        </span>
                    )}
                    <button
                        className="event-button"
                        onClick={() => navigate(`/events/${event.id}`)}
                    >
                        Voir détails
                    </button>
                </div>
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
        prix: PropTypes.number,
        description: PropTypes.string,
        placesDisponibles: PropTypes.number,
        imageUrl: PropTypes.string
    }).isRequired,
    viewMode: PropTypes.oneOf(['grid', 'list'])
};

export default EventCard;
