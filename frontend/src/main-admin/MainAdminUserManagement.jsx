import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function MainAdminUserManagement() {

    const navigate = useNavigate()

    const [communities, setCommunities] = useState([])
    const [communityAdmins, setCommunityAdmins] = useState([])
    const [residents, setResidents] = useState([])

    const [selectedCommunity, setSelectedCommunity] = useState(null)

    const [pendingRegistrations, setPendingRegistrations] = useState([])
    const [selectedRegistration, setSelectedRegistration] = useState(null)

    const [registrationDetailLoading, setRegistrationDetailLoading] = useState(false)

    const [showRejectModal, setShowRejectModal] = useState(false)
    const [rejectionReason, setRejectionReason] = useState('')

    const [search, setSearch] = useState('')
    const [statusFilter, setStatusFilter] = useState('All')
    const [sortBy, setSortBy] = useState('Community')
    const [sortAsc, setSortAsc] = useState(true)

    const [loading, setLoading] = useState(true)
    const [detailLoading, setDetailLoading] = useState(false)
    const [error, setError] = useState('')

    const token =
        localStorage.getItem('mainAdminToken')


    // =========================================================
    // LOAD COMMUNITIES
    // =========================================================
    const loadCommunities = async () => {
        try {
            setLoading(true)
            setError('')

            const token =
                localStorage.getItem('mainAdminToken')

            const headers = {
                Authorization: `Bearer ${token}`
            }

            const [
                communitiesResponse,
                adminsResponse,
                residentsResponse
            ] = await Promise.all([
                fetch(
                    '/api/auth/main-admin/communities',
                    { headers }
                ),
                fetch(
                    '/api/auth/main-admin/community-admins',
                    { headers }
                ),
                fetch(
                    '/api/auth/main-admin/residents',
                    { headers }
                )
            ])

            const communitiesData =
                await communitiesResponse.json()

            const adminsData =
                await adminsResponse.json()

            const residentsData =
                await residentsResponse.json()

            if (!communitiesResponse.ok) {
                throw new Error(
                    communitiesData.message ||
                    'Unable to load communities'
                )
            }

            if (!adminsResponse.ok) {
                throw new Error(
                    adminsData.message ||
                    'Unable to load community admins'
                )
            }

            if (!residentsResponse.ok) {
                throw new Error(
                    residentsData.message ||
                    'Unable to load residents'
                )
            }

            setCommunities(
                Array.isArray(communitiesData)
                    ? communitiesData
                    : []
            )

            setCommunityAdmins(
                Array.isArray(adminsData)
                    ? adminsData
                    : []
            )

            setResidents(
                Array.isArray(residentsData)
                    ? residentsData
                    : []
            )

        } catch (error) {
            console.error(
                'Error loading community management:',
                error
            )

            setError(
                error.message ||
                'Unable to load communities'
            )

        } finally {
            setLoading(false)
        }
    }

    // =========================================================
// LOAD PENDING ADMIN REGISTRATIONS
// =========================================================

    const loadPendingRegistrations = async () => {

        try {

            const token =
                localStorage.getItem('mainAdminToken')

            const response = await fetch(
                '/api/auth/main-admin/admin-registration-requests',
                {
                    method: 'GET',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            const data =
                await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Unable to load pending registrations'
                )
            }

            setPendingRegistrations(
                Array.isArray(data)
                    ? data.filter(
                        request =>
                            String(request.status || '')
                                .toUpperCase() === 'PENDING'
                    )
                    : []
            )

        } catch (error) {

            console.error(
                'Error loading pending registrations:',
                error
            )

            setError(
                error.message ||
                'Unable to load pending registrations'
            )
        }
    }


    // =========================================================
// OPEN ADMIN REGISTRATION DETAILS
// =========================================================

    const openRegistrationDetails = async (registration) => {

        try {

            setRegistrationDetailLoading(true)
            setError('')

            const response = await fetch(
                `/api/auth/main-admin/admin-registration-requests/${registration.id}`,
                {
                    method: 'GET',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )

            const data =
                await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Unable to load registration details'
                )
            }

            setSelectedRegistration(data)

        } catch (error) {

            console.error(
                'Registration details error:',
                error
            )

            setError(
                error.message ||
                'Unable to load registration details'
            )

        } finally {

            setRegistrationDetailLoading(false)

        }
    }


    // =========================================================
