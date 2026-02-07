import { useState, useEffect, useCallback } from 'react';
import EventService from '../services/event.service';
import EventCard from '../components/EventCard';
import EventSearch from '../components/EventSearch';

const EventsPage = () => {
    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [filters, setFilters] = useState({});
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const fetchEvents = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const response = await EventService.searchEvents(filters, page);
            setEvents(response.content);
            setTotalPages(response.totalPages);
        } catch (err) {
            setError('Impossible de charger les événements.');
            console.error(err);
        } finally {
            setLoading(false);
        }
    }, [filters, page]);

    useEffect(() => {
        fetchEvents();
    }, [fetchEvents]);

    const handleSearch = (newFilters) => {
        setFilters(newFilters);
        setPage(0); // Reset to first page on new search
    };

    const handlePageChange = (newPage) => {
        if (newPage >= 0 && newPage < totalPages) {
            setPage(newPage);
            window.scrollTo(0, 0);
        }
    };

    return (
        <div className="events-page-container">
            <div className="sidebar">
                <EventSearch onSearch={handleSearch} />
            </div>

            <div className="main-content">
                <h1>Événements disponibles</h1>

                {loading && <div className="loading">Chargement...</div>}
                {error && <div className="error">{error}</div>}

                {!loading && events.length === 0 && (
                    <div className="no-results">Aucun événement trouvé pour ces critères.</div>
                )}

                <div className="events-grid">
                    {events.map(event => (
                        <EventCard key={event.id} event={event} />
                    ))}
                </div>

                {totalPages > 1 && (
                    <div className="pagination">
                        <button
                            disabled={page === 0}
                            onClick={() => handlePageChange(page - 1)}
                        >
                            Précédent
                        </button>
                        <span>Page {page + 1} sur {totalPages}</span>
                        <button
                            disabled={page === totalPages - 1}
                            onClick={() => handlePageChange(page + 1)}
                        >
                            Suivant
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
};

export default EventsPage;
