import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import './ResidentSetPassword.css'

function ResidentSetPassword() {

    const navigate = useNavigate()
    const [searchParams] = useSearchParams()

    const token = searchParams.get('token')

    const [password, setPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')

    const [showPassword, setShowPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    // Used invitation link
    const [linkUsed, setLinkUsed] = useState(false)


    const handleSubmit = async (e) => {

        e.preventDefault()

        setMessage('')
        setError('')


        // Check token
        if (!token) {

            setError(
                'Invalid or missing invitation link.'
            )

            return
        }


        // Check passwords
        if (!password || !confirmPassword) {

            setError(
                'Please enter both passwords.'
            )

            return
        }


        if (password !== confirmPassword) {

            setError(
                'Passwords do not match.'
            )

            return
        }


        // Minimum 6 characters
        if (password.length < 6) {

            setError(
                'Password must contain at least 6 characters.'
            )

            return
        }


        setLoading(true)


        try {

            const response = await fetch(
                '/api/auth/set-password',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type':
                            'application/json'
                    },

                    body: JSON.stringify({

                        token: token,

                        password: password

                    })
                }
            )


            const text = await response.text()


            if (!response.ok) {

                // Invitation link was already used
                if (
                    text.toLowerCase().includes(
                        'invalid invitation token'
                    )
                ) {

                    setLinkUsed(true)

                    setError('')

                    return
                }


                throw new Error(
                    text ||
                    'Failed to set password'
                )
            }


            setMessage(
                'Password set successfully! You can now sign in.'
            )


            // Redirect to resident sign in
            setTimeout(() => {

                navigate('/signin')

            }, 2000)


        } catch (err) {

            console.error(
                'Set password error:',
                err
            )

            setError(
                err.message ||
                'Failed to set password'
            )

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className="set-password-page">

            <div className="set-password-card">

                {/* LOGO */}

                <div className="set-password-logo">

                    <div className="set-password-logo-icon"
                    translate="no">
                        W
                    </div>

                    <div>

                        <h2>
                            Water Master
                        </h2>

                        <span>
                            Resident Portal
                        </span>

                    </div>

                </div>


                {/* HEADING */}

                <div className="set-password-heading">

                    <span>
                        ACCOUNT ACTIVATION
                    </span>

                    <h1>
                        Set Your Password
                    </h1>

                    <p>
                        Create a password to activate your
                        Water Master resident account.
                    </p>

                </div>


                {/* PASSWORD FORM */}

                {!linkUsed && (

                    <form onSubmit={handleSubmit}>

                        <div className="set-password-group">

                            <label>
                                New Password
                            </label>

                            <div className="set-password-input-wrapper">

                                <input
                                    type={
                                        showPassword
                                            ? 'text'
                                            : 'password'
                                    }
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) =>
                                        setPassword(
                                            e.target.value
                                        )
                                    }
                                />

                                <button
                                    type="button"
                                    className="set-password-toggle"
                                    onClick={() =>
                                        setShowPassword(
                                            prev => !prev
                                        )
                                    }
                                    aria-label={
                                        showPassword
                                            ? 'Hide password'
                                            : 'Show password'
                                    }
                                >
                                    {showPassword
                                        ? '👁️‍'
                                        : '👁'
                                    }
                                </button>

                            </div>

                        </div>


                        <div className="set-password-group">

                            <label>
                                Confirm Password
                            </label>

                            <div className="set-password-input-wrapper">

                                <input
                                    type={
                                        showConfirmPassword
                                            ? 'text'
                                            : 'password'
                                    }
                                    placeholder="Confirm your password"
                                    value={confirmPassword}
                                    onChange={(e) =>
                                        setConfirmPassword(
                                            e.target.value
                                        )
                                    }
                                />

                                <button
                                    type="button"
                                    className="set-password-toggle"
                                    onClick={() =>
                                        setShowConfirmPassword(
                                            prev => !prev
                                        )
                                    }
                                    aria-label={
                                        showConfirmPassword
                                            ? 'Hide password'
                                            : 'Show password'
                                    }
                                >
                                    {showConfirmPassword
                                        ? '👁️‍'
                                        : '👁'
                                    }
                                </button>

                            </div>

                        </div>


                        {/* ERROR */}

                        {error && (

                            <div className="set-password-error">
                                {error}
                            </div>

                        )}


                        {/* SUCCESS */}

                        {message && (

                            <div className="set-password-success">
                                {message}
                            </div>

                        )}


                        <button
                            type="submit"
                            disabled={loading}
                        >

                            {loading
                                ? 'Setting Password...'
                                : 'Set Password'
                            }

                        </button>

                    </form>

                )}


                {/* ALREADY USED LINK */}

                {linkUsed && (

                    <div className="set-password-success">

                        This invitation link has already
                        been used. Your password has already
                        been set. Please sign in to access
                        your Resident Portal.

                    </div>

                )}


                {/* FOOTER */}

                <div className="set-password-footer">

                    Already have an account?

                    <button
                        type="button"
                        onClick={() =>
                            navigate('/signin')
                        }
                    >
                        Sign In
                    </button>

                </div>

            </div>

        </div>
    )
}

export default ResidentSetPassword