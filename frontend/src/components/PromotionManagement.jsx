import React, { useState, useEffect } from 'react';
import OfferService from '../services/offer.service';

const PromotionManagement = () => {
    const [promotions, setPromotions] = useState([]);
    const [showForm, setShowForm] = useState(false);
    const [loading, setLoading] = useState(true);
    const [formData, setFormData] = useState({
        code: '',
        pourcentageReduction: 0,
        dateExpiration: '',
        description: ''
    });

    useEffect(() => {
        fetchPromotions();
    }, []);

    const fetchPromotions = async () => {
        try {
            const data = await OfferService.getAllOffers(0, 100);
            setPromotions(data.content || []);
        } catch (error) {
            console.error("Failed to fetch promotions", error);
        } finally {
            setLoading(false);
        }
    };

    const toggleStatus = async (id) => {
        try {
            await OfferService.toggleOfferStatus(id);
            fetchPromotions();
        } catch (error) {
            console.error("Failed to toggle status", error);
            alert("Erreur lors du changement de statut.");
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await OfferService.createOffer(formData);
            setShowForm(false);
            setFormData({ code: '', pourcentageReduction: 0, dateExpiration: '', description: '' });
            fetchPromotions();
        } catch (error) {
            console.error("Failed to create promotion", error);
            alert("Erreur lors de la création de la promotion.");
        }
    };

    const handleChange = (e) => {
        const value = e.target.type === 'number' ? parseFloat(e.target.value) : e.target.value;
        setFormData({ ...formData, [e.target.name]: value });
    };

    if (loading) {
        return <div className="text-center py-8">Chargement...</div>;
    }

    return (
        <div>
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-semibold">Gestion des Promotions</h2>
                <button
                    onClick={() => setShowForm(true)}
                    className="bg-purple-600 text-white px-4 py-2 rounded hover:bg-purple-700"
                >
                    + Nouvelle Promotion
                </button>
            </div>

            {showForm && (
                <form onSubmit={handleSubmit} className="bg-purple-50 p-6 rounded mb-6 border border-purple-100">
                    <h3 className="font-bold mb-4">Créer un code promo</h3>
                    <div className="grid grid-cols-2 gap-4 mb-4">
                        <input
                            type="text"
                            name="code"
                            value={formData.code}
                            onChange={handleChange}
                            placeholder="Code (ex: SUPERPROMO)"
                            className="p-2 border rounded"
                            required
                        />
                        <input
                            type="number"
                            name="pourcentageReduction"
                            value={formData.pourcentageReduction}
                            onChange={handleChange}
                            placeholder="Réduction (%)"
                            className="p-2 border rounded"
                            min="0"
                            max="100"
                            required
                        />
                        <input
                            type="datetime-local"
                            name="dateExpiration"
                            value={formData.dateExpiration}
                            onChange={handleChange}
                            className="p-2 border rounded"
                            required
                        />
                        <input
                            type="text"
                            name="description"
                            value={formData.description}
                            onChange={handleChange}
                            placeholder="Description"
                            className="p-2 border rounded"
                        />
                    </div>
                    <div className="flex justify-end space-x-2">
                        <button type="button" onClick={() => setShowForm(false)} className="px-3 py-1 bg-gray-300 rounded">Annuler</button>
                        <button type="submit" className="px-3 py-1 bg-purple-600 text-white rounded">Créer</button>
                    </div>
                </form>
            )}

            <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                    <tr>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Code</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Réduction</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Expiration</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Statut</th>
                        <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                    </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                    {promotions.map((promo) => (
                        <tr key={promo.id}>
                            <td className="px-6 py-4 font-mono font-bold text-indigo-600">{promo.code}</td>
                            <td className="px-6 py-4">{promo.pourcentageReduction}%</td>
                            <td className="px-6 py-4 text-sm text-gray-500">
                                {promo.dateExpiration ? new Date(promo.dateExpiration).toLocaleDateString('fr-FR') : 'N/A'}
                            </td>
                            <td className="px-6 py-4">
                                <span className={`px-2 py-0.5 rounded text-xs text-white ${promo.active ? 'bg-green-500' : 'bg-gray-400'}`}>
                                    {promo.active ? 'Actif' : 'Inactif'}
                                </span>
                            </td>
                            <td className="px-6 py-4 text-right">
                                <button
                                    onClick={() => toggleStatus(promo.id)}
                                    className="text-indigo-600 hover:text-indigo-900 text-sm"
                                >
                                    {promo.active ? 'Désactiver' : 'Activer'}
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default PromotionManagement;
