import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './SignIn.css'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx"

function SignIn() {

    const navigate = useNavigate()

    const [role, setRole] = useState('admin')

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [showPassword, setShowPassword] = useState(false)


    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)


    const switchRole = (selectedRole) => {

        setRole(selectedRole)

        setEmail('')
        setPassword('')
        setMessage('')
        setError('')
    }


    const handleLogin = async (e) => {

        e.preventDefault()

        setMessage('')
        setError('')
        setLoading(true)

        try {

            const endpoint =
                role === 'admin'
                    ? '/api/auth/login/admin'
                    : '/api/auth/login/resident'


            const response = await fetch(
                endpoint,
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        email: email.trim(),
                        password: password
                    })
                }
            )


            const responseText = await response.text()

            console.log(
                `${role} login status:`,
                response.status
            )

            console.log(
                `${role} login response:`,
                responseText
            )


            let data = null

            try {

                data = responseText
                    ? JSON.parse(responseText)
                    : null

            } catch {

                data = responseText
            }


            if (!response.ok) {

                const errorMessage =
                    typeof data === 'object' &&
                    data !== null
                        ? data.message ||
                        data.error
                        : data

                throw new Error(
                    errorMessage ||
                    'Invalid email or password'
                )
            }


            // =========================
            // COMMUNITY ADMIN LOGIN
            // =========================

            if (role === 'admin') {

                localStorage.setItem(
                    'admin',
                    JSON.stringify(data)
                )

                // Store JWT token for protected Admin APIs
                if (data.token) {
                    localStorage.setItem(
                        'adminToken',
                        data.token
                    )
                }

                localStorage.setItem(
                    'adminName',
                    data.fullName || ''
                )

                localStorage.setItem(
                    'communityName',
                    data.community?.communityName ||
                    'Water Master'
                )

                setMessage(
                    'Admin login successful!'
                )

                navigate('/admin')
            }
                // =========================
                // RESIDENT LOGIN
            // =========================

            else {

                localStorage.setItem(
                    'resident',
                    JSON.stringify(data)
                )

                // Store JWT token for protected Resident APIs
                if (data.token) {
                    localStorage.setItem(
                        'residentToken',
                        data.token
                    )
                }

                localStorage.setItem(
                    'residentEmail',
                    data.email || ''
                )

                setMessage(
                    'Resident login successful!'
                )

                navigate('/resident')
            }


        } catch (err) {

            console.error(
                `${role} login error:`,
                err
            )

            setError(
                err.message ||
                'Invalid email or password'
            )

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className="signin-page">

            <div className="signin-container">


                {/* =================================
                    LEFT WEBSITE INFORMATION
                ================================= */}

                <div className="signin-info">

                    {/* LOGO */}

                    <div className="signin-brand">

                        <div
                            className="signin-brand-logo"
                            translate="no"
                        >
                            W
                        </div>

                        <div>
                            <h2>Water Master</h2>

                            <p>
                                Smart Community Water Management
                            </p>
                        </div>

                    </div>


                    {/* SMALL HEADING */}

                    <div className="signin-info-content">

                        <div className="signin-info-label">
                            SMART WATER MANAGEMENT
                        </div>


                        <h1>
                            Manage water smarter.
                            <br />
                            Live better.
                        </h1>


                        <p className="signin-description">
                            Water Master helps communities monitor
                            water usage, manage residents, simplify
                            billing, and keep track of water-related
                            activities from one platform.
                        </p>


                        {/* FEATURE BOX */}

                        <div className="signin-feature-box">

                            <div className="signin-check">
                                ✓
                            </div>

                            <div>

                                <h3>
                                    One platform for your community
                                </h3>

                                <p>
                                    Monitor water consumption and
                                    manage community activities from
                                    one place.
                                </p>

                            </div>

                        </div>


                        {/* FEATURES */}

                        <div className="signin-features">

                            <div>
                                ✓ Water Usage Monitoring
                            </div>

                            <div>
                                ✓ Smart Billing Management
                            </div>

                            <div>
                                ✓ Resident & Community Management
                            </div>

                        </div>

                    </div>

                </div>


                {/* =================================
                    RIGHT LOGIN SECTION
                ================================= */}

                <div className="signin-form-section">

                    <div className="signin-card">


                        {/* LOGO */}

                        <div
                            className="signin-logo"
                            translate="no"
                        >
                            💧
                        </div>


                        {/* HEADING */}

                        <h1>

                            {role === 'admin'
                                ? 'Community Admin Sign In'
                                : 'Resident Sign In'
                            }

                        </h1>


                        <p className="signin-subtitle">

                            {role === 'admin'
                                ? 'Sign in to manage your Water Master community'
                                : 'Sign in to access your Water Master dashboard'
                            }

                        </p>


                        {/* =================================
                            ROLE SWITCH
                        ================================= */}

                        <div className="signin-role-switch">

                            <button
                                type="button"
                                className={
                                    role === 'resident'
                                        ? 'active'
                                        : ''
                                }
                                onClick={() =>
                                    switchRole('resident')
                                }
                            >
                                Resident
                            </button>


                            <button
                                type="button"
                                className={
                                    role === 'admin'
                                        ? 'active'
                                        : ''
                                }
                                onClick={() =>
                                    switchRole('admin')
                                }
                            >
                                Community Admin
                            </button>

                        </div>


                        {/* FORM */}

                        <form onSubmit={handleLogin}>


                            {/* EMAIL */}

                            <label>
                                {role === 'admin'
                                    ? 'Admin Email Address'
                                    : 'Email Address'
                                }
                            </label>


                            <input
                                type="email"
                                placeholder={
                                    role === 'admin'
                                        ? 'Enter your admin email'
                                        : 'Enter your email'
                                }
                                value={email}
                                onChange={(e) =>
                                    setEmail(e.target.value)
                                }
                                required
                            />


                            {/* PASSWORD */}


                            <label>
                                Password
                            </label>

                            <div className="signin-password-wrapper">

                                <input
                                    type={
                                        showPassword
                                            ? 'text'
                                            : 'password'
                                    }
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) =>
                                        setPassword(e.target.value)
                                    }
                                    required
                                />

                                <button
                                    type="button"
                                    className="signin-password-toggle"
                                    onClick={() =>
                                        setShowPassword(!showPassword)
                                    }
                                    aria-label={
                                        showPassword
                                            ? 'Hide password'
                                            : 'Show password'
                                    }
                                >
                                    {showPassword
                                        ? '👁️‍️'
                                        : '👁'}
                                </button>

                            </div>

                            <div className="signin-forgot-password">

                                <button
                                    type="button"
                                    onClick={() =>
                                        navigate('/forgot-password')
                                    }
                                >
                                    Forgot Password?
                                </button>

                            </div>

                            {/* LOGIN BUTTON */}

                            <button
                                type="submit"
                                disabled={loading}
                            >

                                {loading
                                    ? 'Signing In...'
                                    : role === 'admin'
                                        ? 'Sign In as Community Admin'
                                        : 'Sign In as Resident'
                                }

                            </button>

                        </form>


                        {/* SUCCESS */}

                        {message && (

                            <p className="success-message">
                                {message}
                            </p>

                        )}


                        {/* ERROR */}

                        {error && (

                            <p className="error-message">
                                {error}
                            </p>

                        )}


                        {/* BACK HOME */}

                        <button
                            type="button"
                            className="back-home"
                            onClick={() =>
                                navigate('/')
                            }
                        >
                            ← Back to Home
                        </button>


                    </div>

                </div>

            </div>


            <AIAssistant />

        </div>
    )
}

export default SignIn