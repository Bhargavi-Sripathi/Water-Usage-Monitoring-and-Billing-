import { useEffect, useState } from 'react'
import AdminSidebar from './AdminSidebar'
import './AdminProfile.css'

function AdminProfile({ embedded = false }) {

    const [admin, setAdmin] = useState(null)

    const [showChangePassword, setShowChangePassword] = useState(false)
    const [currentPassword, setCurrentPassword] = useState('')
    const [newPassword, setNewPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')

    const [showCurrentPassword, setShowCurrentPassword] = useState(false)
    const [showNewPassword, setShowNewPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)

    const [passwordMessage, setPasswordMessage] = useState('')
    const [passwordLoading, setPasswordLoading] = useState(false)
    const [showEditProfile, setShowEditProfile] = useState(false)

    const [editFullName, setEditFullName] = useState('')
    const [editMobile, setEditMobile] = useState('')
    const [editCommunityName, setEditCommunityName] = useState('')

    const [editMessage, setEditMessage] = useState('')
    const [editLoading, setEditLoading] = useState(false)


    // =====================================================
    // LOAD ADMIN DETAILS
    // =====================================================

    useEffect(() => {

        const storedAdmin = localStorage.getItem('admin')

        if (storedAdmin) {

            try {

                setAdmin(JSON.parse(storedAdmin))

            } catch (error) {

                console.error(
                    'Unable to load admin details:',
                    error
                )

            }

        } else {

            setAdmin({
                fullName:
                    localStorage.getItem('adminName') ||
                    'Community Admin',

                email:
                    localStorage.getItem('adminEmail') ||
                    'Not available',

                mobile:
                    localStorage.getItem('adminMobile') ||
                    '',

                communityName:
                    localStorage.getItem('communityName') ||
                    'Not available',

                role: 'ADMIN'
            })

        }

    }, [])


    // =====================================================
    // ADMIN NAME
    // =====================================================

    const adminName =
        admin?.fullName ||
        admin?.name ||
        localStorage.getItem('adminName') ||
        'Community Admin'


    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    const handleChangePassword = async (e) => {

        e.preventDefault()

        setPasswordMessage('')

        if (!currentPassword || !newPassword || !confirmPassword) {
            setPasswordMessage('Please fill all password fields.')
            return
        }

        if (newPassword !== confirmPassword) {
            setPasswordMessage('New passwords do not match.')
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
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        email: adminEmail,
                        currentPassword: currentPassword,
                        newPassword: newPassword
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {

                throw new Error(
                    data?.message ||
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
                'Something went wrong.'
            )

        } finally {

            setPasswordLoading(false)

        }
    }


    // =====================================================
    // GET INITIAL
    // =====================================================

    const getInitial = (name) => {

        if (!name) {
            return 'A'
        }

        return name
            .trim()
            .charAt(0)
            .toUpperCase()
    }


    // =====================================================
    // ADMIN EMAIL
    // =====================================================

    const adminEmail =
        admin?.email ||
        localStorage.getItem('adminEmail') ||
        'Not available'


    // =====================================================
    // ADMIN MOBILE
    // =====================================================

    const adminMobile =
        admin?.mobile ||
        admin?.phone ||
        admin?.phoneNumber ||
        localStorage.getItem('adminMobile') ||
        'Not available'


    // =====================================================
    // COMMUNITY NAME
    // =====================================================

    const communityName =
        admin?.community?.communityName ||
        admin?.community?.name ||
        admin?.communityName ||
        localStorage.getItem('communityName') ||
        'Not available'

    const openEditProfile = () => {

        setEditFullName(admin?.fullName || admin?.name || '')
        setEditMobile(
            admin?.mobile ||
            admin?.phone ||
            admin?.phoneNumber ||
            ''
        )
        setEditCommunityName(
            admin?.community?.communityName ||
            admin?.community?.name ||
            admin?.communityName ||
            ''
        )

        setEditMessage('')
        setShowEditProfile(true)
    }
    const handleEditProfile = async (e) => {

        e.preventDefault()

        setEditMessage('')

        if (!editFullName.trim()) {
            setEditMessage('Full name is required.')
            return
        }

        if (!editMobile.trim()) {
            setEditMessage('Phone number is required.')
            return
        }

        if (!editCommunityName.trim()) {
            setEditMessage('Community name is required.')
            return
        }

        setEditLoading(true)

        try {

            const response = await fetch(
                '/api/auth/update-admin-profile',
                {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        email: adminEmail,
                        fullName: editFullName.trim(),
                        mobile: editMobile.trim(),
                        communityName: editCommunityName.trim()
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {
                throw new Error(
                    data?.message ||
                    'Unable to update profile.'
                )
            }

            const updatedAdmin = {
                ...admin,
                fullName: editFullName.trim(),
                mobile: editMobile.trim(),
                communityName: editCommunityName.trim(),

                community: admin?.community
                    ? {
                        ...admin.community,
                        communityName: editCommunityName.trim()
                    }
                    : admin?.community
            }

            setAdmin(updatedAdmin)

            localStorage.setItem(
                'admin',
                JSON.stringify(updatedAdmin)
            )

            localStorage.setItem(
                'adminName',
                editFullName.trim()
            )

            localStorage.setItem(
                'adminMobile',
                editMobile.trim()
            )

            localStorage.setItem(
                'communityName',
                editCommunityName.trim()
            )

            setEditMessage('Profile updated successfully!')

            setTimeout(() => {
                setShowEditProfile(false)
                setEditMessage('')
            }, 1200)

        } catch (error) {

            setEditMessage(
                error.message ||
                'Something went wrong.'
            )

        } finally {

            setEditLoading(false)

        }
    }

    return (

        <div className={`admin-profile-page ${embedded ? 'embedded-admin-profile-page' : ''}`}>

            {/* =================================================
                SIDEBAR
            ================================================= */}

            {!embedded && <AdminSidebar />}

            {/* =================================================
                MAIN
            ================================================= */}

            <main className="admin-profile-main">





                {/* =================================================
                    PROFILE CARD
                ================================================= */}

                <section className="admin-profile-card">


                    {/* =================================================
                        PROFILE TOP
                    ================================================= */}

                    <div className="profile-main-info">

                        <div className="large-profile-avatar">

                            {getInitial(adminName)}

                        </div>


                        <div className="profile-identity">

                            <h2>
                                {adminName}
                            </h2>

                            <p>
                                Community Admin
                            </p>

                        </div>


                        <button
                            className="edit-profile-btn"
                            type="button"
                            onClick={openEditProfile}
                        >
                            ✎ Edit Profile
                        </button>

                    </div>


                    {/* =================================================
                        PROFILE DETAILS
                    ================================================= */}

                    <div className="profile-details">


                        {/* FULL NAME */}

                        <div className="profile-detail">

                            <div className="detail-icon">
                                ♙
                            </div>

                            <div>

                                <span>
                                    FULL NAME
                                </span>

                                <strong>
                                    {adminName}
                                </strong>

                            </div>

                        </div>


                        {/* EMAIL */}

                        <div className="profile-detail">

                            <div className="detail-icon">
                                ✉
                            </div>

                            <div>

                                <span>
                                    EMAIL ADDRESS
                                </span>

                                <strong>
                                    {adminEmail}
                                </strong>

                            </div>

                        </div>


                        {/* PHONE */}

                        <div className="profile-detail">

                            <div className="detail-icon">
                                ☎
                            </div>

                            <div>

                                <span>
                                    PHONE NUMBER
                                </span>

                                <strong>
                                    {adminMobile}
                                </strong>

                            </div>

                        </div>


                        {/* COMMUNITY */}

                        <div className="profile-detail">

                            <div className="detail-icon">
                                ⌂
                            </div>

                            <div>

                                <span>
                                    COMMUNITY NAME
                                </span>

                                <strong>
                                    {communityName}
                                </strong>

                            </div>

                        </div>


                        {/* ROLE */}

                        <div className="profile-detail">

                            <div className="detail-icon">
                                ♙
                            </div>

                            <div>

                                <span>
                                    ROLE
                                </span>

                                <strong>
                                    Community Admin
                                </strong>

                            </div>

                        </div>


                        {/* ACCOUNT STATUS */}

                        <div className="profile-detail">

                            <div className="detail-icon status-icon">
                                ✓
                            </div>

                            <div>

                                <span>
                                    ACCOUNT STATUS
                                </span>

                                <strong className="active-status">

                                    <i></i>

                                    Active

                                </strong>

                            </div>

                        </div>

                    </div>


                    {/* =================================================
                        FOOTER
                    ================================================= */}

                    <div className="profile-card-footer">

                        <span>
                            Water Master Community Account
                        </span>

                        <button
                            className="change-password-btn"
                            type="button"
                            onClick={() => {
                                setShowChangePassword(true)
                                setPasswordMessage('')
                            }}
                        >
                            Change Password
                        </button>

                    </div>


                </section>


                {/* =================================================
                    CHANGE PASSWORD MODAL
                ================================================= */}

                {showChangePassword && (

                    <div className="password-modal-overlay">

                        <div className="password-modal">

                            {/* MODAL HEADER */}

                            <div className="password-modal-header">

                                <div>

                                    <p>
                                        ACCOUNT SECURITY
                                    </p>

                                    <h2>
                                        Change Password
                                    </h2>

                                </div>


                                <button
                                    type="button"
                                    className="password-modal-close"
                                    onClick={() => {

                                        setShowChangePassword(false)
                                        setPasswordMessage('')
                                        setCurrentPassword('')
                                        setNewPassword('')
                                        setConfirmPassword('')

                                    }}
                                >
                                    ×
                                </button>

                            </div>


                            {/* MODAL FORM */}

                            <form onSubmit={handleChangePassword}>

                                <div className="password-input-group">

                                    <label>
                                        Current Password
                                    </label>

                                    <div className="password-input-wrapper">

                                        <input
                                            type={
                                                showCurrentPassword
                                                    ? 'text'
                                                    : 'password'
                                            }
                                            value={currentPassword}
                                            onChange={(e) =>
                                                setCurrentPassword(e.target.value)
                                            }
                                            placeholder="Enter current password"
                                        />

                                        <button
                                            type="button"
                                            className="password-toggle"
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


                                <div className="password-input-group">

                                    <label>
                                        New Password
                                    </label>

                                    <div className="password-input-wrapper">

                                        <input
                                            type={
                                                showNewPassword
                                                    ? 'text'
                                                    : 'password'
                                            }
                                            value={newPassword}
                                            onChange={(e) =>
                                                setNewPassword(e.target.value)
                                            }
                                            placeholder="Enter new password"
                                        />

                                        <button
                                            type="button"
                                            className="password-toggle"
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
                                                ? '👁️‍'
                                                : '👁'}
                                        </button>

                                    </div>

                                </div>


                                <div className="password-input-group">

                                    <label>
                                        Confirm New Password
                                    </label>

                                    <div className="password-input-wrapper">

                                        <input
                                            type={
                                                showConfirmPassword
                                                    ? 'text'
                                                    : 'password'
                                            }
                                            value={confirmPassword}
                                            onChange={(e) =>
                                                setConfirmPassword(e.target.value)
                                            }
                                            placeholder="Confirm new password"
                                        />

                                        <button
                                            type="button"
                                            className="password-toggle"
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
                                                ? '👁️‍️'
                                                : '👁'}
                                        </button>

                                    </div>

                                </div>

                                {/* PASSWORD MESSAGE */}

                                {passwordMessage && (

                                    <p
                                        className={
                                            passwordMessage.includes(
                                                'successfully'
                                            )
                                                ? 'password-success'
                                                : 'password-error'
                                        }
                                    >
                                        {passwordMessage}
                                    </p>

                                )}


                                {/* MODAL BUTTONS */}

                                <div className="password-modal-actions">

                                    <button
                                        type="button"
                                        className="password-cancel-btn"
                                        onClick={() => {

                                            setShowChangePassword(false)
                                            setPasswordMessage('')
                                            setCurrentPassword('')
                                            setNewPassword('')
                                            setConfirmPassword('')

                                        }}
                                    >
                                        Cancel
                                    </button>


                                    <button
                                        type="submit"
                                        className="password-save-btn"
                                        disabled={passwordLoading}
                                    >
                                        {passwordLoading
                                            ? 'Changing...'
                                            : 'Change Password'
                                        }
                                    </button>

                                </div>

                            </form>

                        </div>

                    </div>

                )}

                {/* =================================================
    EDIT PROFILE MODAL
================================================= */}

                {showEditProfile && (

                    <div className="edit-profile-modal-overlay">

                        <div className="edit-profile-modal">

                            {/* MODAL HEADER */}

                            <div className="edit-profile-modal-header">

                                <div>

                                    <p>
                                        ACCOUNT DETAILS
                                    </p>

                                    <h2>
                                        Edit Profile
                                    </h2>

                                </div>


                                <button
                                    type="button"
                                    className="edit-profile-modal-close"
                                    onClick={() => {

                                        if (editLoading) return

                                        setShowEditProfile(false)
                                        setEditMessage('')

                                    }}
                                    disabled={editLoading}
                                >
                                    ×
                                </button>

                            </div>


                            {/* MODAL FORM */}

                            <form onSubmit={handleEditProfile}>

                                {/* FULL NAME */}

                                <div className="edit-profile-input-group">

                                    <label>
                                        Full Name
                                    </label>

                                    <input
                                        type="text"
                                        value={editFullName}
                                        onChange={(e) =>
                                            setEditFullName(e.target.value)
                                        }
                                        placeholder="Enter full name"
                                    />

                                </div>


                                {/* EMAIL */}

                                <div className="edit-profile-input-group">

                                    <label>
                                        Email Address
                                    </label>

                                    <input
                                        type="email"
                                        value={adminEmail}
                                        disabled
                                    />

                                </div>


                                {/* PHONE */}

                                <div className="edit-profile-input-group">

                                    <label>
                                        Phone Number
                                    </label>

                                    <input
                                        type="text"
                                        value={editMobile}
                                        onChange={(e) =>
                                            setEditMobile(e.target.value)
                                        }
                                        placeholder="Enter phone number"
                                    />

                                </div>


                                {/* COMMUNITY */}

                                <div className="edit-profile-input-group">

                                    <label>
                                        Community Name
                                    </label>

                                    <input
                                        type="text"
                                        value={editCommunityName}
                                        onChange={(e) =>
                                            setEditCommunityName(e.target.value)
                                        }
                                        placeholder="Enter community name"
                                    />

                                </div>


                                {/* MESSAGE */}

                                {editMessage && (

                                    <p
                                        className={
                                            editMessage.includes(
                                                'successfully'
                                            )
                                                ? 'edit-profile-success'
                                                : 'edit-profile-error'
                                        }
                                    >
                                        {editMessage}
                                    </p>

                                )}


                                {/* BUTTONS */}

                                <div className="edit-profile-modal-actions">

                                    <button
                                        type="button"
                                        className="edit-profile-cancel-btn"
                                        onClick={() => {

                                            if (editLoading) return

                                            setShowEditProfile(false)
                                            setEditMessage('')

                                        }}
                                        disabled={editLoading}
                                    >
                                        Cancel
                                    </button>


                                    <button
                                        type="submit"
                                        className="edit-profile-save-btn"
                                        disabled={editLoading}
                                    >
                                        {editLoading
                                            ? 'Saving...'
                                            : 'Save Changes'
                                        }
                                    </button>

                                </div>

                            </form>

                        </div>

                    </div>

                )}

            </main>

        </div>
    )
}

export default AdminProfile