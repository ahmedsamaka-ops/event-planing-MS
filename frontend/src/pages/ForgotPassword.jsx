import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router-dom';
import api from '../services/api';

const ForgotPassword = () => {
    const { register, handleSubmit, formState: { errors } } = useForm();
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');

    const onSubmit = async (data) => {
        setLoading(true);
        setError('');
        setMessage('');
        try {
            // Note: This endpoint might not be implemented in backend yet
            await api.post('/auth/forgot-password', data);
            setMessage('Si un compte existe avec cet email, un lien de réinitialisation vous a été envoyé.');
        } catch (err) {
            // For security reasons, usually we don't say if email exists or not, but for dev:
            setError(err.response?.data?.message || 'Erreur lors de la demande. Veuillez réessayer.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">
            <h2>Mot de passe oublié</h2>
            {message && <div className="success-message">{message}</div>}
            {error && <div className="error-message">{error}</div>}
            
            <form onSubmit={handleSubmit(onSubmit)}>
                <div className="form-group">
                    <label>Email</label>
                    <input
                        {...register('email', { required: 'L\'email est requis' })}
                        type="email"
                        placeholder="Entrez votre adresse email"
                    />
                    {errors.email && <span>{errors.email.message}</span>}
                </div>

                <button type="submit" disabled={loading}>
                    {loading ? 'Envoi...' : 'Envoyer le lien'}
                </button>
            </form>
            <p>
                <Link to="/login">Retour à la connexion</Link>
            </p>
        </div>
    );
};

export default ForgotPassword;
