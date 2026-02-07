import React, { useState } from 'react';

const PromotionManagement = () => {
    const [promotions, setPromotions] = useState([
        { id: 1, code: 'SUMMER2024', discount: 15, eventValid: 'All', active: true },
        { id: 2, code: 'WELCOME10', discount: 10, eventValid: 'New Users', active: true }
    ]);
    const [showForm, setShowForm] = useState(false);

    const toggleStatus = (id) => {
        setPromotions(promotions.map(p =>
            p.id === id ? { ...p, active: !p.active } : p
        ));
    };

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
                <div className="bg-purple-50 p-6 rounded mb-6 border border-purple-100">
                    <h3 className="font-bold mb-4">Créer un code promo</h3>
                    {/* Form inputs would go here */}
                    <div className="grid grid-cols-2 gap-4 mb-4">
                        <input type="text" placeholder="Code (ex: SUPERPROMO)" className="p-2 border rounded" />
                        <input type="number" placeholder="Réduction (%)" className="p-2 border rounded" />
                    </div>
                    <div className="flex justify-end space-x-2">
                        <button onClick={() => setShowForm(false)} className="px-3 py-1 bg-gray-300 rounded">Annuler</button>
                        <button onClick={() => setShowForm(false)} className="px-3 py-1 bg-purple-600 text-white rounded">Créer</button>
                    </div>
                </div>
            )}

            <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                    <tr>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Code</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Réduction</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Validité</th>
                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Statut</th>
                        <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
                    </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                    {promotions.map((promo) => (
                        <tr key={promo.id}>
                            <td className="px-6 py-4 font-mono font-bold text-indigo-600">{promo.code}</td>
                            <td className="px-6 py-4">{promo.discount}%</td>
                            <td className="px-6 py-4 text-sm text-gray-500">{promo.eventValid}</td>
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
