import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './MainAdmin.css'

function MainAdminLogin() {

    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [showPassword, setShowPassword] = useState(false)
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)
    const handleLogin = async (e) => {

        e.preventDefault()

        setError('')
        setLoading(true)

        try {

            const response = await fetch(
                '/api/auth/login/main-admin',
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        email,
                        password
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Invalid email or password'
                )
            }

            if (data.role !== 'MAIN_ADMIN') {
                throw new Error(
                    'This login is only for Main Admin'
                )
            }

            localStorage.setItem(
                'mainAdminToken',
                data.token
            )

            localStorage.setItem(
                'mainAdmin',
                JSON.stringify(data)
            )

            navigate('/main-admin')

        } catch (error) {

            setError(error.message)

        } finally {

            setLoading(false)

        }
    }

    return (

        <div className="main-admin-login-page">

            {/* LEFT SIDE */}

            <div className="main-admin-login-info">

                <div className="main-admin-login-brand">

                    <div className="main-admin-login-logo"
                         translate="no">
                        W
                    </div>

                    <div>
                        <h1>Water Master</h1>
                        <span>Smart Water Management</span>
                    </div>

                </div>


                <div className="main-admin-login-content">

                    <p className="main-admin-login-small-title">
                        MAIN ADMIN PORTAL
                    </p>

                    <h2>
                        Manage your entire
                        <br />
                        Water Master platform.
                    </h2>

                    <p className="main-admin-login-description">
                        Water Master is a smart water usage monitoring
                        and billing management platform designed to
                        simplify water management for communities,
                        administrators and residents.
                    </p>


                    <div className="main-admin-login-features">

                        <div className="main-admin-login-feature">

                            <div className="main-admin-feature-icon">
                                ◉
                            </div>

                            <div>
                                <strong>
                                    Platform Management
                                </strong>

                                <span>
                                    Monitor communities and users
                                    across the platform.
                                </span>
                            </div>

                        </div>


                        <div className="main-admin-login-feature">

                            <div className="main-admin-feature-icon">
                                ◌
                            </div>

                            <div>
                                <strong>
                                    Water Monitoring
                                </strong>

                                <span>
                                    Track platform-wide water
                                    consumption and usage.
                                </span>
                            </div>

                        </div>


                        <div className="main-admin-login-feature">

                            <div className="main-admin-feature-icon">
                                ₹
                            </div>

                            <div>
                                <strong>
                                    Billing & Reports
                                </strong>

                                <span>
                                    View billing information and
                                    platform reports.
                                </span>
                            </div>

                        </div>

                    </div>

                </div>


                <div className="main-admin-login-footer">
                    © 2026 Water Master
                </div>

            </div>


            {/* RIGHT SIDE */}

            <div className="main-admin-login-form-section">

                <div className="main-admin-login-card">

                    <div className="main-admin-login-card-header">

                        <div className="main-admin-login-card-icon"
                             translate="no">
                            W
                        </div>

                        <h2>
                            Welcome Back
                        </h2>

                        <p>
                            Sign in to your Main Admin account
                        </p>

                    </div>


                    <form onSubmit={handleLogin}>

                        <div className="main-admin-form-group">

                            <label>
                                Email
                            </label>

                            <div className="main-admin-input-wrapper">

                                <span>
                                    ✉
                                </span>

                                <input
                                    type="email"
                                    value={email}
                                    onChange={(e) =>
                                        setEmail(e.target.value)
                                    }
                                    placeholder="Enter your email"
                                    required
                                />

                            </div>

                        </div>

                        <div className="main-admin-form-group">

                            <label>
                                Password
                            </label>

                            <div className="main-admin-input-wrapper">

        <span>
            ●
        </span>

                                <input
                                    type={showPassword ? 'text' : 'password'}
                                    value={password}
                                    onChange={(e) =>
                                        setPassword(e.target.value)
                                    }
                                    placeholder="Enter your password"
                                    required
                                />

                                <button
                                    type="button"
                                    className="main-admin-password-toggle"
                                    onClick={() =>
                                        setShowPassword(!showPassword)
                                    }
                                    aria-label={
                                        showPassword
                                            ? 'Hide password'
                                            : 'Show password'
                                    }
                                >
                                    {showPassword ? '👁️‍' : '👁'}
                                </button>

                            </div>

                            <div className="main-admin-forgot-password">

                                <button
                                    type="button"
                                    onClick={() =>
                                        navigate('/forgot-password')
                                    }
                                >
                                    Forgot Password?
                                </button>

                            </div>

                        </div>


                        {error && (

                            <div className="main-admin-login-error">
                                {error}
                            </div>

                        )}


                        <button
                            type="submit"
                            className="main-admin-login-button"
                            disabled={loading}
                        >

                            {loading
                                ? 'Signing In...'
                                : 'Sign In'
                            }

                        </button>

                    </form>


                    <button
                        type="button"
                        className="main-admin-back-button"
                        onClick={() =>
                            navigate('/')
                        }
                    >
                        ← Back to Water Master
                    </button>

                </div>

            </div>

        </div>

    )
}

export default MainAdminLogin