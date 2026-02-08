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
    const [sortBy, setSortBy] = useState('dateDebut');
    const [sortDirection, setSortDirection] = useState('asc');
    const [viewMode, setViewMode] = useState('grid'); // 'grid' or 'list'

    const fetchEvents = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const response = await EventService.searchEvents(
                { ...filters, sortBy, sortDirection },
                page
            );
            setEvents(response.content);
            setTotalPages(response.totalPages);
        } catch (err) {
            setError('Impossible de charger les événements.');
            console.error(err);
        } finally {
            setLoading(false);
        }
    }, [filters, page, sortBy, sortDirection]);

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
            window.scrollTo({ top: 0, behavior: 'smooth' });
        }
    };

    const handleSortChange = (e) => {
        setSortBy(e.target.value);
        setPage(0);
    };

    const toggleSortDirection = () => {
        setSortDirection(prev => prev === 'asc' ? 'desc' : 'asc');
        setPage(0);
    };

    return (
        <div className="events-page-container">
            <div className="sidebar">
                <EventSearch onSearch={handleSearch} />
            </div>

            <div className="main-content">
                <div className="page-header">
                    <h1>Événements disponibles</h1>
                    <div className="view-controls">
                        <button
                            className={`view-btn ${viewMode === 'grid' ? 'active' : ''}`}
                            onClick={() => setViewMode('grid')}
                            title="Vue grille"
                        >
                            ⊞
                        </button>
                        <button
                            className={`view-btn ${viewMode === 'list' ? 'active' : ''}`}
                            onClick={() => setViewMode('list')}
                            title="Vue liste"
                        >
                            ☰
                        </button>
                    </div>
                </div>

                <div className="toolbar">
                    <div className="sort-controls">
                        <label>Trier par:</label>
                        <select value={sortBy} onChange={handleSortChange}>
                            <option value="dateDebut">Date</option>
                            <option value="prix">Prix</option>
                            <option value="viewCount">Popularité</option>
                            <option value="titre">Titre</option>
                        </select>
                        <button
                            className="sort-direction-btn"
                            onClick={toggleSortDirection}
                            title={sortDirection === 'asc' ? 'Croissant' : 'Décroissant'}
                        >
                            {sortDirection === 'asc' ? '↑' : '↓'}
                        </button>
                    </div>
                    <div className="results-count">
                        {!loading && `${events.length} résultat(s)`}
                    </div>
                </div>

                {loading && (
                    <div className="loading-container">
                        <div className="spinner"></div>
                        <p>Chargement des événements...</p>
                    </div>
                )}

                {error && <div className="error-message">{error}</div>}

                {!loading && events.length === 0 && (
                    <div className="no-results">
                        <p>Aucun événement trouvé pour ces critères.</p>
                        <button onClick={() => handleSearch({})}>Réinitialiser les filtres</button>
                    </div>
                )}

                <div className={`events-container ${viewMode}-view`}>
                    {events.map((event, index) => (
                        <div
                            key={event.id}
                            className="event-item"
                            style={{ animationDelay: `${index * 0.05}s` }}
                        >
                            <EventCard event={event} viewMode={viewMode} />
                        </div>
                    ))}
                </div>

                {totalPages > 1 && (
                    <div className="pagination">
                        <button
                            disabled={page === 0}
                            onClick={() => handlePageChange(page - 1)}
                            className="pagination-btn"
                        >
                            ← Précédent
                        </button>
                        <div className="page-info">
                            <span>Page {page + 1} sur {totalPages}</span>
                        </div>
                        <button
                            disabled={page === totalPages - 1}
                            onClick={() => handlePageChange(page + 1)}
                            className="pagination-btn"
                        >
                            Suivant →
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
};

export default EventsPage;
