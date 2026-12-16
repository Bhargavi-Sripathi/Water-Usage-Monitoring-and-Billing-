import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './ResidentSignIn.css'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx"

function ResidentSignIn() {

    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')


    const handleLogin = async (e) => {

        e.preventDefault()

        setError('')

        try {

            const response = await fetch(
                '/api/auth/login/resident',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        email: email,
                        password: password
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {

                const errorMessage =
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        data?.error ||
                        'Invalid email or password'

                throw new Error(errorMessage)
            }

            localStorage.setItem(
                'resident',
                JSON.stringify(data)
            )

            if (data.token) {
                localStorage.setItem('residentToken', data.token)
            }

            navigate('/resident')

        } catch (err) {

            console.error(
                'Resident login error:',
                err
            )

            setError(
                err.message ||
                'Invalid email or password'
            )
        }
    }


    return (

        <div className="resident-signin-page">

            <div className="resident-signin-card">


                {/* LOGO */}

                <div
                    className="resident-signin-logo"
                    translate="no"
                >
                    W
                </div>


                {/* HEADING */}

                <h1>
                    Resident Sign In
                </h1>

                <p className="resident-signin-subtitle">
                    Sign in to access your Water Master dashboard
                </p>


                {/* ROLE SWITCH */}

                <div className="resident-signin-role-switch">

                    <button
                        type="button"
                        className="resident-role-option active"
                    >
                        Resident
                    </button>

                    <button
                        type="button"
                        className="resident-role-option"
                        onClick={() =>
                            navigate('/signin')
                        }
                    >
                        Community Admin
                    </button>

                </div>


                {/* FORM */}

                <form onSubmit={handleLogin}>

                    <label>
                        Email Address
                    </label>

                    <input
                        type="email"
                        placeholder="Enter your email"
                        value={email}
                        onChange={(e) =>
                            setEmail(e.target.value)
                        }
                        required
                    />


                    <label>
                        Password
                    </label>

                    <input
                        type="password"
                        placeholder="Enter your password"
                        value={password}
                        onChange={(e) =>
                            setPassword(e.target.value)
                        }
                        required
                    />


                    <button type="submit">
                        Sign In
                    </button>

                </form>


                {/* ERROR */}

                {error && (

                    <p className="error-message">
                        {error}
                    </p>

                )}


                {/* FOOTER */}

                <div className="resident-signin-footer">

                    <button
                        className="back-home"
                        onClick={() =>
                            navigate('/')
                        }
                    >
                        ← Back to Home
                    </button>


                </div>

            </div>

            <AIAssistant />

        </div>
    )
}

export default ResidentSignIn