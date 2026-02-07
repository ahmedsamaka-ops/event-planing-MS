import { useState } from 'react';
import PropTypes from 'prop-types';

const CATEGORIES = [
    'SPORTIF',
    'SPECTACLE',
    'CONFERENCE',
    'CONCERT',
    'FESTIVAL',
    'THEATRE',
    'AUTRE'
];

const EventSearch = ({ onSearch }) => {
    const [filters, setFilters] = useState({
        titre: '',
        categorie: '',
        lieu: '',
        dateDebutMin: '',
        dateDebutMax: '',
        prixMin: '',
        prixMax: ''
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFilters(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        // Clean up empty strings to send null/undefined to API if needed, 
        // but the DTO usually handles empty strings. logic to be careful.
        // For now passing as is, api might ignore empty strings or we clean them.
        const cleanedFilters = Object.fromEntries(
            Object.entries(filters).filter(([_, v]) => v !== '')
        );
        onSearch(cleanedFilters);
    };

    const handleReset = () => {
        setFilters({
            titre: '',
            categorie: '',
            lieu: '',
            dateDebutMin: '',
            dateDebutMax: '',
            prixMin: '',
            prixMax: ''
        });
        onSearch({});
    };

    return (
        <div className="event-search-sidebar">
            <h3>Filtrer les événements</h3>
            <form onSubmit={handleSubmit}>
                <div className="form-group">
                    <label>Mots-clés</label>
                    <input
                        type="text"
                        name="titre"
                        value={filters.titre}
                        onChange={handleChange}
                        placeholder="Ex: Concert..."
                    />
                </div>

                <div className="form-group">
                    <label>Catégorie</label>
                    <select name="categorie" value={filters.categorie} onChange={handleChange}>
                        <option value="">Toutes</option>
                        {CATEGORIES.map(cat => (
                            <option key={cat} value={cat}>{cat}</option>
                        ))}
                    </select>
                </div>

                <div className="form-group">
                    <label>Lieu</label>
                    <input
                        type="text"
                        name="lieu"
                        value={filters.lieu}
                        onChange={handleChange}
                        placeholder="Ville..."
                    />
                </div>

                <div className="form-group">
                    <label>Prix Min (€)</label>
                    <input
                        type="number"
                        name="prixMin"
                        value={filters.prixMin}
                        onChange={handleChange}
                        min="0"
                    />
                </div>

                <div className="form-group">
                    <label>Prix Max (€)</label>
                    <input
                        type="number"
                        name="prixMax"
                        value={filters.prixMax}
                        onChange={handleChange}
                        min="0"
                    />
                </div>

                <div className="form-group">
                    <label>Date début (de)</label>
                    <input
                        type="datetime-local"
                        name="dateDebutMin"
                        value={filters.dateDebutMin}
                        onChange={handleChange}
                    />
                </div>

                <div className="form-group">
                    <label>Date début (à)</label>
                    <input
                        type="datetime-local"
                        name="dateDebutMax"
                        value={filters.dateDebutMax}
                        onChange={handleChange}
                    />
                </div>

                <div className="search-actions">
                    <button type="submit" className="btn-primary">Rechercher</button>
                    <button type="button" onClick={handleReset} className="btn-secondary">Réinitialiser</button>
                </div>
            </form>
        </div>
    );
};

EventSearch.propTypes = {
    onSearch: PropTypes.func.isRequired
};

export default EventSearch;
