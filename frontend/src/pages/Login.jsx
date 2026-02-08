import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate, Link } from 'react-router-dom';
import AuthService from '../services/auth.service';

const Login = () => {
    const { register, handleSubmit, formState: { errors } } = useForm();
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const navigate = useNavigate();

    const onSubmit = async (data) => {
        setLoading(true);
        setError('');
        try {
            // AuthService handles payload mapping and storage choice
            await AuthService.login(data);
            navigate('/');
        } catch (err) {
            setError(err.response?.data?.message || 'Identifiants invalides');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-container">
            <h2>Connexion</h2>
            {error && <div className="error-message">{error}</div>}
            <form onSubmit={handleSubmit(onSubmit)}>
                <div className="form-group">
                    <label>Email</label>
                    <input
                        {...register('email', { required: 'L\'email est requis' })}
                        type="email"
                    />
                    {errors.email && <span>{errors.email.message}</span>}
                </div>

                <div className="form-group">
                    <label>Mot de passe</label>
                    <input
                        {...register('password', { required: 'Le mot de passe est requis' })}
                        type="password"
                    />
                    {errors.password && <span>{errors.password.message}</span>}
                </div>

                <div className="form-options">
                    <label>
                        <input type="checkbox" {...register('rememberMe')} /> Se souvenir de moi
                    </label>
                    <Link to="/forgot-password">Mot de passe oublié ?</Link>
                </div>

                <button type="submit" disabled={loading}>
                    {loading ? 'Connexion...' : 'Se connecter'}
                </button>
            </form>
            <p>Pas encore de compte ? <Link to="/register">S'inscrire</Link></p>
        </div>
    );
};

export default Login;
