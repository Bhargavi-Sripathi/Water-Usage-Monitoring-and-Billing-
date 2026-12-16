import { useState } from 'react'
import './ResidentProfile.css'
import AIAssistant from './components/AIAssistant/AIAssistant.jsx'

function ResidentProfile() {

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const [showChangePassword, setShowChangePassword] =
        useState(false)

    const [currentPassword, setCurrentPassword] =
        useState('')

    const [newPassword, setNewPassword] =
        useState('')

    const [confirmPassword, setConfirmPassword] =
        useState('')

    const [showCurrentPassword, setShowCurrentPassword] =
        useState(false)

    const [showNewPassword, setShowNewPassword] =
        useState(false)

    const [showConfirmPassword, setShowConfirmPassword] =
        useState(false)


    const [passwordMessage, setPasswordMessage] =
        useState('')

    const [passwordLoading, setPasswordLoading] =
        useState(false)


    const getInitial = (name) => {

        if (!name) return 'R'

        return name.charAt(0).toUpperCase()
    }


    /* ================================
       CHANGE PASSWORD
    ================================= */

    const handleChangePassword = async () => {

        setPasswordMessage('')

        if (
            !currentPassword ||
            !newPassword ||
            !confirmPassword
        ) {
            setPasswordMessage(
                'Please fill all password fields.'
            )
            return
        }

        if (newPassword !== confirmPassword) {

            setPasswordMessage(
                'New password and confirm password do not match.'
            )

            return
        }

        if (newPassword.length < 6) {

            setPasswordMessage(
                'New password must be at least 6 characters.'
            )

            return
        }

        if (currentPassword === newPassword) {

            setPasswordMessage(
                'New password must be different from current password.'
            )

            return
        }

        setPasswordLoading(true)

        try {

            const response = await fetch(
                '/api/auth/change-password',
                {
                    method: 'PUT',

                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${localStorage.getItem('residentToken')}`
                    },

                    body: JSON.stringify({
                        email: resident?.email,
                        currentPassword:
                        currentPassword,
                        newPassword:
                        newPassword
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {

                throw new Error(
                    data.message ||
                    'Unable to change password.'
                )
            }

            setPasswordMessage(
                'Password changed successfully!'
            )

            setCurrentPassword('')
            setNewPassword('')
            setConfirmPassword('')

            setTimeout(() => {

                setShowChangePassword(false)
                setPasswordMessage('')

            }, 1500)

        } catch (error) {

            setPasswordMessage(
                error.message ||
                'Unable to change password.'
            )

        } finally {

            setPasswordLoading(false)

        }
    }


    /* ================================
       CLOSE PASSWORD MODAL
    ================================= */

    const closePasswordModal = () => {

        if (passwordLoading) return

        setShowChangePassword(false)

        setCurrentPassword('')
        setNewPassword('')
        setConfirmPassword('')
        setPasswordMessage('')
    }


    return (
        <>
            {/* =====================================================
                PROFILE CARD
            ===================================================== */}

            <section className="resident-profile-card">

                {/* PROFILE MAIN INFO */}

                <div className="resident-profile-main-info">

                    <div className="resident-large-avatar">
                        {getInitial(resident?.fullName)}
                    </div>


                    <div className="resident-profile-identity">

                        <h2>
                            {resident?.fullName || 'Resident'}
                        </h2>

                        <p>
                            Resident
                        </p>

                    </div>

                </div>


                {/* =================================================
                    DETAILS
                ================================================= */}

                <div className="resident-profile-details">

                    {/* FULL NAME */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ♙
                        </div>

                        <div>

                            <span>
                                FULL NAME
                            </span>

                            <strong>
                                {resident?.fullName || '--'}
                            </strong>

                        </div>

                    </div>


                    {/* EMAIL */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ✉
                        </div>

                        <div>

                            <span>
                                EMAIL ADDRESS
                            </span>

                            <strong>
                                {resident?.email || '--'}
                            </strong>

                        </div>

                    </div>


                    {/* PHONE */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ☎
                        </div>

                        <div>

                            <span>
                                PHONE NUMBER
                            </span>

                            <strong>
                                {resident?.mobile || '--'}
                            </strong>

                        </div>

                    </div>


                    {/* FLAT NUMBER */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ⌂
                        </div>

                        <div>

                            <span>
                                FLAT NUMBER
                            </span>

                            <strong>
                                {resident?.flatNumber || '--'}
                            </strong>

                        </div>

                    </div>


                    {/* METER NUMBER */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ▣
                        </div>

                        <div>

                            <span>
                                METER NUMBER
                            </span>

                            <strong>
                                {resident?.meterNumber || '--'}
                            </strong>

                        </div>

                    </div>


                    {/* ACCOUNT STATUS */}

                    <div className="resident-detail">

                        <div className="resident-detail-icon">
                            ✓
                        </div>

                        <div>

                            <span>
                                ACCOUNT STATUS
                            </span>

                            <strong className="resident-active-status">

                                <i></i>

                                {resident?.enabled
                                    ? 'Active'
                                    : 'Inactive'}

                            </strong>

                        </div>

                    </div>

                </div>


                {/* =================================================
                    FOOTER
                ================================================= */}

                <div className="resident-profile-footer">

                    <span>
                        Water Master Resident Account
                    </span>

                    <button
                        className="resident-change-password-btn"
                        onClick={() => {

                            setPasswordMessage('')

                            setShowChangePassword(true)

                        }}
                    >
                        Change Password
                    </button>

                </div>

            </section>


            {/* =====================================================
                CHANGE PASSWORD MODAL
            ===================================================== */}

            {showChangePassword && (

                <div
                    className="resident-password-modal-overlay"
                    onClick={(e) => {

                        if (
                            e.target === e.currentTarget &&
                            !passwordLoading
                        ) {
                            closePasswordModal()
                        }

                    }}
                >

                    <div className="resident-password-modal">

                        {/* MODAL HEADER */}

                        <div className="resident-password-modal-header">

                            <div>

                                <h2>
                                    Change Password
                                </h2>

                                <p>
                                    Update your account password
                                </p>

                            </div>


                            <button
                                className="resident-password-modal-close"
                                onClick={closePasswordModal}
                                disabled={passwordLoading}
                            >
                                ×
                            </button>

                        </div>


                        {/* MODAL BODY */}

                        <div className="resident-password-modal-body">

                            <div className="resident-password-field">

                                <label>
                                    Current Password
                                </label>

                                <div className="resident-password-input-wrapper">

                                    <input
                                        type={
                                            showCurrentPassword
                                                ? 'text'
                                                : 'password'
                                        }
                                        placeholder="Enter current password"
                                        value={currentPassword}
                                        onChange={(e) =>
                                            setCurrentPassword(
                                                e.target.value
                                            )
                                        }
                                    />

                                    <button
                                        type="button"
                                        className="resident-password-toggle"
                                        onClick={() =>
                                            setShowCurrentPassword(
                                                !showCurrentPassword
                                            )
                                        }
                                        aria-label={
                                            showCurrentPassword
                                                ? 'Hide password'
                                                : 'Show password'
                                        }
                                    >
                                        {showCurrentPassword
                                            ? '👁️‍'
                                            : '👁'}
                                    </button>

                                </div>

                            </div>



                            <div className="resident-password-field">

                                <label>
                                    New Password
                                </label>

                                <div className="resident-password-input-wrapper">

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
                                    />

                                    <button
                                        type="button"
                                        className="resident-password-toggle"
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
                                            ? '👁️️'
                                            : '👁'}
                                    </button>

                                </div>

                            </div>

                            <div className="resident-password-field">

                                <label>
                                    Confirm New Password
                                </label>

                                <div className="resident-password-input-wrapper">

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
                                    />

                                    <button
                                        type="button"
                                        className="resident-password-toggle"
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
                                            ? '👁️️'
                                            : '👁'}
                                    </button>

                                </div>

                            </div>


                            {passwordMessage && (

                                <div
                                    className={
                                        passwordMessage.includes(
                                            'successfully'
                                        )
                                            ? 'resident-password-message success'
                                            : 'resident-password-message error'
                                    }
                                >
                                    {passwordMessage}
                                </div>

                            )}

                        </div>


                        {/* MODAL FOOTER */}

                        <div className="resident-password-modal-actions">

                            <button
                                className="resident-password-cancel-btn"
                                onClick={closePasswordModal}
                                disabled={passwordLoading}
                            >
                                Cancel
                            </button>


                            <button
                                className="resident-password-submit-btn"
                                onClick={handleChangePassword}
                                disabled={passwordLoading}
                            >
                                {passwordLoading
                                    ? 'Changing...'
                                    : 'Change Password'}
                            </button>

                        </div>

                    </div>

                </div>

            )}


            <AIAssistant />
        </>
    )
}

export default ResidentProfile