import { useEffect, useState } from 'react'
import AIAssistant from './components/AIAssistant/AIAssistant'
import './AdminSupport.css'

function AdminSupport({ embedded = false }) {

    const [residentTickets, setResidentTickets] = useState([])
    const [myTickets, setMyTickets] = useState([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [showRaiseModal, setShowRaiseModal] = useState(false)
    const [showViewModal, setShowViewModal] = useState(false)

    const [selectedTicket, setSelectedTicket] = useState(null)

    const [subject, setSubject] = useState('')
    const [description, setDescription] = useState('')
    const [priority, setPriority] = useState('MEDIUM')

    const [status, setStatus] = useState('OPEN')
    const [resolution, setResolution] = useState('')

    const [submitting, setSubmitting] = useState(false)

    // =====================================================
    // TICKET VIEW / SEARCH STATES
    // =====================================================

    const [residentSearchText, setResidentSearchText] = useState('')
    const [mySearchText, setMySearchText] = useState('')

    const [showAllResidentTickets, setShowAllResidentTickets] =
        useState(false)

    const [showAllMyTickets, setShowAllMyTickets] =
        useState(false)


    // =====================================================
    // LOAD RESIDENT TICKETS
    // =====================================================

    const loadResidentTickets = async () => {

        const token =
            localStorage.getItem('adminToken') ||
            localStorage.getItem('token')

        const response = await fetch(
            '/api/support-tickets/community-admin/residents',
            {
                headers: {
                    Authorization: `Bearer ${token}`,
                    Accept: 'application/json'
                }
            }
        )

        const text = await response.text()

        let data

        try {
            data = JSON.parse(text)
        } catch {
            data = text
        }

        if (!response.ok) {

            throw new Error(
                typeof data === 'string'
                    ? data
                    : data?.message ||
                    'Unable to load resident tickets.'
            )
        }

        setResidentTickets(
            Array.isArray(data)
                ? data
                : []
        )
    }


    // =====================================================
    // LOAD COMMUNITY ADMIN OWN TICKETS
    // =====================================================

    const loadMyTickets = async () => {

        const token =
            localStorage.getItem('adminToken') ||
            localStorage.getItem('token')

        const response = await fetch(
            '/api/support-tickets/community-admin/my-tickets',
            {
                headers: {
                    Authorization: `Bearer ${token}`,
                    Accept: 'application/json'
                }
            }
        )

        const text = await response.text()

        let data

        try {
            data = JSON.parse(text)
        } catch {
            data = text
        }

        if (!response.ok) {

            throw new Error(
                typeof data === 'string'
                    ? data
                    : data?.message ||
                    'Unable to load your tickets.'
            )
        }

        setMyTickets(
            Array.isArray(data)
                ? data
                : []
        )
    }


    // =====================================================
    // LOAD ALL
    // =====================================================

    const loadTickets = async () => {

        try {

            setLoading(true)
            setError('')

            await Promise.all([
                loadResidentTickets(),
                loadMyTickets()
            ])

        } catch (error) {

            console.error(
                'Support ticket loading error:',
                error
            )

            setError(
                error.message ||
                'Unable to load support tickets.'
            )

        } finally {

            setLoading(false)

        }
    }


    // =====================================================
    // LOAD ON PAGE OPEN
    // =====================================================

    useEffect(() => {
        loadTickets()
    }, [])


    // =====================================================
    // OPEN RAISE TICKET MODAL
    // =====================================================

    const openRaiseModal = () => {

        setSubject('')
        setDescription('')
        setPriority('MEDIUM')

        setShowRaiseModal(true)
    }


    // =====================================================
    // CREATE APPLICATION TICKET
    // =====================================================

    const handleRaiseTicket = async (event) => {

        event.preventDefault()

        if (!subject.trim()) {

            alert(
                'Please enter the ticket subject.'
            )

            return
        }

        if (!description.trim()) {

            alert(
                'Please enter the ticket description.'
            )

            return
        }

        try {

            setSubmitting(true)

            const token =
                localStorage.getItem('adminToken') ||
                localStorage.getItem('token')

            const response = await fetch(
                '/api/support-tickets',
                {
                    method: 'POST',

                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Content-Type':
                            'application/json',
                        Accept: 'application/json'
                    },

                    body: JSON.stringify({
                        ticketType: 'APPLICATION',
                        subject: subject.trim(),
                        description:
                            description.trim(),
                        priority: priority
                    })
                }
            )

            const text = await response.text()

            let data

            try {
                data = JSON.parse(text)
            } catch {
                data = text
            }

            if (!response.ok) {

                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        'Unable to raise ticket.'
                )
            }

            setShowRaiseModal(false)

            setSubject('')
            setDescription('')
            setPriority('MEDIUM')

            await loadTickets()

            alert(
                'Application ticket raised successfully.'
            )

        } catch (error) {

            alert(
                error.message ||
                'Unable to raise ticket.'
            )

        } finally {

            setSubmitting(false)

        }
    }


    // =====================================================
    // VIEW TICKET
    // =====================================================

    const openTicket = async (ticket) => {

        try {

            const token =
                localStorage.getItem('adminToken') ||
                localStorage.getItem('token')

            const response = await fetch(
                `/api/support-tickets/${ticket.id}`,
                {
                    headers: {
                        Authorization: `Bearer ${token}`,
                        Accept: 'application/json'
                    }
                }
            )

            const text = await response.text()

            let data

            try {
                data = JSON.parse(text)
            } catch {
                data = text
            }

            if (!response.ok) {

                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        'Unable to load ticket.'
                )
            }

            setSelectedTicket(data)

            setStatus(
                data.status || 'OPEN'
            )

            setResolution(
                data.resolution || ''
            )

            setShowViewModal(true)

        } catch (error) {

            alert(
                error.message ||
                'Unable to load ticket.'
            )
        }
    }


    // =====================================================
    // UPDATE TICKET
    // =====================================================

    const handleUpdateTicket = async () => {

        if (
            status === 'RESOLVED' &&
            !resolution.trim()
        ) {

            alert(
                'Please enter a resolution before resolving the ticket.'
            )

            return
        }

        try {

            setSubmitting(true)

            const token =
                localStorage.getItem('adminToken') ||
                localStorage.getItem('token')

            const params =
                new URLSearchParams()

            params.append(
                'status',
                status
            )

            if (resolution.trim()) {

                params.append(
                    'resolution',
                    resolution.trim()
                )
            }

            const response = await fetch(
                `/api/support-tickets/${selectedTicket.id}?${params.toString()}`,
                {
                    method: 'PUT',

                    headers: {
                        Authorization: `Bearer ${token}`,
                        Accept: 'application/json'
                    }
                }
            )

            const text = await response.text()

            let data

            try {
                data = JSON.parse(text)
            } catch {
                data = text
            }

            if (!response.ok) {

                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        'Unable to update ticket.'
                )
            }

            setSelectedTicket(data)

            setShowViewModal(false)

            await loadTickets()

            alert(
                'Ticket updated successfully.'
            )

        } catch (error) {

            alert(
                error.message ||
                'Unable to update ticket.'
            )

        } finally {

            setSubmitting(false)

        }
    }


    // =====================================================
    // HELPERS
    // =====================================================

    const formatDate = (date) => {

        if (!date) {
            return '-'
        }

        return new Date(date).toLocaleDateString(
            'en-IN',
            {
                day: '2-digit',
                month: 'short',
                year: 'numeric'
            }
        )
    }


    const getStatusClass = (value) => {

        if (value === 'RESOLVED') {
            return 'admin-support-status-resolved'
        }

        if (value === 'IN_PROGRESS') {
            return 'admin-support-status-progress'
        }

        return 'admin-support-status-open'
    }


    const getStatusText = (value) => {

        if (value === 'IN_PROGRESS') {
            return 'In Progress'
        }

        if (value === 'RESOLVED') {
            return 'Resolved'
        }

        return 'Open'
    }


    // =====================================================
    // SORT TICKETS - LATEST FIRST
    // =====================================================

    const sortedResidentTickets =
        [...residentTickets].sort(
            (a, b) =>
                new Date(b.createdAt) -
                new Date(a.createdAt)
        )


    const sortedMyTickets =
        [...myTickets].sort(
            (a, b) =>
                new Date(b.createdAt) -
                new Date(a.createdAt)
        )


    // =====================================================
    // SEARCH RESIDENT TICKETS
    // =====================================================

    const filteredResidentTickets =
        sortedResidentTickets.filter(ticket => {

            const search =
                residentSearchText
                    .trim()
                    .toLowerCase()

            const ticketId =
                `TKT-${String(ticket.id).padStart(5, '0')}`

            const ticketIdNumber =
                String(ticket.id)

            const subject =
                (ticket.subject || '')
                    .toLowerCase()

            return (
                !search ||
                ticketId
                    .toLowerCase()
                    .includes(search) ||
                ticketIdNumber
                    .includes(search) ||
                subject
                    .includes(search)
            )
        })


    // =====================================================
    // SEARCH MY TICKETS
    // =====================================================

    const filteredMyTickets =
        sortedMyTickets.filter(ticket => {

            const search =
                mySearchText
                    .trim()
                    .toLowerCase()

            const ticketId =
                `TKT-${String(ticket.id).padStart(5, '0')}`

            const ticketIdNumber =
                String(ticket.id)

            const subject =
                (ticket.subject || '')
                    .toLowerCase()

            return (
                !search ||
                ticketId
                    .toLowerCase()
                    .includes(search) ||
                ticketIdNumber
                    .includes(search) ||
                subject
                    .includes(search)
            )
        })


    // =====================================================
    // FULL RESIDENT TICKETS VIEW
    // SAME PAGE / SAME URL
    // =====================================================

    if (showAllResidentTickets) {

        return (

            <div className="admin-support-page">

                <section className="admin-support-section">

                    <div className="admin-support-section-header">

                        <div>

                            <h2>
                                Resident Tickets
                            </h2>

                            <p>
                                View and manage all tickets raised by residents.
                            </p>

                        </div>


                        <button
                            type="button"
                            onClick={() => {

                                setShowAllResidentTickets(false)
                                setResidentSearchText('')

                            }}
                        >
                            ← Show Recent Tickets
                        </button>

                    </div>


                    {/* SEARCH */}

                    <div className="admin-support-ticket-tools">

                        <div className="admin-support-search-box">

                            <input
                                type="text"
                                value={residentSearchText}
                                onChange={event =>
                                    setResidentSearchText(
                                        event.target.value
                                    )
                                }
                                placeholder="Search by ticket ID or subject..."
                            />

                        </div>

                    </div>


                    {/* LOADING */}

                    {loading && (

                        <div className="admin-support-state">
                            Loading...
                        </div>

                    )}


                    {/* ERROR */}

                    {!loading && error && (

                        <div className="admin-support-state admin-support-error">
                            {error}
                        </div>

                    )}


                    {/* EMPTY */}

                    {!loading &&
                        !error &&
                        filteredResidentTickets.length === 0 && (

                            <div className="admin-support-state">
                                No resident tickets match your search.
                            </div>

                        )}


                    {/* ALL RESIDENT TICKETS */}

                    {!loading &&
                        !error &&
                        filteredResidentTickets.length > 0 && (

                            <div className="admin-support-table-wrapper">

                                <table className="admin-support-table">

                                    <thead>

                                    <tr>

                                        <th>
                                            Ticket ID
                                        </th>

                                        <th>
                                            Raised By
                                        </th>

                                        <th>
                                            Type
                                        </th>

                                        <th>
                                            Subject
                                        </th>

                                        <th>
                                            Date
                                        </th>

                                        <th>
                                            Status
                                        </th>

                                        <th>
                                            Action
                                        </th>

                                    </tr>

                                    </thead>


                                    <tbody>

                                    {filteredResidentTickets.map(
                                        ticket => (

                                            <tr
                                                key={ticket.id}
                                            >

                                                <td>

                                                    TKT-
                                                    {String(
                                                        ticket.id
                                                    ).padStart(
                                                        5,
                                                        '0'
                                                    )}

                                                </td>


                                                <td>
                                                    {ticket.raisedByName}
                                                </td>


                                                <td>
                                                    Community
                                                </td>


                                                <td>
                                                    {ticket.subject}
                                                </td>


                                                <td>

                                                    {formatDate(
                                                        ticket.createdAt
                                                    )}

                                                </td>


                                                <td>

                                                        <span
                                                            className={`admin-support-status ${getStatusClass(
                                                                ticket.status
                                                            )}`}
                                                        >

                                                            {getStatusText(
                                                                ticket.status
                                                            )}

                                                        </span>

                                                </td>


                                                <td>

                                                    <button
                                                        type="button"
                                                        className="admin-support-view-button"
                                                        onClick={() =>
                                                            openTicket(
                                                                ticket
                                                            )
                                                        }
                                                    >

                                                        {ticket.status ===
                                                        'RESOLVED'
                                                            ? 'View'
                                                            : 'View / Update'}

                                                    </button>

                                                </td>

                                            </tr>

                                        )
                                    )}

                                    </tbody>

                                </table>

                            </div>

                        )}

                </section>


                {/* VIEW / UPDATE MODAL */}

                {showViewModal &&
                    selectedTicket && (

                        <div
                            className="admin-support-modal-overlay"
                            onClick={() =>
                                !submitting &&
                                setShowViewModal(false)
                            }
                        >

                            <div
                                className="admin-support-modal"
                                onClick={event =>
                                    event.stopPropagation()
                                }
                            >

                                <div className="admin-support-modal-header">

                                    <div>

                                        <span>

                                            TKT-
                                            {String(
                                                selectedTicket.id
                                            ).padStart(
                                                5,
                                                '0'
                                            )}

                                        </span>

                                        <h2>
                                            {selectedTicket.subject}
                                        </h2>

                                    </div>


                                    <button
                                        type="button"
                                        onClick={() =>
                                            !submitting &&
                                            setShowViewModal(false)
                                        }
                                    >
                                        ×
                                    </button>

                                </div>


                                <div className="admin-support-ticket-details">

                                    <div>

                                        <strong>
                                            Raised By
                                        </strong>

                                        <span>
                                            {selectedTicket.raisedByName}
                                        </span>

                                    </div>


                                    <div>

                                        <strong>
                                            Priority
                                        </strong>

                                        <span>
                                            {selectedTicket.priority}
                                        </span>

                                    </div>


                                    <div>

                                        <strong>
                                            Created
                                        </strong>

                                        <span>
                                            {formatDate(
                                                selectedTicket.createdAt
                                            )}
                                        </span>

                                    </div>

                                </div>


                                <div className="admin-support-description">

                                    <strong>
                                        Description
                                    </strong>

                                    <p>
                                        {selectedTicket.description}
                                    </p>

                                </div>


                                {selectedTicket.status !==
                                'RESOLVED' ? (

                                    <div className="admin-support-form">

                                        <label>
                                            Status
                                        </label>

                                        <select
                                            value={status}
                                            onChange={event =>
                                                setStatus(
                                                    event.target.value
                                                )
                                            }
                                        >

                                            <option value="OPEN">
                                                Open
                                            </option>

                                            <option value="IN_PROGRESS">
                                                In Progress
                                            </option>

                                            <option value="RESOLVED">
                                                Resolved
                                            </option>

                                        </select>


                                        {status ===
                                            'RESOLVED' && (

                                                <>
                                                    <label>
                                                        Resolution
                                                    </label>

                                                    <textarea
                                                        value={resolution}
                                                        onChange={event =>
                                                            setResolution(
                                                                event.target.value
                                                            )
                                                        }
                                                        placeholder="Enter resolution"
                                                        rows="4"
                                                    />

                                                </>

                                            )}


                                        <div className="admin-support-modal-actions">

                                            <button
                                                type="button"
                                                onClick={() =>
                                                    setShowViewModal(
                                                        false
                                                    )
                                                }
                                            >
                                                Cancel
                                            </button>


                                            <button
                                                type="button"
                                                onClick={
                                                    handleUpdateTicket
                                                }
                                                disabled={
                                                    submitting
                                                }
                                            >

                                                {submitting
                                                    ? 'Updating...'
                                                    : 'Update Ticket'}

                                            </button>

                                        </div>

                                    </div>

                                ) : (

                                    <div className="admin-support-resolution-box">

                                        <strong>
                                            Resolution
                                        </strong>

                                        <p>
                                            {selectedTicket.resolution ||
                                                'No resolution provided.'}
                                        </p>

                                    </div>

                                )}

                            </div>

                        </div>

                    )}

                <AIAssistant />

            </div>
        )
    }


    // =====================================================
    // FULL MY TICKETS VIEW
    // SAME PAGE / SAME URL
    // =====================================================

    if (showAllMyTickets) {

        return (

            <div className="admin-support-page">

                <section className="admin-support-section">

                    <div className="admin-support-section-header">

                        <div>

                            <h2>
                                My Tickets
                            </h2>

                            <p>
                                View all application tickets raised to Main Admin.
                            </p>

                        </div>


                        <button
                            type="button"
                            onClick={() => {

                                setShowAllMyTickets(false)
                                setMySearchText('')

                            }}
                        >
                            ← Show Recent Tickets
                        </button>

                    </div>


                    {/* SEARCH */}

                    <div className="admin-support-ticket-tools">

                        <div className="admin-support-search-box">

                            <input
                                type="text"
                                value={mySearchText}
                                onChange={event =>
                                    setMySearchText(
                                        event.target.value
                                    )
                                }
                                placeholder="Search by ticket ID or subject..."
                            />

                        </div>

                    </div>


                    {/* LOADING */}

                    {loading && (

                        <div className="admin-support-state">
                            Loading...
                        </div>

                    )}


                    {/* ERROR */}

                    {!loading && error && (

                        <div className="admin-support-state admin-support-error">
                            {error}
                        </div>

                    )}


                    {/* EMPTY */}

                    {!loading &&
                        !error &&
                        filteredMyTickets.length === 0 && (

                            <div className="admin-support-state">
                                No application tickets match your search.
                            </div>

                        )}


                    {/* ALL MY TICKETS */}

                    {!loading &&
                        !error &&
                        filteredMyTickets.length > 0 && (

                            <div className="admin-support-table-wrapper">

                                <table className="admin-support-table">

                                    <thead>

                                    <tr>

                                        <th>
                                            Ticket ID
                                        </th>

                                        <th>
                                            Type
                                        </th>

                                        <th>
                                            Subject
                                        </th>

                                        <th>
                                            Date
                                        </th>

                                        <th>
                                            Status
                                        </th>

                                        <th>
                                            Action
                                        </th>

                                    </tr>

                                    </thead>


                                    <tbody>

                                    {filteredMyTickets.map(
                                        ticket => (

                                            <tr
                                                key={ticket.id}
                                            >

                                                <td>

                                                    TKT-
                                                    {String(
                                                        ticket.id
                                                    ).padStart(
                                                        5,
                                                        '0'
                                                    )}

                                                </td>


                                                <td>
                                                    Application
                                                </td>


                                                <td>
                                                    {ticket.subject}
                                                </td>


                                                <td>

                                                    {formatDate(
                                                        ticket.createdAt
                                                    )}

                                                </td>


                                                <td>

                                                        <span
                                                            className={`admin-support-status ${getStatusClass(
                                                                ticket.status
                                                            )}`}
                                                        >

                                                            {getStatusText(
                                                                ticket.status
                                                            )}

                                                        </span>

                                                </td>


                                                <td>

                                                    {ticket.status === 'RESOLVED' && (
                                                        <button
                                                            type="button"
                                                            className="admin-support-view-button"
                                                            onClick={() =>
                                                                openTicket(
                                                                    ticket
                                                                )
                                                            }
                                                        >
                                                            View
                                                        </button>
                                                    )}

                                                </td>

                                            </tr>

                                        )
                                    )}

                                    </tbody>

                                </table>

                            </div>

                        )}

                </section>


                {/* VIEW / UPDATE MODAL */}

                {showViewModal &&
                    selectedTicket && (

                        <div
                            className="admin-support-modal-overlay"
                            onClick={() =>
                                !submitting &&
                                setShowViewModal(false)
                            }
                        >

                            <div
                                className="admin-support-modal"
                                onClick={event =>
                                    event.stopPropagation()
                                }
                            >

                                <div className="admin-support-modal-header">

                                    <div>

                                        <span>

                                            TKT-
                                            {String(
                                                selectedTicket.id
                                            ).padStart(
                                                5,
                                                '0'
                                            )}

                                        </span>

                                        <h2>
                                            {selectedTicket.subject}
                                        </h2>

                                    </div>


                                    <button
                                        type="button"
                                        onClick={() =>
                                            !submitting &&
                                            setShowViewModal(false)
                                        }
                                    >
                                        ×
                                    </button>

                                </div>


                                <div className="admin-support-ticket-details">

                                    <div>

                                        <strong>
                                            Raised By
                                        </strong>

                                        <span>
                                            {selectedTicket.raisedByName}
                                        </span>

                                    </div>


                                    <div>

                                        <strong>
                                            Priority
                                        </strong>

                                        <span>
                                            {selectedTicket.priority}
                                        </span>

                                    </div>


                                    <div>

                                        <strong>
                                            Created
                                        </strong>

                                        <span>
                                            {formatDate(
                                                selectedTicket.createdAt
                                            )}
                                        </span>

                                    </div>

                                </div>


                                <div className="admin-support-description">

                                    <strong>
                                        Description
                                    </strong>

                                    <p>
                                        {selectedTicket.description}
                                    </p>

                                </div>


                                {selectedTicket.status !==
                                'RESOLVED' ? (

                                    <div className="admin-support-form">

                                        <label>
                                            Status
                                        </label>

                                        <select
                                            value={status}
                                            onChange={event =>
                                                setStatus(
                                                    event.target.value
                                                )
                                            }
                                        >

                                            <option value="OPEN">
                                                Open
                                            </option>

                                            <option value="IN_PROGRESS">
                                                In Progress
                                            </option>

                                            <option value="RESOLVED">
                                                Resolved
                                            </option>

                                        </select>


                                        {status ===
                                            'RESOLVED' && (

                                                <>
                                                    <label>
                                                        Resolution
                                                    </label>

                                                    <textarea
                                                        value={resolution}
                                                        onChange={event =>
                                                            setResolution(
                                                                event.target.value
                                                            )
                                                        }
                                                        placeholder="Enter resolution"
                                                        rows="4"
                                                    />

                                                </>

                                            )}


                                        <div className="admin-support-modal-actions">

                                            <button
                                                type="button"
                                                onClick={() =>
                                                    setShowViewModal(
                                                        false
                                                    )
                                                }
                                            >
                                                Cancel
                                            </button>


                                            <button
                                                type="button"
                                                onClick={
                                                    handleUpdateTicket
                                                }
                                                disabled={
                                                    submitting
                                                }
                                            >

                                                {submitting
                                                    ? 'Updating...'
                                                    : 'Update Ticket'}

                                            </button>

                                        </div>

                                    </div>

                                ) : (

                                    <div className="admin-support-resolution-box">

                                        <strong>
                                            Resolution
                                        </strong>

                                        <p>
                                            {selectedTicket.resolution ||
                                                'No resolution provided.'}
                                        </p>

                                    </div>

                                )}

                            </div>

                        </div>

                    )}

                <AIAssistant />

            </div>
        )
    }


    // =====================================================
    // MAIN SUPPORT PAGE
    // =====================================================

    return (

        <div className="admin-support-page">


            {/* =================================================
                TOP ACTION CARDS
            ================================================= */}

            <div className="admin-support-action-grid">


                {/* VIEW RESIDENT TICKETS */}

                <div className="admin-support-action-card">

                    <div className="admin-support-action-icon">
                        👤
                    </div>

                    <div>

                        <h2>
                            View Resident Tickets
                        </h2>

                        <p>
                            See and resolve tickets raised
                            by residents of your community.
                        </p>

                        <button
                            type="button"
                            onClick={() => {

                                setResidentSearchText('')
                                setShowAllMyTickets(false)
                                setShowAllResidentTickets(true)

                            }}
                        >
                            View Resident Tickets
                        </button>

                    </div>

                </div>


                {/* RAISE MAIN ADMIN TICKET */}

                <div className="admin-support-action-card">

                    <div className="admin-support-action-icon">
                        ⚙
                    </div>

                    <div>

                        <h2>
                            Raise Ticket to Main Admin
                        </h2>

                        <p>
                            For application and website-related
                            issues.
                        </p>

                        <button
                            type="button"
                            onClick={openRaiseModal}
                        >
                            Raise Ticket
                        </button>

                    </div>

                </div>

            </div>


            {/* =================================================
                RECENT RESIDENT TICKETS
            ================================================= */}

            <section
                className="admin-support-section"
                id="admin-resident-tickets"
            >

                <div className="admin-support-section-header">

                    <div>

                        <h2>
                            Recent Tickets (From Residents)
                        </h2>

                        <p>
                            Latest support concerns raised by residents.
                        </p>

                    </div>


                    <button
                        type="button"
                        onClick={() => {

                            setResidentSearchText('')
                            setShowAllMyTickets(false)
                            setShowAllResidentTickets(true)

                        }}
                    >
                        View All →
                    </button>

                </div>


                {loading ? (

                    <div className="admin-support-state">
                        Loading...
                    </div>

                ) : error ? (

                    <div className="admin-support-state admin-support-error">
                        {error}
                    </div>

                ) : sortedResidentTickets.length === 0 ? (

                    <div className="admin-support-state">
                        No resident tickets found.
                    </div>

                ) : (

                    <div className="admin-support-table-wrapper">

                        <table className="admin-support-table">

                            <thead>

                            <tr>

                                <th>
                                    Ticket ID
                                </th>

                                <th>
                                    Raised By
                                </th>

                                <th>
                                    Type
                                </th>

                                <th>
                                    Subject
                                </th>

                                <th>
                                    Date
                                </th>

                                <th>
                                    Status
                                </th>

                                <th>
                                    Action
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {sortedResidentTickets
                                .slice(0, 3)
                                .map(ticket => (

                                    <tr
                                        key={ticket.id}
                                    >

                                        <td>

                                            TKT-
                                            {String(
                                                ticket.id
                                            ).padStart(
                                                5,
                                                '0'
                                            )}

                                        </td>


                                        <td>
                                            {ticket.raisedByName}
                                        </td>


                                        <td>
                                            Community
                                        </td>


                                        <td>
                                            {ticket.subject}
                                        </td>


                                        <td>

                                            {formatDate(
                                                ticket.createdAt
                                            )}

                                        </td>


                                        <td>

                                                <span
                                                    className={`admin-support-status ${getStatusClass(
                                                        ticket.status
                                                    )}`}
                                                >

                                                    {getStatusText(
                                                        ticket.status
                                                    )}

                                                </span>

                                        </td>


                                        <td>

                                            <button
                                                type="button"
                                                className="admin-support-view-button"
                                                onClick={() =>
                                                    openTicket(
                                                        ticket
                                                    )
                                                }
                                            >

                                                {ticket.status ===
                                                'RESOLVED'
                                                    ? 'View'
                                                    : 'View / Update'}

                                            </button>

                                        </td>

                                    </tr>

                                ))}

                            </tbody>

                        </table>

                    </div>

                )}

            </section>


            {/* =================================================
                MY APPLICATION TICKETS
            ================================================= */}

            <section
                className="admin-support-section"
            >

                <div className="admin-support-section-header">

                    <div>

                        <h2>
                            My Tickets (To Main Admin)
                        </h2>

                        <p>
                            Application and website-related tickets raised by you.
                        </p>

                    </div>


                    <button
                        type="button"
                        onClick={() => {

                            setMySearchText('')
                            setShowAllResidentTickets(false)
                            setShowAllMyTickets(true)

                        }}
                    >
                        View All →
                    </button>

                </div>


                {loading ? (

                    <div className="admin-support-state">
                        Loading...
                    </div>

                ) : error ? (

                    <div className="admin-support-state admin-support-error">
                        {error}
                    </div>

                ) : sortedMyTickets.length === 0 ? (

                    <div className="admin-support-state">
                        No application tickets raised yet.
                    </div>

                ) : (

                    <div className="admin-support-table-wrapper">

                        <table className="admin-support-table">

                            <thead>

                            <tr>

                                <th>
                                    Ticket ID
                                </th>

                                <th>
                                    Type
                                </th>

                                <th>
                                    Subject
                                </th>

                                <th>
                                    Date
                                </th>

                                <th>
                                    Status
                                </th>

                                <th>
                                    Action
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {sortedMyTickets
                                .slice(0, 3)
                                .map(ticket => (

                                    <tr
                                        key={ticket.id}
                                    >

                                        <td>

                                            TKT-
                                            {String(
                                                ticket.id
                                            ).padStart(
                                                5,
                                                '0'
                                            )}

                                        </td>


                                        <td>
                                            Application
                                        </td>


                                        <td>
                                            {ticket.subject}
                                        </td>


                                        <td>

                                            {formatDate(
                                                ticket.createdAt
                                            )}

                                        </td>


                                        <td>

                                                <span
                                                    className={`admin-support-status ${getStatusClass(
                                                        ticket.status
                                                    )}`}
                                                >

                                                    {getStatusText(
                                                        ticket.status
                                                    )}

                                                </span>

                                        </td>


                                        <td>

                                            {ticket.status === 'RESOLVED' && (
                                                <button
                                                    type="button"
                                                    className="admin-support-view-button"
                                                    onClick={() =>
                                                        openTicket(
                                                            ticket
                                                        )
                                                    }
                                                >
                                                    View
                                                </button>
                                            )}

                                        </td>

                                    </tr>

                                ))}

                            </tbody>

                        </table>

                    </div>

                )}

            </section>


            {/* =================================================
                RAISE TICKET MODAL
            ================================================= */}

            {showRaiseModal && (

                <div
                    className="admin-support-modal-overlay"
                    onClick={() =>
                        !submitting &&
                        setShowRaiseModal(false)
                    }
                >

                    <div
                        className="admin-support-modal"
                        onClick={event =>
                            event.stopPropagation()
                        }
                    >

                        <div className="admin-support-modal-header">

                            <div>

                                <span>
                                    APPLICATION SUPPORT
                                </span>

                                <h2>
                                    Raise Ticket to Main Admin
                                </h2>

                            </div>


                            <button
                                type="button"
                                onClick={() =>
                                    !submitting &&
                                    setShowRaiseModal(false)
                                }
                            >
                                ×
                            </button>

                        </div>


                        <div className="admin-support-form">

                            <label>
                                Subject
                            </label>

                            <input
                                value={subject}
                                onChange={event =>
                                    setSubject(
                                        event.target.value
                                    )
                                }
                                placeholder="Enter ticket subject"
                            />


                            <label>
                                Description
                            </label>

                            <textarea
                                value={description}
                                onChange={event =>
                                    setDescription(
                                        event.target.value
                                    )
                                }
                                placeholder="Describe the application issue"
                                rows="5"
                            />


                            <label>
                                Priority
                            </label>

                            <select
                                value={priority}
                                onChange={event =>
                                    setPriority(
                                        event.target.value
                                    )
                                }
                            >

                                <option value="LOW">
                                    Low
                                </option>

                                <option value="MEDIUM">
                                    Medium
                                </option>

                                <option value="HIGH">
                                    High
                                </option>

                                <option value="URGENT">
                                    Urgent
                                </option>

                            </select>


                            <div className="admin-support-modal-actions">

                                <button
                                    type="button"
                                    onClick={() =>
                                        setShowRaiseModal(false)
                                    }
                                    disabled={submitting}
                                >
                                    Cancel
                                </button>


                                <button
                                    type="button"
                                    onClick={handleRaiseTicket}
                                    disabled={submitting}
                                >

                                    {submitting
                                        ? 'Submitting...'
                                        : 'Raise Ticket'}

                                </button>

                            </div>

                        </div>

                    </div>

                </div>

            )}


            {/* =================================================
                VIEW / UPDATE MODAL
            ================================================= */}

            {showViewModal &&
                selectedTicket && (

                    <div
                        className="admin-support-modal-overlay"
                        onClick={() =>
                            !submitting &&
                            setShowViewModal(false)
                        }
                    >

                        <div
                            className="admin-support-modal"
                            onClick={event =>
                                event.stopPropagation()
                            }
                        >

                            <div className="admin-support-modal-header">

                                <div>

                                    <span>

                                        TKT-
                                        {String(
                                            selectedTicket.id
                                        ).padStart(
                                            5,
                                            '0'
                                        )}

                                    </span>

                                    <h2>
                                        {selectedTicket.subject}
                                    </h2>

                                </div>


                                <button
                                    type="button"
                                    onClick={() =>
                                        !submitting &&
                                        setShowViewModal(false)
                                    }
                                >
                                    ×
                                </button>

                            </div>


                            <div className="admin-support-ticket-details">

                                <div>

                                    <strong>
                                        Raised By
                                    </strong>

                                    <span>
                                        {selectedTicket.raisedByName}
                                    </span>

                                </div>


                                <div>

                                    <strong>
                                        Priority
                                    </strong>

                                    <span>
                                        {selectedTicket.priority}
                                    </span>

                                </div>


                                <div>

                                    <strong>
                                        Created
                                    </strong>

                                    <span>
                                        {formatDate(
                                            selectedTicket.createdAt
                                        )}
                                    </span>

                                </div>

                            </div>


                            <div className="admin-support-description">

                                <strong>
                                    Description
                                </strong>

                                <p>
                                    {selectedTicket.description}
                                </p>

                            </div>


                            {selectedTicket.status !==
                            'RESOLVED' ? (

                                <div className="admin-support-form">

                                    <label>
                                        Status
                                    </label>

                                    <select
                                        value={status}
                                        onChange={event =>
                                            setStatus(
                                                event.target.value
                                            )
                                        }
                                    >

                                        <option value="OPEN">
                                            Open
                                        </option>

                                        <option value="IN_PROGRESS">
                                            In Progress
                                        </option>

                                        <option value="RESOLVED">
                                            Resolved
                                        </option>

                                    </select>


                                    {status ===
                                        'RESOLVED' && (

                                            <>
                                                <label>
                                                    Resolution
                                                </label>

                                                <textarea
                                                    value={resolution}
                                                    onChange={event =>
                                                        setResolution(
                                                            event.target.value
                                                        )
                                                    }
                                                    placeholder="Enter resolution"
                                                    rows="4"
                                                />

                                            </>

                                        )}


                                    <div className="admin-support-modal-actions">

                                        <button
                                            type="button"
                                            onClick={() =>
                                                setShowViewModal(
                                                    false
                                                )
                                            }
                                        >
                                            Cancel
                                        </button>


                                        <button
                                            type="button"
                                            onClick={
                                                handleUpdateTicket
                                            }
                                            disabled={
                                                submitting
                                            }
                                        >

                                            {submitting
                                                ? 'Updating...'
                                                : 'Update Ticket'}

                                        </button>

                                    </div>

                                </div>

                            ) : (

                                <div className="admin-support-resolution-box">

                                    <strong>
                                        Resolution
                                    </strong>

                                    <p>
                                        {selectedTicket.resolution ||
                                            'No resolution provided.'}
                                    </p>

                                </div>

                            )}

                        </div>

                    </div>

                )}


            <AIAssistant />

        </div>
    )
}

export default AdminSupport