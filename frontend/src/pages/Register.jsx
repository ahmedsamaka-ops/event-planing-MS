import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate, Link } from 'react-router-dom';
import AuthService from '../services/auth.service';

const Register = () => {
    const { register, handleSubmit, watch, formState: { errors }, setError, clearErrors } = useForm();
    const [loading, setLoading] = useState(false);
    const [formError, setFormError] = useState('');
    const navigate = useNavigate();

    const password = watch('password');

    const onSubmit = async (data) => {
        setLoading(true);
        setFormError('');
        clearErrors();
        // Remove confirmPassword before sending
        const { confirmPassword: _, ...registerData } = data; // eslint-disable-line no-unused-vars
        try {
            await AuthService.register(registerData);
            navigate('/login');
        } catch (err) {
            const msg = err.response?.data?.message || 'Erreur lors de l\'inscription';
            // Handle specific field errors
            if (err.response?.status === 409 || (typeof msg === 'string' && msg.toLowerCase().includes('username'))) {
                setError('username', { type: 'manual', message: msg });
            } else if (err.response?.status === 409 || (typeof msg === 'string' && msg.toLowerCase().includes('email'))) {
                setError('email', { type: 'manual', message: msg });
            } else {
                setError('_global', { type: 'manual', message: msg });
                setFormError(msg);
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="register-container">
            <h2>Inscription</h2>
            {formError && <div className="error-message">{formError}</div>}
            {errors._global && <div className="error-message">{errors._global.message}</div>}            <form onSubmit={handleSubmit(onSubmit)}>
                <div className="form-group">
                    <label>Nom d'utilisateur</label>
                    <input
                        {...register('username', {
                            required: 'Le nom d\'utilisateur est requis',
                            minLength: { value: 3, message: 'Minimum 3 caractères' }
                        })}
                    />
                    {errors.username && <span>{errors.username.message}</span>}
                </div>

                <div className="form-group">
                    <label>Email</label>
                    <input
                        {...register('email', {
                            required: 'L\'email est requis',
                            pattern: {
                                value: /^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$/i,
                                message: "Adresse email invalide"
                            }
                        })}
                        type="email"
                    />
                    {errors.email && <span>{errors.email.message}</span>}
                </div>

                <div className="form-group">
                    <label>Mot de passe</label>
                    <input
                        {...register('password', {
                            required: 'Le mot de passe est requis',
                            minLength: { value: 6, message: 'Minimum 6 caractères' }
                        })}
                        type="password"
                    />
                    {errors.password && <span>{errors.password.message}</span>}
                </div>

                <div className="form-group">
                    <label>Confirmer le mot de passe</label>
                    <input
                        {...register('confirmPassword', {
                            required: 'Veuillez confirmer le mot de passe',
                            validate: value => value === password || "Les mots de passe ne correspondent pas"
                        })}
                        type="password"
                    />
                    {errors.confirmPassword && <span>{errors.confirmPassword.message}</span>}
                </div>

                <button type="submit" disabled={loading}>
                    {loading ? 'Inscription...' : 'S\'inscrire'}
                </button>
            </form>
            <p>Déjà un compte ? <Link to="/login">Se connecter</Link></p>
        </div>
    );
};

export default Register;
