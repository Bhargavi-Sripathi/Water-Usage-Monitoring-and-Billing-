import { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import './ResetPassword.css'

function ResetPassword() {

    const navigate = useNavigate()
    const [searchParams] = useSearchParams()

    const token = searchParams.get('token')

    const [newPassword, setNewPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')

    const [showNewPassword, setShowNewPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)

    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)


    const handleResetPassword = async (e) => {

        e.preventDefault()

        setMessage('')
        setError('')


        if (!token) {

            setError(
                'Invalid or missing password reset link.'
            )

            return
        }


        if (!newPassword || !confirmPassword) {

            setError(
                'Please enter and confirm your new password.'
            )

            return
        }


        if (newPassword !== confirmPassword) {

            setError(
                'New password and confirm password do not match.'
            )

            return
        }


        setLoading(true)


        try {

            const response = await fetch(
                '/api/auth/reset-password',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        token: token,
                        newPassword: newPassword
                    })
                }
            )


            const responseText =
                await response.text()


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
                    'Unable to reset password.'
                )
            }


            setMessage(
                data?.message ||
                'Password has been reset successfully.'
            )

            setNewPassword('')
            setConfirmPassword('')


        } catch (err) {

            console.error(
                'Reset password error:',
                err
            )

            setError(
                err.message ||
                'Unable to reset password.'
            )

        } finally {

            setLoading(false)

        }
    }


    return (

        <div className="reset-password-page">

            <div className="reset-password-card">

                {/* LOGO */}

                <div
                    className="reset-password-logo"
                    translate="no"
                >
                    W
                </div>


                {/* HEADING */}

                <h1>
                    Reset Password
                </h1>

                <p className="reset-password-subtitle">
                    Create a new password for your
                    Water Master account.
                </p>


                {/* FORM */}

                <form onSubmit={handleResetPassword}>

                    {/* NEW PASSWORD */}

                    <label>
                        New Password
                    </label>

                    <div className="reset-password-input-wrapper">

                        <input
                            type={
                                showNewPassword
                                    ? 'text'
                                    : 'password'
                            }
                            placeholder="Enter new password"
                            value={newPassword}
                            onChange={(e) =>
                                setNewPassword(
                                    e.target.value
                                )
                            }
                            required
                        />

                        <button
                            type="button"
                            className="reset-password-toggle"
                            onClick={() =>
                                setShowNewPassword(
                                    !showNewPassword
                                )
                            }
                            aria-label={
                                showNewPassword
                                    ? 'Hide password'
                                    : 'Show password'
                            }
                        >
                            {showNewPassword
                                ? '👁️'
                                : '👁'
                            }
                        </button>

                    </div>


                    {/* CONFIRM PASSWORD */}

                    <label>
                        Confirm Password
                    </label>

                    <div className="reset-password-input-wrapper">

                        <input
                            type={
                                showConfirmPassword
                                    ? 'text'
                                    : 'password'
                            }
                            placeholder="Confirm new password"
                            value={confirmPassword}
                            onChange={(e) =>
                                setConfirmPassword(
                                    e.target.value
                                )
                            }
                            required
                        />

                        <button
                            type="button"
                            className="reset-password-toggle"
                            onClick={() =>
                                setShowConfirmPassword(
                                    !showConfirmPassword
                                )
                            }
                            aria-label={
                                showConfirmPassword
                                    ? 'Hide password'
                                    : 'Show password'
                            }
                        >
                            {showConfirmPassword
                                ? '👁️'
                                : '👁'
                            }
                        </button>

                    </div>


                    {/* RESET BUTTON */}

                    <button
                        type="submit"
                        className="reset-password-button"
                        disabled={loading}
                    >

                        {loading
                            ? 'Resetting Password...'
                            : 'Reset Password'
                        }

                    </button>

                </form>


                {/* SUCCESS */}

                {message && (

                    <div className="reset-password-success">

                        {message}

                        <button
                            type="button"
                            onClick={() =>
                                navigate('/signin')
                            }
                        >
                            Go to Sign In
                        </button>

                    </div>

                )}


                {/* ERROR */}

                {error && (

                    <p className="reset-password-error">
                        {error}
                    </p>

                )}


                {/* BACK */}

                {!message && (

                    <button
                        type="button"
                        className="reset-password-back"
                        onClick={() =>
                            navigate('/signin')
                        }
                    >
                        ← Back to Sign In
                    </button>

                )}

            </div>

        </div>
    )
}

export default ResetPassword