import React, { useState, useEffect } from 'react';
import EventService from '../services/event.service';

const EventManagement = () => {
    const [events, setEvents] = useState([]);
    const [isEditing, setIsEditing] = useState(false);
    const [currentEvent, setCurrentEvent] = useState(null);
    const [formData, setFormData] = useState({
        titre: '',
        description: '',
        dateDebut: '',
        dateFin: '',
        lieu: '',
        categorie: 'CONCERT',
        prix: 0,
        placesDisponibles: 100
    });

    useEffect(() => {
        fetchEvents();
    }, []);

    const fetchEvents = async () => {
        try {
            const data = await EventService.getAllEvents(0, 100);
            setEvents(data.content || []);
        } catch (error) {
            console.error("Failed to fetch events", error);
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm("Supprimer cet événement ?")) {
            try {
                await EventService.deleteEvent(id);
                setEvents(events.filter(e => e.id !== id));
            } catch (error) {
                console.error("Failed to delete event", error);
                alert("Erreur lors de la suppression de l'événement.");
            }
        }
    };

    const handleEdit = (event) => {
        setCurrentEvent(event);
        setFormData({
            titre: event.titre,
            description: event.description || '',
            dateDebut: event.dateDebut ? event.dateDebut.substring(0, 16) : '',
            dateFin: event.dateFin ? event.dateFin.substring(0, 16) : '',
            lieu: event.lieu,
            categorie: event.categorie,
            prix: event.prix || 0,
            placesDisponibles: event.placesDisponibles || 0
        });
        setIsEditing(true);
    };

    const handleCreate = () => {
        setCurrentEvent(null);
        setFormData({
            titre: '',
            description: '',
            dateDebut: '',
            dateFin: '',
            lieu: '',
            categorie: 'CONCERT',
            prix: 0,
            placesDisponibles: 100
        });
        setIsEditing(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            if (currentEvent) {
                await EventService.updateEvent(currentEvent.id, formData);
            } else {
                await EventService.createEvent(formData);
            }
            setIsEditing(false);
            fetchEvents();
        } catch (error) {
            console.error("Failed to save event", error);
            alert("Erreur lors de l'enregistrement de l'événement.");
        }
    };

    const handleChange = (e) => {
        const value = e.target.type === 'number' ? parseFloat(e.target.value) : e.target.value;
        setFormData({ ...formData, [e.target.name]: value });
    };

    return (
        <div>
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-semibold">Vos Événements</h2>
                <button
                    onClick={handleCreate}
                    className="bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-700"
                >
                    + Créer un événement
                </button>
            </div>

            {isEditing ? (
                <form onSubmit={handleSubmit} className="bg-gray-50 p-6 rounded-lg border border-gray-200">
                    <h3 className="text-lg font-bold mb-4">{currentEvent ? 'Modifier' : 'Créer'} un événement</h3>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Titre</label>
                            <input type="text" name="titre" value={formData.titre} onChange={handleChange} className="w-full p-2 border rounded" required />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Lieu</label>
                            <input type="text" name="lieu" value={formData.lieu} onChange={handleChange} className="w-full p-2 border rounded" required />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Catégorie</label>
                            <select name="categorie" value={formData.categorie} onChange={handleChange} className="w-full p-2 border rounded">
                                <option value="CONCERT">Concert</option>
                                <option value="SPORT">Sport</option>
                                <option value="THEATRE">Théâtre</option>
                                <option value="CONFERENCE">Conférence</option>
                            </select>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Prix (€)</label>
                            <input type="number" name="prix" value={formData.prix} onChange={handleChange} className="w-full p-2 border rounded" min="0" step="0.01" />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Places</label>
                            <input type="number" name="placesDisponibles" value={formData.placesDisponibles} onChange={handleChange} className="w-full p-2 border rounded" min="1" />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Date Début</label>
                            <input type="datetime-local" name="dateDebut" value={formData.dateDebut} onChange={handleChange} className="w-full p-2 border rounded" required />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Date Fin</label>
                            <input type="datetime-local" name="dateFin" value={formData.dateFin} onChange={handleChange} className="w-full p-2 border rounded" />
                        </div>
                    </div>
                    <div>
                        <label className="block text-sm font-medium text-gray-700">Description</label>
                        <textarea name="description" value={formData.description} onChange={handleChange} className="w-full p-2 border rounded" rows="3"></textarea>
                    </div>
                    <div className="mt-4 flex justify-end space-x-2">
                        <button type="button" onClick={() => setIsEditing(false)} className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400">Annuler</button>
                        <button type="submit" className="px-4 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700">Sauvegarder</button>
                    </div>
                </form>
            ) : (
                <div className="overflow-x-auto">
                    <table className="min-w-full divide-y divide-gray-200">
                        <thead className="bg-gray-50">
                            <tr>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Titre</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Date</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Lieu</th>
                                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Prix</th>
                                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                            </tr>
                        </thead>
                        <tbody className="bg-white divide-y divide-gray-200">
                            {events.map((event) => (
                                <tr key={event.id}>
                                    <td className="px-6 py-4 whitespace-nowrap font-medium">{event.titre}</td>
                                    <td className="px-6 py-4 whitespace-nowrap text-gray-500">{new Date(event.dateDebut).toLocaleDateString()}</td>
                                    <td className="px-6 py-4 whitespace-nowrap text-gray-500">{event.lieu}</td>
                                    <td className="px-6 py-4 whitespace-nowrap text-gray-500">{event.prix} €</td>
                                    <td className="px-6 py-4 whitespace-nowrap text-right space-x-2">
                                        <button onClick={() => handleEdit(event)} className="text-indigo-600 hover:text-indigo-900">Éditer</button>
                                        <button onClick={() => handleDelete(event.id)} className="text-red-600 hover:text-red-900">Supprimer</button>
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

export default EventManagement;