// VIEW / DOWNLOAD GOVERNMENT ID
// =========================================================

    const handleGovernmentIdDocument = async () => {

        try {

            const response = await fetch(
                `/api/auth/main-admin/admin-registration-requests/${selectedRegistration.id}/government-id`,
                {
                    method: 'GET',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Unable to open Government ID document'
                )
            }

            const blob =
                await response.blob()

            const url =
                window.URL.createObjectURL(blob)

            window.open(
                url,
                '_blank',
                'noopener,noreferrer'
            )

        } catch (error) {

            console.error(error)

            setError(
                error.message
            )
        }
    }


// =========================================================
// VIEW / DOWNLOAD COMMUNITY PROOF
// =========================================================

    const handleCommunityProofDocument = async () => {

        try {

            const response = await fetch(
                `/api/auth/main-admin/admin-registration-requests/${selectedRegistration.id}/community-proof`,
                {
                    method: 'GET',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Unable to open Community Proof document'
                )
            }

            const blob =
                await response.blob()

            const url =
                window.URL.createObjectURL(blob)

            window.open(
                url,
                '_blank',
                'noopener,noreferrer'
            )

        } catch (error) {

            console.error(error)

            setError(
                error.message
            )
        }
    }


    // =========================================================
// APPROVE ADMIN REGISTRATION
// =========================================================

    const handleApproveRegistration = async () => {

        if (!selectedRegistration) {
            return
        }

        const confirmed =
            window.confirm(
                `Approve registration for ${selectedRegistration.fullName}?`
            )

        if (!confirmed) {
            return
        }

        try {

            setError('')

            const response = await fetch(
                `/api/auth/main-admin/admin-registration-requests/${selectedRegistration.id}/approve`,
                {
                    method: 'PUT',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )

            const data =
                await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Unable to approve registration'
                )
            }

            alert(
                'Community Admin registration approved successfully.'
            )

            setSelectedRegistration(null)

            await loadPendingRegistrations()
            await loadCommunities()

        } catch (error) {

            console.error(
                'Approve registration error:',
                error
            )

            setError(
                error.message ||
                'Unable to approve registration'
            )
        }
    }



    // =========================================================
