import React, { useState, useEffect } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import ClientService from '../services/client.service';

const UserProfile = () => {
    const { user } = useSelector(state => state.auth);
    const [isEditing, setIsEditing] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(false);
    const [formData, setFormData] = useState({
        firstName: '',
        lastName: '',
        email: ''
    });

    useEffect(() => {
        if (user) {
            setFormData({
                firstName: user.firstName || 'Client',
                lastName: user.lastName || 'Test',
                email: user.username || ''
            });
        }
    }, [user]);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
        setError(null);
        setSuccess(false);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError(null);
        setSuccess(false);

        try {
            await ClientService.updateProfile({
                nom: formData.lastName,
                prenom: formData.firstName
            });
            setSuccess(true);
            setIsEditing(false);

            // Auto-hide success message after 3 seconds
            setTimeout(() => setSuccess(false), 3000);
        } catch (err) {
            console.error("Erreur mise à jour profil:", err);
            setError(err.response?.data?.message || "Erreur lors de la mise à jour du profil.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div>
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-semibold">Mon Profil</h2>
                {!isEditing && (
                    <button
                        onClick={() => setIsEditing(true)}
                        className="text-indigo-600 hover:text-indigo-800"
                    >
                        Modifier
                    </button>
                )}
            </div>

            {success && (
                <div className="mb-4 p-3 bg-green-100 border border-green-200 text-green-700 rounded">
                    Profil mis à jour avec succès!
                </div>
            )}

            {error && (
                <div className="mb-4 p-3 bg-red-100 border border-red-200 text-red-700 rounded">
                    {error}
                </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
                <div>
                    <label className="block text-sm font-medium text-gray-700">Nom</label>
                    <input
                        type="text"
                        name="lastName"
                        value={formData.lastName}
                        onChange={handleChange}
                        disabled={!isEditing}
                        className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 disabled:bg-gray-100 p-2 border"
                    />
                </div>
                <div>
                    <label className="block text-sm font-medium text-gray-700">Prénom</label>
                    <input
                        type="text"
                        name="firstName"
                        value={formData.firstName}
                        onChange={handleChange}
                        disabled={!isEditing}
                        className="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 disabled:bg-gray-100 p-2 border"
                    />
                </div>
                <div>
                    <label className="block text-sm font-medium text-gray-700">Email</label>
                    <input
                        type="email"
                        name="email"
                        value={formData.email}
                        disabled={true}
                        className="mt-1 block w-full rounded-md border-gray-300 shadow-sm disabled:bg-gray-100 p-2 border text-gray-500"
                    />
                </div>

                {isEditing && (
                    <div className="flex space-x-3 pt-4">
                        <button
                            type="submit"
                            disabled={loading}
                            className={`bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-700 ${loading ? 'opacity-50 cursor-not-allowed' : ''}`}
                        >
                            {loading ? 'Enregistrement...' : 'Enregistrer'}
                        </button>
                        <button
                            type="button"
                            onClick={() => {
                                setIsEditing(false);
                                setError(null);
                                setSuccess(false);
                            }}
                            disabled={loading}
                            className="bg-gray-200 text-gray-800 px-4 py-2 rounded hover:bg-gray-300"
                        >
                            Annuler
                        </button>
                    </div>
                )}
            </form>
        </div>
    );
};

export default UserProfile;
