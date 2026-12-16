import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './ForgotPassword.css'

function ForgotPassword() {

    const navigate = useNavigate()

    const [email, setEmail] = useState('')
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)


    const handleForgotPassword = async (e) => {

        e.preventDefault()

        setMessage('')
        setError('')
        setLoading(true)

        try {

            const response = await fetch(
                '/api/auth/forgot-password',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        email: email.trim()
                    })
                }
            )

            const responseText = await response.text()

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
                    'Unable to send password reset link'
                )
            }


            setMessage(
                data?.message ||
                'If an account exists with this email, a password reset link has been sent.'
            )

            setEmail('')

        } catch (err) {

            console.error(
                'Forgot password error:',
                err
            )

            setError(
                err.message ||
                'Unable to send password reset link'
            )

        } finally {

            setLoading(false)

        }
    }


    return (

        <div className="forgot-password-page">

            <div className="forgot-password-card">

                {/* LOGO */}

                <div
                    className="forgot-password-logo"
                    translate="no"
                >
                    W
                </div>


                {/* HEADING */}

                <h1>
                    Forgot Password?
                </h1>

                <p className="forgot-password-subtitle">
                    Enter your registered email address and
                    we will send you a password reset link.
                </p>


                {/* FORM */}

                <form onSubmit={handleForgotPassword}>

                    <label>
                        Email Address
                    </label>

                    <input
                        type="email"
                        placeholder="Enter your registered email"
                        value={email}
                        onChange={(e) =>
                            setEmail(e.target.value)
                        }
                        required
                    />


                    <button
                        type="submit"
                        disabled={loading}
                    >

                        {loading
                            ? 'Sending...'
                            : 'Send Reset Link'
                        }

                    </button>

                </form>


                {/* SUCCESS */}

                {message && (

                    <p className="forgot-password-success">
                        {message}
                    </p>

                )}


                {/* ERROR */}

                {error && (

                    <p className="forgot-password-error">
                        {error}
                    </p>

                )}


                {/* BACK TO SIGN IN */}

                <button
                    type="button"
                    className="forgot-password-back"
                    onClick={() =>
                        navigate('/signin')
                    }
                >
                    ← Back to Sign In
                </button>

            </div>

        </div>
    )
}

export default ForgotPassword