// REJECT ADMIN REGISTRATION
// =========================================================

    const handleRejectRegistration = async () => {

        if (!selectedRegistration) {
            return
        }

        if (!rejectionReason.trim()) {

            alert(
                'Please provide a rejection reason.'
            )

            return
        }

        try {

            setError('')

            const response = await fetch(
                `/api/auth/main-admin/admin-registration-requests/${selectedRegistration.id}/reject`,
                {
                    method: 'PUT',
                    headers: {
                        Authorization:
                            `Bearer ${token}`,
                        'Content-Type':
                            'application/json'
                    },
                    body: JSON.stringify({
                        rejectionReason:
                            rejectionReason.trim()
                    })
                }
            )

            const data =
                await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Unable to reject registration'
                )
            }

            alert(
                'Community Admin registration rejected.'
            )

            setShowRejectModal(false)
            setRejectionReason('')
            setSelectedRegistration(null)

            await loadPendingRegistrations()

        } catch (error) {

            console.error(
                'Reject registration error:',
                error
            )

            setError(
                error.message ||
                'Unable to reject registration'
            )
        }
    }

    // =========================================================
    // LOAD COMMUNITY DETAILS
    // =========================================================

    const openCommunity = async (community) => {

        try {

            setDetailLoading(true)
            setError('')

            const [
                adminsResponse,
                residentsResponse
            ] = await Promise.all([

                fetch(
                    '/api/auth/main-admin/community-admins',
                    {
                        method: 'GET',
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                ),

                fetch(
                    '/api/auth/main-admin/residents',
                    {
                        method: 'GET',
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

            ])


            const adminsData =
                await adminsResponse.json()

            const residentsData =
                await residentsResponse.json()


            if (!adminsResponse.ok) {
                throw new Error(
                    adminsData.message ||
                    'Unable to load community admins'
                )
            }


            if (!residentsResponse.ok) {
                throw new Error(
                    residentsData.message ||
                    'Unable to load residents'
                )
            }


            setCommunityAdmins(
                adminsData.filter(
                    admin =>
                        admin.community?.id === community.id
                )
            )


            setResidents(
                residentsData.filter(
                    resident =>
                        resident.community?.id === community.id
                )
            )


            setSelectedCommunity(community)

        } catch (error) {

            console.error(
                'Load community details error:',
                error
            )

            setError(error.message)

        } finally {

            setDetailLoading(false)

        }
    }


    useEffect(() => {

        loadCommunities()
        loadPendingRegistrations()

    }, [])

    // =========================================================
    // BLOCK / UNBLOCK
    // =========================================================


    const handleBlockUnblock = async (
        communityId,
        blocked
    ) => {

        const action =
            blocked
                ? 'unblock'
                : 'block'

        const confirmed =
            window.confirm(
                blocked
                    ? 'Are you sure you want to unblock this community?'
                    : 'Are you sure you want to block this community?'
            )

        if (!confirmed) {
            return
        }

        try {

            setError('')

            const response = await fetch(
                `/api/auth/main-admin/community/${communityId}/${action}`,
                {
                    method: 'PUT',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )

            const data =
                await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    `Unable to ${action} community`
                )
            }

            await loadCommunities()

            if (
                selectedCommunity &&
                selectedCommunity.id === communityId
            ) {

                setSelectedCommunity({
                    ...selectedCommunity,
                    blocked:
                        action === 'block'
                })
            }

        } catch (error) {

            console.error(
                'Block/unblock error:',
                error
            )

            setError(
                error.message
            )

        }
    }

    // =========================================================
    // DELETE COMMUNITY
    // =========================================================

    const handleDeleteCommunity = async () => {

        if (!selectedCommunity) {
            return
        }


        const confirmed =
            window.confirm(
                `Are you sure you want to permanently delete "${selectedCommunity.communityName}"?`
            )


        if (!confirmed) {
            return
        }


        try {

            setError('')


            const response = await fetch(
                `/api/auth/main-admin/community/${selectedCommunity.id}`,
                {
                    method: 'DELETE',
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            )


            const data =
                await response.json()


            if (!response.ok) {
                throw new Error(
                    data.message ||
                    'Unable to delete community'
                )
            }


            setSelectedCommunity(null)
            setCommunityAdmins([])
            setResidents([])

            await loadCommunities()


        } catch (error) {

            console.error(
                'Delete community error:',
                error
            )

            setError(error.message)

        }

    }


    // =========================================================
    // FILTER + SORT
    // =========================================================


    const filteredCommunities = communities
        .filter((community) => {

            const searchText =
                search.toLowerCase().trim()

            const admin =
                communityAdmins.find(
                    (a) =>
                        String(a.community?.id) ===
                        String(community.id)
                )

            const communityName =
                String(
                    community.communityName || ''
                ).toLowerCase()

            const adminName =
                String(
                    admin?.fullName || ''
                ).toLowerCase()

            const adminEmail =
                String(
                    admin?.email || ''
                ).toLowerCase()

            const matchesSearch =
                searchText === '' ||
                communityName.includes(searchText) ||
                adminName.includes(searchText) ||
                adminEmail.includes(searchText)

            const matchesStatus =
                statusFilter === 'All' ||
                (
                    statusFilter === 'Active' &&
                    !community.blocked
                ) ||
                (
                    statusFilter === 'Blocked' &&
                    community.blocked
                )

            return (
                matchesSearch &&
                matchesStatus
            )
        })
        .sort((a, b) => {

            if (sortBy === 'Community') {

                const result =
                    String(
                        a.communityName || ''
                    ).localeCompare(
                        String(
                            b.communityName || ''
                        )
                    )

                return sortAsc
                    ? result
                    : -result
            }

            return 0
        })

    // =========================================================
    // LOADING
    // =========================================================

    if (loading) {

        return (
            <div className="main-admin-content">

                <div className="main-admin-loading">

                    Loading communities...

                </div>

            </div>
        )

    }


    // =========================================================
    // COMMUNITY DETAIL PAGE
    // =========================================================

    if (selectedCommunity) {

        const admin =
            communityAdmins[0]


        return (

            <div className="main-admin-content">

                {error && (
                    <div className="main-admin-error">
                        {error}
                    </div>
                )}


                <button
                    className="community-back-button"
                    onClick={async () => {
                        setSelectedCommunity(null)
                        await loadCommunities()
                    }}
                >
                    ← Back to Communities
                </button>


                {/* COMMUNITY PROFILE */}

                <div className="community-profile-card">

                    <div className="community-profile-left">

                        <div className="community-profile-label">
                            COMMUNITY PROFILE
                        </div>

                        <h1>
                            {selectedCommunity.communityName}
                        </h1>



                    </div>



                </div>


                {/* ACTION BUTTONS */}

                <div className="community-action-row">

                    {selectedCommunity.blocked ? (

                        <button
                            className="community-btn unblock-btn"
                            onClick={() =>
                                handleBlockUnblock(
                                    selectedCommunity.id,
                                    true
                                )
                            }
                        >
                            Unblock
                        </button>

                    ) : (

                        <button
                            className="community-btn block-btn"
                            onClick={() =>
                                handleBlockUnblock(
                                    selectedCommunity.id,
                                    false
                                )
                            }
                        >
                            Block
                        </button>

                    )}





                    <button
                        className="community-btn delete-btn"
                        onClick={
                            handleDeleteCommunity
                        }
                    >
                        Delete Community
                    </button>

                </div>


                {/* COMMUNITY ADMIN */}

                <div className="community-detail-card">

                    <div className="community-detail-header">

                        <h2>
                            Community Admin
                        </h2>

                    </div>


                    {communityAdmins.length === 0 ? (

                        <div className="community-empty">
                            No community admin found.
                        </div>

                    ) : (

                        <div className="community-admin-detail">

                            <div>
                                <span>Name</span>
                                <strong>
                                    {admin?.fullName}
                                </strong>
                            </div>

                            <div>
                                <span>Email</span>
                                <strong>
                                    {admin?.email}
                                </strong>
                            </div>

                            <div>
                                <span>Mobile</span>
                                <strong>
                                    {admin?.mobile || '-'}
                                </strong>
                            </div>

                            <div>
                                <span>Status</span>

                                <strong
                                    className={
                                        admin?.enabled
                                            ? 'admin-account-status active'
                                            : 'admin-account-status disabled'
                                    }
                                >
                                    {admin?.enabled
                                        ? 'Active'
                                        : 'Disabled'
                                    }
                                </strong>
                            </div>
                            <div>
                                <span>Residents</span>
                                <strong>
                                    {residents.length}
                                </strong>
                            </div>


                        </div>

                    )}

                </div>


                {/* RESIDENTS */}

                <div className="community-detail-card residents-detail-card">

                    <div className="community-detail-header">

                        <h2>
                            Residents
                        </h2>

                        <span>
                            {residents.length} registered
                        </span>

                    </div>


                    {detailLoading ? (

                        <div className="community-empty">
                            Loading residents...
                        </div>

                    ) : residents.length === 0 ? (

                        <div className="community-empty">
                            No residents found.
                        </div>

                    ) : (

                        <div className="community-residents-table-wrapper">

                            <table className="community-residents-table">

                                <thead>

                                <tr>

                                    <th>
                                        FLAT UNIT
                                    </th>

                                    <th>
                                        METER
                                    </th>

                                    <th>
                                        RESIDENT
                                    </th>

                                    <th>
                                        EMAIL
                                    </th>
                                    <th>PHONE NO</th>
                                    <th>ACCOUNT STATUS</th>

                                </tr>

                                </thead>


                                <tbody>

                                {residents.map(
                                    resident => (

                                        <tr
                                            key={
                                                resident.id
                                            }
                                        >

                                            <td>
                                                {
                                                    resident.flatNumber ||
                                                    '-'
                                                }
                                            </td>

                                            <td>
                                                {
                                                    resident.meterNumber ||
                                                    '-'
                                                }
                                            </td>

                                            <td>
                                                {
                                                    resident.fullName
                                                }
                                            </td>

                                            <td>
                                                {
                                                    resident.email
                                                }
                                            </td>

                                            <td>
                                                {resident.mobile || '-'}
                                            </td>

                                            <td>
    <span
        className={
            resident.enabled
                ? 'account-status active'
                : 'account-status disabled'
        }
    >
        {resident.enabled
            ? 'Active'
            : 'Disabled'
        }
    </span>
                                            </td>
                                        </tr>

                                    )
                                )}

                                </tbody>

                            </table>

                        </div>

                    )}

                </div>

            </div>

        )

    }


    // =========================================================
    // COMMUNITIES LIST PAGE
    // =========================================================

    return (

        <div className="main-admin-content">

            {error && (

                <div className="main-admin-error">

                    {error}

                </div>

            )}


            <div className="communities-page-header">

                <div>

                    <h1>
                        Community Management
                    </h1>

                    <p>
                        Manage registered communities, their administrators, residents, and access status.
                    </p>

                </div>


            </div>


            <div className="communities-toolbar">

                <div className="community-filter-search">

                    <span>
                        ⌕
                    </span>

                    <input
                        type="text"
                        placeholder="Filter by community, admin name, or email"
                        value={search}
                        onChange={(e) =>
                            setSearch(
                                e.target.value
                            )
                        }
                    />

                </div>


                <div className="community-toolbar-right">

                    <label>
                        Status
                    </label>

                    <select
                        value={statusFilter}
                        onChange={(e) =>
                            setStatusFilter(
                                e.target.value
                            )
                        }
                    >

                        <option>
                            All
                        </option>

                        <option>
                            Active
                        </option>

                        <option>
                            Blocked
                        </option>

                    </select>


                    <label>
                        Sort by
                    </label>

                    <select
                        value={sortBy}
                        onChange={(e) =>
                            setSortBy(
                                e.target.value
                            )
                        }
                    >

                        <option>
                            Community
                        </option>

                    </select>


                    <button
                        className="sort-direction-btn"
                        onClick={() =>
                            setSortAsc(
                                !sortAsc
                            )
                        }
                    >
                        {sortAsc
                            ? '↑ Asc'
                            : '↓ Desc'
                        }
                    </button>

                </div>

            </div>


            {/* COMMUNITIES TABLE */}

            <div className="communities-table-card">

                <table className="communities-table">

                    <thead>

                    <tr>

                        <th>
                            COMMUNITY
                        </th>

                        <th>
                            ADMIN
                        </th>

                        <th>
                            EMAIL
                        </th>

                        <th>
                            STATUS
                        </th>

                        <th>
                            RESIDENTS
                        </th>

                        <th>
                        </th>

                    </tr>

                    </thead>


                    <tbody>

                    {filteredCommunities.map(
                        community => {

                            const admin =
                                communityAdmins.find(
                                    item =>
                                        String(item.community?.id) ===
                                        String(community.id)
                                )

                            const residentCount =
                                residents.filter(
                                    resident =>
                                        String(resident.community?.id) ===
                                        String(community.id)
                                ).length


                            return (

                                <tr
                                    key={
                                        community.id
                                    }
                                >

                                    <td>
                                        {
                                            community.communityName
                                        }
                                    </td>

                                    <td>
                                        {
                                            admin?.fullName ||
                                            '-'
                                        }
                                    </td>

                                    <td>
                                        {
                                            admin?.email ||
                                            '-'
                                        }
                                    </td>

                                    <td>

                                        <span
                                            className={
                                                community.blocked
                                                    ? 'community-status-badge blocked'
                                                    : 'community-status-badge active'
                                            }
                                        >
                                            {community.blocked
                                                ? 'BLOCKED'
                                                : 'ACTIVE'
                                            }
                                        </span>

                                    </td>

                                    <td>
                                        {residentCount}
                                    </td>

                                    <td className="community-view-cell">

                                        <button
                                            className="community-view-btn"
                                            onClick={() =>
                                                openCommunity(
                                                    community
                                                )
                                            }
                                        >
                                            View
                                        </button>

                                    </td>

                                </tr>

                            )

                        }
                    )}


                    {filteredCommunities.length === 0 && (

                        <tr>

                            <td
                                colSpan="6"
                                className="community-empty"
                            >
                                No communities found.
                            </td>

                        </tr>

                    )}

                    </tbody>

                </table>

            </div>

            {/* =========================================================
    PENDING ADMIN VERIFICATION
========================================================= */}

            <div className="pending-verification-card">

                <div className="pending-verification-header">

                    <div>
                        <h2>
                            Pending Admin Verification
                        </h2>

                        <p>
                            Review community admin registration requests.
                        </p>
                    </div>

                    <span className="pending-verification-count">
            {pendingRegistrations.length}
        </span>

                </div>


                {pendingRegistrations.length === 0 ? (

                    <div className="pending-verification-empty">
                        No pending admin verification requests.
                    </div>

                ) : (

                    <div className="pending-verification-list">

                        {pendingRegistrations.map(
                            registration => (

                                <div
                                    className="pending-verification-row"
                                    key={registration.id}
                                >

                                    <button
                                        type="button"
                                        className="pending-registration-name"
                                        onClick={() =>
                                            openRegistrationDetails(
                                                registration
                                            )
                                        }
                                    >
                                        {registration.communityName}
                                    </button>


                                    <div className="pending-verification-actions">

                                        <button
                                            type="button"
                                            className="verification-approve-btn"
                                            onClick={() =>
                                                openRegistrationDetails(
                                                    registration
                                                )
                                            }
                                        >
                                            Approve
                                        </button>


                                        <button
                                            type="button"
                                            className="verification-reject-btn"
                                            onClick={() =>
                                                openRegistrationDetails(
                                                    registration
                                                )
                                            }
                                        >
                                            Reject
                                        </button>

                                    </div>

                                </div>

                            )
                        )}

                    </div>

                )}

            </div>


            {/* =========================================================
    REGISTRATION DETAILS MODAL
========================================================= */}

            {selectedRegistration && (

                <div className="verification-modal-overlay">

                    <div className="verification-modal">

                        <div className="verification-modal-header">

                            <h2>
                                Admin Registration Verification
                            </h2>

                            <button
                                type="button"
                                className="verification-modal-close"
                                onClick={() => {
                                    setSelectedRegistration(null)
                                    setShowRejectModal(false)
                                    setRejectionReason('')
                                }}
                            >
                                ×
                            </button>

                        </div>


                        {registrationDetailLoading ? (

                            <div className="verification-modal-loading">
                                Loading registration details...
                            </div>

                        ) : (

                            <>

                                <div className="verification-details">

                                    <div>
                                        <span>Community Name</span>
                                        <strong>
                                            {
                                                selectedRegistration.communityName
                                            }
                                        </strong>
                                    </div>

                                    <div>
                                        <span>Full Name</span>
                                        <strong>
                                            {
                                                selectedRegistration.fullName
                                            }
                                        </strong>
                                    </div>

                                    <div>
                                        <span>Email</span>
                                        <strong>
                                            {
                                                selectedRegistration.email
                                            }
                                        </strong>
                                    </div>

                                    <div>
                                        <span>Mobile</span>
                                        <strong>
                                            {
                                                selectedRegistration.mobile ||
                                                '-'
                                            }
                                        </strong>
                                    </div>

                                </div>


                                <div className="verification-documents">

                                    <div className="verification-document-row">

                                        <div>
                                            <strong>
                                                Government ID / Authorization Proof
                                            </strong>

                                            <span>
                                    {
                                        selectedRegistration.governmentIdDocumentName
                                    }
                                </span>
                                        </div>

                                        <button
                                            type="button"
                                            onClick={
                                                handleGovernmentIdDocument
                                            }
                                        >
                                            View
                                        </button>

                                    </div>


                                    <div className="verification-document-row">

                                        <div>
                                            <strong>
                                                Community / Apartment Proof
                                            </strong>

                                            <span>
                                    {
                                        selectedRegistration.communityProofDocumentName
                                    }
                                </span>
                                        </div>

                                        <button
                                            type="button"
                                            onClick={
                                                handleCommunityProofDocument
                                            }
                                        >
                                            View
                                        </button>

                                    </div>

                                </div>


                                <div className="verification-modal-actions">

                                    <button
                                        type="button"
                                        className="verification-approve-btn"
                                        onClick={
                                            handleApproveRegistration
                                        }
                                    >
                                        Approve
                                    </button>


                                    <button
                                        type="button"
                                        className="verification-reject-btn"
                                        onClick={() =>
                                            setShowRejectModal(true)
                                        }
                                    >
                                        Reject
                                    </button>

                                </div>

                            </>

                        )}

                    </div>

                </div>

            )}



            {showRejectModal && selectedRegistration && (

                <div className="verification-modal-overlay">

                    <div className="verification-reject-modal">

                        <h2>
                            Reject Registration
                        </h2>

                        <p>
                            Please provide a reason for rejecting this application.
                        </p>

                        <textarea
                            value={rejectionReason}
                            onChange={(e) =>
                                setRejectionReason(
                                    e.target.value
                                )
                            }
                            placeholder="Enter rejection reason"
                            rows="5"
                        />

                        <div className="verification-modal-actions">

                            <button
                                type="button"
                                onClick={() => {
                                    setShowRejectModal(false)
                                    setRejectionReason('')
                                }}
                            >
                                Cancel
                            </button>

                            <button
                                type="button"
                                className="verification-reject-btn"
                                onClick={
                                    handleRejectRegistration
                                }
                            >
                                Reject Application
                            </button>

                        </div>

                    </div>

                </div>

            )}



        </div>

    )

}

export default MainAdminUserManagement