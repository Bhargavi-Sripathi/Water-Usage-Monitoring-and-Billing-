import { useEffect, useState } from 'react'
import './Announcements.css'

function Announcements({ embedded = false }) {

    const [showModal, setShowModal] = useState(false)

    const [title, setTitle] = useState('')
    const [priority, setPriority] = useState('NORMAL')
    const [message, setMessage] = useState('')

    const [recipientType, setRecipientType] = useState('ALL')
    const [residents, setResidents] = useState([])
    const [selectedResidentIds, setSelectedResidentIds] = useState([])
    const [residentSearch, setResidentSearch] = useState('')
    const [showResidentDropdown, setShowResidentDropdown] = useState(false)
    const [announcements, setAnnouncements] = useState([])

    const [searchTerm, setSearchTerm] = useState('')

    const [loading, setLoading] = useState(true)
    const [residentsLoading, setResidentsLoading] = useState(false)
    const [publishing, setPublishing] = useState(false)

    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')


    // =====================================================
    // GET ADMIN TOKEN + EMAIL
    // =====================================================

    const getAdminDetails = () => {

        const adminData =
            localStorage.getItem('admin')

        const token =
            localStorage.getItem('adminToken')

        if (!adminData || !token) {
            throw new Error(
                'Admin session not found. Please login again.'
            )
        }

        const admin =
            JSON.parse(adminData)

        if (!admin?.email) {
            throw new Error(
                'Admin email not found. Please login again.'
            )
        }

        return {
            admin,
            token
        }
    }



    const filteredResidents = residents.filter((resident) => {
        const search = residentSearch.toLowerCase().trim()

        if (!search) return true

        return (
            resident.fullName?.toLowerCase().includes(search) ||
            resident.flatNumber?.toLowerCase().includes(search)
        )
    })


    // =====================================================
    // LOAD ANNOUNCEMENTS
    // =====================================================

    const loadAnnouncements = async () => {

        try {

            setLoading(true)
            setError('')

            const { token } =
                getAdminDetails()

            const response =
                await fetch(
                    '/api/announcements',
                    {
                        headers: {
                            'Authorization':
                                `Bearer ${token}`
                        }
                    }
                )

            const data =
                await response.json()

            if (!response.ok) {

                throw new Error(
                    data?.message ||
                    'Failed to load announcements.'
                )
            }

            setAnnouncements(
                Array.isArray(data)
                    ? data
                    : []
            )

        } catch (error) {

            console.error(
                'Load announcements error:',
                error
            )

            setError(
                error.message ||
                'Unable to load announcements.'
            )

        } finally {

            setLoading(false)

        }
    }


    // =====================================================
    // LOAD RESIDENTS
    // =====================================================

    const loadResidents = async () => {

        try {

            setResidentsLoading(true)
            setError('')

            const {
                admin,
                token
            } = getAdminDetails()

            const adminEmail =
                admin.email

            const response =
                await fetch(
                    `/api/auth/residents?adminEmail=${encodeURIComponent(adminEmail)}`,
                    {
                        headers: {
                            'Authorization':
                                `Bearer ${token}`
                        }
                    }
                )

            const data =
                await response.json()

            if (!response.ok) {

                throw new Error(
                    data?.message ||
                    'Failed to load residents.'
                )
            }

            setResidents(
                Array.isArray(data)
                    ? data
                    : []
            )

        } catch (error) {

            console.error(
                'Load residents error:',
                error
            )

            setResidents([])

            setError(
                error.message ||
                'Unable to load residents.'
            )

        } finally {

            setResidentsLoading(false)

        }
    }


    // =====================================================
    // INITIAL LOAD
    // =====================================================

    useEffect(() => {

        loadAnnouncements()

    }, [])


    // =====================================================
    // RECIPIENT TYPE CHANGE
    // =====================================================

    const handleRecipientTypeChange = (value) => {

        setRecipientType(value)

        setSelectedResidentIds([])

        setError('')

        if (value === 'SELECTED') {

            if (residents.length === 0) {
                loadResidents()
            }

        }

    }


    // =====================================================
    // SELECT / UNSELECT RESIDENT
    // =====================================================

    const handleResidentSelection = (residentId) => {

        setSelectedResidentIds(
            (currentIds) => {

                if (currentIds.includes(residentId)) {

                    return currentIds.filter(
                        (id) =>
                            id !== residentId
                    )

                }

                return [
                    ...currentIds,
                    residentId
                ]

            }
        )

    }


    // =====================================================
    // SEARCH ANNOUNCEMENTS
    // =====================================================

    const filteredAnnouncements =
        announcements.filter(
            (announcement) => {

                const search =
                    searchTerm
                        .toLowerCase()
                        .trim()

                if (!search) {
                    return true
                }

                return (

                    announcement.title
                        ?.toLowerCase()
                        .includes(search)

                    ||

                    announcement.message
                        ?.toLowerCase()
                        .includes(search)

                    ||

                    announcement.priority
                        ?.toLowerCase()
                        .includes(search)

                )

            }
        )


    // =====================================================
    // PRIORITY CLASS
    // =====================================================

    const getPriorityClass = (value) => {

        return (
            value ||
            'INFO'
        ).toLowerCase()

    }


    // =====================================================
    // DATE FORMAT
    // =====================================================

    const formatDate = (value) => {

        if (!value) {
            return '-'
        }

        try {

            return new Date(
                value
            ).toLocaleString(
                'en-GB',
                {
                    day: '2-digit',
                    month: 'short',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit',
                    hour12: true
                }
            )

        } catch (error) {

            return value

        }

    }


    // =====================================================
    // OPEN MODAL
    // =====================================================

    const openCreateModal = () => {

        setTitle('')
        setPriority('NORMAL')
        setMessage('')

        setRecipientType('ALL')
        setSelectedResidentIds([])

        setError('')
        setSuccess('')

        setShowModal(true)

    }


    // =====================================================
    // CLOSE MODAL
    // =====================================================

    const closeCreateModal = () => {

        if (publishing) {
            return
        }

        setShowModal(false)

        setTitle('')
        setPriority('NORMAL')
        setMessage('')

        setRecipientType('ALL')
        setSelectedResidentIds([])

        setError('')
        setSuccess('')

    }


    // =====================================================
    // PUBLISH ANNOUNCEMENT
    // =====================================================

    const handlePublish = async (e) => {

        e.preventDefault()

        setError('')
        setSuccess('')


        // =================================================
        // VALIDATION
        // =================================================

        if (!title.trim()) {

            setError(
                'Please enter announcement title.'
            )

            return
        }


        if (!message.trim()) {

            setError(
                'Please enter announcement message.'
            )

            return
        }


        if (
            recipientType === 'SELECTED' &&
            selectedResidentIds.length === 0
        ) {

            setError(
                'Please select at least one resident.'
            )

            return
        }


        try {

            setPublishing(true)

            const { token } =
                getAdminDetails()


            // =================================================
            // REQUEST BODY
            // =================================================

            const requestBody = {

                title:
                    title.trim(),

                message:
                    message.trim(),

                priority,

                recipientType

            }


            if (recipientType === 'SELECTED') {

                requestBody.residentIds =
                    selectedResidentIds

            }


            console.log(
                'ANNOUNCEMENT REQUEST:',
                requestBody
            )


            // =================================================
            // API CALL
            // =================================================

            const response =
                await fetch(
                    '/api/announcements',
                    {
                        method: 'POST',

                        headers: {
                            'Content-Type':
                                'application/json',

                            'Authorization':
                                `Bearer ${token}`
                        },

                        body:
                            JSON.stringify(
                                requestBody
                            )
                    }
                )


            const data =
                await response.json()


            if (!response.ok) {

                throw new Error(
                    data?.message ||
                    'Failed to publish announcement.'
                )
            }


            console.log(
                'ANNOUNCEMENT CREATED:',
                data
            )


            // =================================================
            // SUCCESS
            // =================================================

            setSuccess(
                'Announcement published successfully!'
            )


            // =================================================
            // RESET FORM
            // =================================================

            setTitle('')
            setPriority('NORMAL')
            setMessage('')

            setRecipientType('ALL')
            setSelectedResidentIds([])


            // =================================================
            // REFRESH HISTORY
            // =================================================

            await loadAnnouncements()


            // =================================================
            // CLOSE AFTER SHORT DELAY
            // =================================================

            setTimeout(() => {

                setShowModal(false)
                setSuccess('')

            }, 1000)


        } catch (error) {

            console.error(
                'Publish announcement error:',
                error
            )

            setError(
                error.message ||
                'Unable to publish announcement.'
            )

        } finally {

            setPublishing(false)

        }

    }


    // =====================================================
    // RENDER
    // =====================================================

    return (

        <div
            className={
                `announcements-page ${
                    embedded
                        ? 'embedded'
                        : ''
                }`
            }
        >

            {/* =================================================
                PAGE HEADER
            ================================================= */}

            <div className="announcements-header">

                <div>

                    <h2>
                        Announcements
                    </h2>

                    <p>
                        Keep residents informed about important updates.
                    </p>

                </div>


                <div className="announcements-header-actions">

                    <div className="announcement-search">

                        <span>
                            🔍
                        </span>

                        <input
                            type="text"
                            placeholder="Search announcements..."
                            value={searchTerm}
                            onChange={(e) =>
                                setSearchTerm(
                                    e.target.value
                                )
                            }
                        />

                    </div>


                    <button
                        className="new-announcement-btn"
                        onClick={openCreateModal}
                    >

                        <span>
                            ＋
                        </span>

                        New

                    </button>

                </div>

            </div>


            {/* =================================================
                ERROR MESSAGE
            ================================================= */}

            {error && !showModal && (

                <div className="announcement-page-error">
                    {error}
                </div>

            )}


            {/* =================================================
                ANNOUNCEMENT HISTORY
            ================================================= */}

            <div className="announcement-list">

                {loading ? (

                    <div className="announcement-loading">
                        Loading announcements...
                    </div>

                ) : (

                    <>

                        {filteredAnnouncements.map(
                            (announcement) => (

                                <div
                                    className="announcement-card"
                                    key={
                                        announcement.id
                                    }
                                >

                                    <div className="announcement-card-top">

                                        <div className="announcement-title-section">

                                            <span className="announcement-icon">
                                                🔔
                                            </span>

                                            <h3>
                                                {
                                                    announcement.title
                                                }
                                            </h3>

                                        </div>


                                        <div className="announcement-meta">

                                            <span className="announcement-date">

                                                {
                                                    formatDate(
                                                        announcement.createdAt
                                                    )
                                                }

                                            </span>


                                            <span
                                                className={
                                                    `priority-badge ${
                                                        getPriorityClass(
                                                            announcement.priority
                                                        )
                                                    }`
                                                }
                                            >

                                                {
                                                    announcement.priority
                                                }

                                            </span>

                                        </div>

                                    </div>


                                    <p className="announcement-message">

                                        {
                                            announcement.message
                                        }

                                    </p>


                                    <div className="announcement-recipient-info">

                                        {
                                            announcement.recipientMessage ||
                                            (
                                                announcement.recipientType === 'ALL'
                                                    ? 'Sent to all residents'
                                                    : 'Sent to selected residents'
                                            )
                                        }

                                    </div>

                                </div>

                            )
                        )}


                        {filteredAnnouncements.length === 0 && (

                            <div className="no-announcements">

                                <div>
                                    🔍
                                </div>

                                <p>
                                    {
                                        searchTerm.trim()
                                            ? 'No announcements found.'
                                            : 'No announcements have been created yet.'
                                    }
                                </p>

                            </div>

                        )}

                    </>

                )}

            </div>


            {/* =================================================
                CREATE ANNOUNCEMENT MODAL
            ================================================= */}

            {showModal && (

                <div
                    className="announcement-modal-overlay"
                    onClick={closeCreateModal}
                >

                    <div
                        className="announcement-modal"
                        onClick={(e) =>
                            e.stopPropagation()
                        }
                    >

                        {/* =================================================
                            MODAL HEADER
                        ================================================= */}

                        <div className="announcement-modal-header">

                            <h2>
                                Create Announcement
                            </h2>


                            <button
                                className="modal-close-btn"
                                onClick={closeCreateModal}
                                disabled={publishing}
                            >
                                ✕
                            </button>

                        </div>


                        <form
                            onSubmit={
                                handlePublish
                            }
                        >

                            {/* =================================================
                                TITLE
                            ================================================= */}

                            <div className="announcement-form-group">

                                <label>
                                    Announcement Title
                                </label>

                                <input
                                    type="text"
                                    value={title}
                                    onChange={(e) =>
                                        setTitle(
                                            e.target.value
                                        )
                                    }
                                    placeholder="Enter announcement title"
                                    disabled={publishing}
                                />

                            </div>


                            {/* =================================================
                                PRIORITY
                            ================================================= */}

                            <div className="announcement-form-group">

                                <label>
                                    Priority
                                </label>

                                <select
                                    value={priority}
                                    onChange={(e) =>
                                        setPriority(
                                            e.target.value
                                        )
                                    }
                                    disabled={publishing}
                                >

                                    <option value="URGENT">
                                        🔴 URGENT
                                    </option>

                                    <option value="NORMAL">
                                        🔵 NORMAL
                                    </option>

                                    <option value="INFO">
                                        🟢 INFO
                                    </option>

                                </select>

                            </div>


                            {/* =================================================
                                RECIPIENT TYPE
                            ================================================= */}

                            <div className="announcement-form-group">

                                <label>
                                    Send To
                                </label>

                                <select
                                    value={recipientType}
                                    onChange={(e) =>
                                        handleRecipientTypeChange(
                                            e.target.value
                                        )
                                    }
                                    disabled={publishing}
                                >

                                    <option value="ALL">
                                        All Residents
                                    </option>

                                    <option value="SELECTED">
                                        Selected Residents
                                    </option>

                                </select>

                            </div>


                            {/* =================================================
    SELECTED RESIDENTS
================================================= */}

                            {recipientType === 'SELECTED' && (

                                <div className="announcement-resident-selection">

                                    <label>
                                        Select Residents
                                    </label>


                                    {/* SEARCH BOX */}

                                    <div className="resident-selector-search">

            <span>
                🔍
            </span>

                                        <input
                                            type="text"
                                            placeholder="Search resident name or flat number..."
                                            value={residentSearch}
                                            onChange={(e) => {
                                                setResidentSearch(e.target.value)
                                                setShowResidentDropdown(true)
                                            }}
                                            onFocus={() =>
                                                setShowResidentDropdown(true)
                                            }
                                            disabled={publishing}
                                        />

                                    </div>


                                    {/* SELECTED RESIDENTS */}

                                    {selectedResidentIds.length > 0 && (

                                        <div className="selected-residents-container">

                                            {selectedResidentIds.map(
                                                (residentId) => {

                                                    const resident =
                                                        residents.find(
                                                            (item) =>
                                                                item.id === residentId
                                                        )

                                                    if (!resident) {
                                                        return null
                                                    }

                                                    return (

                                                        <div
                                                            className="selected-resident-chip"
                                                            key={resident.id}
                                                        >

                                <span>
                                    {
                                        resident.fullName
                                    }
                                    {' • '}
                                    {
                                        resident.flatNumber
                                    }
                                </span>


                                                            <button
                                                                type="button"
                                                                onClick={() =>
                                                                    handleResidentSelection(
                                                                        resident.id
                                                                    )
                                                                }
                                                                disabled={publishing}
                                                            >
                                                                ×
                                                            </button>

                                                        </div>

                                                    )

                                                }
                                            )}

                                        </div>

                                    )}


                                    {/* RESIDENT DROPDOWN */}

                                    {showResidentDropdown && (

                                        <div className="resident-selector-dropdown">

                                            {residentsLoading ? (

                                                <div className="announcement-residents-loading">
                                                    Loading residents...
                                                </div>

                                            ) : residents.length === 0 ? (

                                                <div className="announcement-no-residents">
                                                    No residents found.
                                                </div>

                                            ) : filteredResidents.length === 0 ? (

                                                <div className="announcement-no-residents">
                                                    No matching residents found.
                                                </div>

                                            ) : (

                                                filteredResidents.map(
                                                    (resident) => {

                                                        const isSelected =
                                                            selectedResidentIds.includes(
                                                                resident.id
                                                            )

                                                        return (

                                                            <button
                                                                type="button"
                                                                className={
                                                                    `resident-dropdown-option ${
                                                                        isSelected
                                                                            ? 'selected'
                                                                            : ''
                                                                    }`
                                                                }
                                                                key={resident.id}
                                                                onClick={() => {

                                                                    handleResidentSelection(
                                                                        resident.id
                                                                    )

                                                                    setResidentSearch('')
                                                                    setShowResidentDropdown(false)

                                                                }}
                                                                disabled={publishing}
                                                            >

                                                                <div className="resident-dropdown-info">

                                                                    <strong>
                                                                        {
                                                                            resident.fullName ||
                                                                            '-'
                                                                        }
                                                                    </strong>

                                                                    <span>
                                            Flat {
                                                                        resident.flatNumber ||
                                                                        '-'
                                                                    }
                                        </span>

                                                                </div>


                                                                {isSelected && (

                                                                    <span className="resident-selected-check">
                                            ✓
                                        </span>

                                                                )}

                                                            </button>

                                                        )

                                                    }
                                                )

                                            )}

                                        </div>

                                    )}


                                    {/* SELECTED COUNT */}

                                    {selectedResidentIds.length > 0 && (

                                        <div className="selected-residents-count">

                                            {
                                                selectedResidentIds.length
                                            }

                                            {' '}

                                            {
                                                selectedResidentIds.length === 1
                                                    ? 'resident selected'
                                                    : 'residents selected'
                                            }

                                        </div>

                                    )}

                                </div>

                            )}


                            {/* =================================================
                                MESSAGE
                            ================================================= */}

                            <div className="announcement-form-group">

                                <label>
                                    Message
                                </label>

                                <textarea
                                    value={message}
                                    onChange={(e) =>
                                        setMessage(
                                            e.target.value
                                        )
                                    }
                                    placeholder="Enter announcement message"
                                    rows="5"
                                    disabled={publishing}
                                />

                            </div>


                            {/* =================================================
                                INFORMATION
                            ================================================= */}

                            <div className="announcement-info-box">

                                <span>
                                    ℹ
                                </span>

                                <p>

                                    {recipientType === 'ALL'
                                        ? 'This will be sent to all residents through notifications and email.'
                                        : 'This will be sent only to the selected residents through notifications and email.'
                                    }

                                </p>

                            </div>


                            {/* =================================================
                                ERROR
                            ================================================= */}

                            {error && (

                                <div className="announcement-form-error">
                                    {error}
                                </div>

                            )}


                            {/* =================================================
                                SUCCESS
                            ================================================= */}

                            {success && (

                                <div className="announcement-form-success">
                                    {success}
                                </div>

                            )}


                            {/* =================================================
                                ACTIONS
                            ================================================= */}

                            <div className="announcement-modal-actions">

                                <button
                                    type="button"
                                    className="announcement-cancel-btn"
                                    onClick={closeCreateModal}
                                    disabled={publishing}
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="announcement-publish-btn"
                                    disabled={publishing}
                                >

                                    {
                                        publishing
                                            ? 'Publishing...'
                                            : 'Publish'
                                    }

                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}

        </div>

    )

}

export default Announcements