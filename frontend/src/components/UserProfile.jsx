import React, { useState, useEffect } from 'react';
import AuthService from '../services/auth.service';
import ClientService from '../services/client.service';

const UserProfile = () => {
    const [user, setUser] = useState(null);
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
        const currentUser = AuthService.getCurrentUser();
        setUser(currentUser);
        if (currentUser) {
            setFormData({
                firstName: currentUser.firstName || '',
                lastName: currentUser.lastName || '',
                email: currentUser.email || currentUser.username || ''
            });
        }
    }, []);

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
        <div className="user-profile">
            <div className="profile-header">
                <div className="profile-avatar">
                    {user?.firstName?.charAt(0)?.toUpperCase() || user?.username?.charAt(0)?.toUpperCase() || 'U'}
                </div>
                <div className="profile-info">
                    <h2>{user?.firstName} {user?.lastName}</h2>
                    <p>{user?.email || user?.username}</p>
                    <p style={{ fontSize: '13px', color: '#667eea', fontWeight: '600' }}>
                        {user?.roles?.join(', ') || 'ROLE_CLIENT'}
                    </p>
                </div>
                <div className="profile-actions">
                    {!isEditing && (
                        <button onClick={() => setIsEditing(true)} className="btn-secondary">
                            ✏️ Modifier
                        </button>
                    )}
                </div>
            </div>

            {success && (
                <div className="success-message">
                    ✓ Profil mis à jour avec succès!
                </div>
            )}

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            <form onSubmit={handleSubmit}>
                <div className="form-group">
                    <label>Nom</label>
                    <input
                        type="text"
                        name="lastName"
                        value={formData.lastName}
                        onChange={handleChange}
                        disabled={!isEditing}
                    />
                </div>
                <div className="form-group">
                    <label>Prénom</label>
                    <input
                        type="text"
                        name="firstName"
                        value={formData.firstName}
                        onChange={handleChange}
                        disabled={!isEditing}
                    />
                </div>
                <div className="form-group">
                    <label>Email</label>
                    <input
                        type="email"
                        name="email"
                        value={formData.email}
                        disabled={true}
                        style={{ opacity: '0.6', cursor: 'not-allowed' }}
                    />
                    <span style={{ color: '#718096', fontSize: '12px' }}>L'email ne peut pas être modifié</span>
                </div>

                {isEditing && (
                    <div style={{ display: 'flex', gap: '12px', marginTop: '20px' }}>
                        <button
                            type="submit"
                            disabled={loading}
                            className="btn-primary"
                        >
                            {loading ? 'Enregistrement...' : '💾 Enregistrer'}
                        </button>
                        <button
                            type="button"
                            onClick={() => {
                                setIsEditing(false);
                                setError(null);
                                setSuccess(false);
                            }}
                            disabled={loading}
                            className="btn-secondary"
                        >
                            ✖ Annuler
                        </button>
                    </div>
                )}
            </form>
        </div>
    );
};

export default UserProfile;
