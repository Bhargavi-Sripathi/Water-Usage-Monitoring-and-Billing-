import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import AIAssistant from './components/AIAssistant/AIAssistant'
import "./ResidentSupport.css";

function ResidentSupport() {

    const navigate = useNavigate()
    const [resolvedByFilter, setResolvedByFilter] = useState('ALL')
    const [tickets, setTickets] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [showModal, setShowModal] = useState(false)
    const [ticketType, setTicketType] = useState('')

    const [subject, setSubject] = useState('')
    const [description, setDescription] = useState('')
    const [priority, setPriority] = useState('MEDIUM')

    const [submitting, setSubmitting] = useState(false)
    const [showAllTickets, setShowAllTickets] = useState(false)

    // NEW: selected resolved ticket for View modal
    const [selectedTicket, setSelectedTicket] = useState(null)
    const [searchText, setSearchText] = useState('')

    // =====================================================
    // LOAD RESIDENT TICKETS
    // =====================================================

    const loadTickets = async () => {

        try {

            setLoading(true)
            setError('')

            const token =
                localStorage.getItem('residentToken')

            const response = await fetch(
                '/api/support-tickets/resident',
                {
                    method: 'GET',

                    headers: {
                        Authorization: `Bearer ${token}`,
                        Accept: 'application/json'
                    }
                }
            )

            const responseText =
                await response.text()

            let data

            try {
                data = JSON.parse(responseText)
            } catch {
                data = responseText
            }

            if (!response.ok) {
                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        'Unable to load support tickets.'
                )
            }

            setTickets(
                Array.isArray(data)
                    ? data
                    : []
            )

        } catch (error) {

            console.error(
                'Error loading support tickets:',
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

    const openTicketModal = (type) => {

        setTicketType(type)

        setSubject('')
        setDescription('')
        setPriority('MEDIUM')

        setShowModal(true)
    }


    // =====================================================
    // CLOSE RAISE TICKET MODAL
    // =====================================================

    const closeModal = () => {

        if (submitting) {
            return
        }

        setShowModal(false)
    }


    // =====================================================
    // CREATE TICKET
    // =====================================================

    const handleSubmit = async (event) => {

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
                localStorage.getItem('residentToken')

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
                        ticketType: ticketType,
                        subject: subject.trim(),
                        description:
                            description.trim(),
                        priority: priority
                    })
                }
            )

            const responseText =
                await response.text()

            let data

            try {
                data = JSON.parse(responseText)
            } catch {
                data = responseText
            }

            if (!response.ok) {

                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data?.message ||
                        'Unable to raise ticket.'
                )
            }

            setShowModal(false)

            setSubject('')
            setDescription('')
            setPriority('MEDIUM')

            await loadTickets()

            alert(
                'Support ticket raised successfully.'
            )

        } catch (error) {

            console.error(
                'Error creating support ticket:',
                error
            )

            alert(
                error.message ||
                'Unable to raise support ticket.'
            )

        } finally {

            setSubmitting(false)

        }
    }


    // =====================================================
    // CLOSE RESOLUTION VIEW MODAL
    // =====================================================

    const closeResolutionModal = () => {
        setSelectedTicket(null)
    }


    // =====================================================
    // DATE FORMAT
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


    // =====================================================
    // STATUS
    // =====================================================

    const getStatusClass = (status) => {

        if (status === 'RESOLVED') {
            return 'support-status-resolved'
        }

        if (status === 'IN_PROGRESS') {
            return 'support-status-progress'
        }

        return 'support-status-open'
    }


    // =====================================================
    // DISPLAY STATUS
    // =====================================================

    const getStatusText = (status) => {

        if (status === 'IN_PROGRESS') {
            return 'In Progress'
        }

        if (status === 'RESOLVED') {
            return 'Resolved'
        }

        return 'Open'
    }

// =====================================================
// SORT TICKETS - LATEST FIRST
// =====================================================

    const sortedTickets = [...tickets].sort(
        (a, b) =>
            new Date(b.createdAt) -
            new Date(a.createdAt)
    )


// =====================================================
// SEARCH + FILTER TICKETS
// =====================================================

    const filteredTickets = sortedTickets.filter(ticket => {

        const search =
            searchText.trim().toLowerCase()

        const ticketId =
            `TKT-${String(ticket.id).padStart(5, '0')}`

        const ticketIdNumber =
            String(ticket.id)

        const subject =
            (ticket.subject || '').toLowerCase()

        const matchesSearch =
            !search ||
            ticketId.toLowerCase().includes(search) ||
            ticketIdNumber.includes(search) ||
            subject.includes(search)

        const matchesHandledBy =
            resolvedByFilter === 'ALL' ||
            ticket.handledByRole === resolvedByFilter

        return (
            matchesSearch &&
            matchesHandledBy
        )

    })

// =====================================================
// LATEST 10 TICKETS
// =====================================================

    const latestTickets =
        sortedTickets.slice(0, 10)

    // =====================================================
    // UI
    // =====================================================



    // =====================================================
// ALL TICKETS FULL PAGE VIEW
// =====================================================

    if (showAllTickets) {

        return (
            <div className="support-page">

                {/* =================================================
                ALL TICKETS PAGE
            ================================================= */}

                <section className="support-tickets-section">

                    <div className="support-section-header">

                        <div>


                            <p>
                                View and manage all your support tickets.
                            </p>
                        </div>

                        <button
                            className="support-view-all"
                            onClick={() => {
                                setShowAllTickets(false)
                                setSearchText('')
                                setResolvedByFilter('ALL')
                            }}
                        >
                            ← Show Latest 10 Tickets
                        </button>

                    </div>


                    {/* =================================================
                    SEARCH + FILTER
                ================================================= */}

                    <div className="support-ticket-tools">

                        {/* SEARCH */}

                        <div className="support-search-box">

                        <span className="support-search-icon">
                            🔍
                        </span>

                            <input
                                type="text"
                                value={searchText}
                                onChange={(event) =>
                                    setSearchText(event.target.value)
                                }
                                placeholder="Search by Ticket ID or Subject"
                            />

                            {searchText && (

                                <button
                                    type="button"
                                    className="support-search-clear"
                                    onClick={() =>
                                        setSearchText('')
                                    }
                                >
                                    ×
                                </button>

                            )}

                        </div>


                        {/* HANDLED BY */}

                        <div className="support-filter-box">

                            <label>
                                Handled By
                            </label>

                            <select
                                value={resolvedByFilter}
                                onChange={(event) =>
                                    setResolvedByFilter(
                                        event.target.value
                                    )
                                }
                            >

                                <option value="ALL">
                                    All Tickets
                                </option>

                                <option value="COMMUNITY_ADMIN">
                                    Community Admin
                                </option>

                                <option value="MAIN_ADMIN">
                                    Main Admin
                                </option>

                            </select>

                        </div>

                    </div>


                    {/* =================================================
                    LOADING
                ================================================= */}

                    {loading && (

                        <div className="support-state">
                            Loading your tickets...
                        </div>

                    )}


                    {/* =================================================
                    ERROR
                ================================================= */}

                    {!loading && error && (

                        <div className="support-state support-error">
                            {error}
                        </div>

                    )}


                    {/* =================================================
                    NO MATCHING TICKETS
                ================================================= */}

                    {!loading &&
                        !error &&
                        filteredTickets.length === 0 && (

                            <div className="support-state">

                                No tickets found matching your
                                search or filter.

                            </div>

                        )}


                    {/* =================================================
                    ALL TICKETS TABLE
                ================================================= */}

                    {!loading &&
                        !error &&
                        filteredTickets.length > 0 && (

                            <div className="support-table-container">

                                <table className="support-tickets-table">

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
                                            Raised On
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

                                    {filteredTickets.map(ticket => (

                                        <tr
                                            key={ticket.id}
                                        >

                                            {/* TICKET ID */}

                                            <td>

                                            <span className="ticket-id">

                                                TKT-
                                                {String(ticket.id)
                                                    .padStart(5, '0')}

                                            </span>

                                            </td>


                                            {/* TYPE */}

                                            <td>

                                            <span className="support-type-badge">

                                                {ticket.ticketType ===
                                                'COMMUNITY'
                                                    ? 'Community'
                                                    : 'Application'}

                                            </span>

                                            </td>


                                            {/* SUBJECT */}

                                            <td>
                                                {ticket.subject}
                                            </td>


                                            {/* DATE */}

                                            <td>

                                                {formatDate(
                                                    ticket.createdAt
                                                )}

                                            </td>


                                            {/* STATUS */}

                                            <td>

                                            <span
                                                className={`support-status-badge ${getStatusClass(
                                                    ticket.status
                                                )}`}
                                            >

                                                {getStatusText(
                                                    ticket.status
                                                )}

                                            </span>

                                            </td>


                                            {/* ACTION */}

                                            <td>

                                                {ticket.status ===
                                                    'RESOLVED' && (

                                                        <button
                                                            type="button"
                                                            className="support-resolution-view-button"
                                                            onClick={() =>
                                                                setSelectedTicket(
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
                RESOLUTION / REPLY VIEW MODAL
            ================================================= */}

                {selectedTicket && (

                    <div
                        className="support-resolution-modal-overlay"
                        onClick={closeResolutionModal}
                    >

                        <div
                            className="support-resolution-modal"
                            onClick={(event) =>
                                event.stopPropagation()
                            }
                        >

                            <div className="support-resolution-modal-header">

                                <div>

                                <span>

                                    TKT-
                                    {String(selectedTicket.id)
                                        .padStart(5, '0')}

                                </span>

                                    <h2>
                                        Ticket Resolution
                                    </h2>

                                </div>


                                <button
                                    type="button"
                                    className="support-resolution-modal-close"
                                    onClick={closeResolutionModal}
                                >
                                    ×
                                </button>

                            </div>


                            <div className="support-resolution-details">

                                <div className="support-resolution-detail-row">

                                <span>
                                    Ticket ID
                                </span>

                                    <strong>

                                        TKT-
                                        {String(selectedTicket.id)
                                            .padStart(5, '0')}

                                    </strong>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Type
                                </span>

                                    <strong>

                                        {selectedTicket.ticketType ===
                                        'COMMUNITY'
                                            ? 'Community'
                                            : 'Application'}

                                    </strong>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Subject
                                </span>

                                    <strong>
                                        {selectedTicket.subject}
                                    </strong>

                                </div>


                                <div className="support-resolution-detail-row support-resolution-description">

                                <span>
                                    Description
                                </span>

                                    <p>
                                        {selectedTicket.description}
                                    </p>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Priority
                                </span>

                                    <strong>
                                        {selectedTicket.priority || '-'}
                                    </strong>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Status
                                </span>

                                    <strong className="support-resolution-resolved-text">
                                        Resolved
                                    </strong>

                                </div>


                                <div className="support-resolution-message">

                                    <label>
                                        Resolution / Reply
                                    </label>

                                    <div>
                                        {selectedTicket.resolution ||
                                            'No resolution message available.'}
                                    </div>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Resolved By
                                </span>

                                    <strong>
                                        {selectedTicket.resolvedByName || '-'}
                                    </strong>

                                </div>


                                <div className="support-resolution-detail-row">

                                <span>
                                    Resolved On
                                </span>

                                    <strong>

                                        {formatDate(
                                            selectedTicket.resolvedAt
                                        )}

                                    </strong>

                                </div>

                            </div>


                            <div className="support-resolution-modal-footer">

                                <button
                                    type="button"
                                    onClick={closeResolutionModal}
                                >
                                    Close
                                </button>

                            </div>

                        </div>

                    </div>

                )}


                <AIAssistant />

            </div>
        )
    }



    return (
        <div className="support-page">


            {/* =================================================
                PAGE INTRO
            ================================================= */}

            <section className="support-page-intro">



                <p>
                    Raise a ticket and get help.
                    Your request will be routed to the right team.
                </p>

            </section>


            {/* =================================================
                RAISE TICKET CARDS
            ================================================= */}

            <section className="support-choice-grid">


                {/* COMMUNITY RELATED */}

                <div className="support-choice-card">

                    <div className="support-choice-icon community">
                        👥
                    </div>

                    <h2>
                        Community Related Issue
                    </h2>

                    <p>
                        For issues related to your apartment
                        community, facilities, services, etc.
                    </p>

                    <button
                        onClick={() =>
                            openTicketModal('COMMUNITY')
                        }
                    >
                        Raise Ticket
                    </button>

                </div>


                {/* APPLICATION RELATED */}

                <div className="support-choice-card">

                    <div className="support-choice-icon application">
                        ⚙
                    </div>

                    <h2>
                        Application Related Issue
                    </h2>

                    <p>
                        For issues related to the Water Master
                        app or website.
                    </p>

                    <button
                        onClick={() =>
                            openTicketModal('APPLICATION')
                        }
                    >
                        Raise Ticket
                    </button>

                </div>

            </section>


            {/* =================================================
                MY TICKETS
            ================================================= */}

            <section className="support-tickets-section">

                <div className="support-section-header">

                    <h2>
                        My Tickets
                    </h2>

                    <button
                        className="support-view-all"
                        onClick={() => {
                            setSearchText('')
                            setResolvedByFilter('ALL')
                            setShowAllTickets(true)
                        }}
                    >
                        View All Tickets →
                    </button>

                </div>

                {showAllTickets && (

                    <div className="support-ticket-tools">

                        <div className="support-search-box">

            <span className="support-search-icon">
                🔍
            </span>

                            <input
                                type="text"
                                value={searchText}
                                onChange={(event) =>
                                    setSearchText(event.target.value)
                                }
                                placeholder="Search by Ticket ID or Subject"
                            />

                            {searchText && (
                                <button
                                    type="button"
                                    className="support-search-clear"
                                    onClick={() => setSearchText('')}
                                >
                                    ×
                                </button>
                            )}

                        </div>


                        <div className="support-filter-box">

                            <label>
                                Handled By
                            </label>

                            <select
                                value={resolvedByFilter}
                                onChange={(event) =>
                                    setResolvedByFilter(event.target.value)
                                }
                            >

                                <option value="ALL">
                                    All Tickets
                                </option>

                                <option value="COMMUNITY_ADMIN">
                                    Community Admin
                                </option>

                                <option value="MAIN_ADMIN">
                                    Main Admin
                                </option>

                            </select>

                        </div>

                    </div>

                )}

                {/* LOADING */}

                {loading && (

                    <div className="support-state">
                        Loading your tickets...
                    </div>

                )}


                {/* ERROR */}

                {!loading && error && (

                    <div className="support-state support-error">
                        {error}
                    </div>

                )}


                {/* EMPTY */}

                {!loading &&
                    !error &&
                    tickets.length === 0 && (

                        <div className="support-state">
                            No support tickets found.
                        </div>

                    )}




                {/* TABLE */}

                {!loading &&
                    !error &&
                    latestTickets.length  > 0&& (

                        <div className="support-table-container">

                            <table className="support-tickets-table">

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
                                        Raised On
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

                                {latestTickets.map(ticket => (

                                    <tr
                                        key={ticket.id}
                                    >

                                        <td>
                                                <span className="ticket-id">
                                                    TKT-
                                                    {String(ticket.id)
                                                        .padStart(5, '0')}
                                                </span>
                                        </td>


                                        <td>

                                                <span className="support-type-badge">

                                                    {ticket.ticketType ===
                                                    'COMMUNITY'
                                                        ? 'Community'
                                                        : 'Application'}

                                                </span>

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
                                                    className={`support-status-badge ${getStatusClass(
                                                        ticket.status
                                                    )}`}
                                                >
                                                    {getStatusText(
                                                        ticket.status
                                                    )}
                                                </span>

                                        </td>


                                        {/* VIEW ONLY FOR RESOLVED */}

                                        <td>

                                            {ticket.status ===
                                                'RESOLVED' && (

                                                    <button
                                                        type="button"
                                                        className="support-resolution-view-button"
                                                        onClick={() =>
                                                            setSelectedTicket(ticket)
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

            {showModal && (

                <div
                    className="support-modal-overlay"
                    onClick={closeModal}
                >

                    <div
                        className="support-modal"
                        onClick={(event) =>
                            event.stopPropagation()
                        }
                    >


                        <div className="support-modal-header">

                            <div>

                                <span>
                                    {ticketType === 'COMMUNITY'
                                        ? 'COMMUNITY SUPPORT'
                                        : 'APPLICATION SUPPORT'}
                                </span>

                                <h2>
                                    Raise Ticket
                                </h2>

                            </div>


                            <button
                                className="support-modal-close"
                                onClick={closeModal}
                                disabled={submitting}
                            >
                                ×
                            </button>

                        </div>


                        <form
                            className="support-form"
                            onSubmit={handleSubmit}
                        >


                            <div className="support-form-group">

                                <label>
                                    Subject
                                </label>

                                <input
                                    type="text"
                                    value={subject}
                                    onChange={(event) =>
                                        setSubject(
                                            event.target.value
                                        )
                                    }
                                    placeholder="Enter ticket subject"
                                />

                            </div>


                            <div className="support-form-group">

                                <label>
                                    Description
                                </label>

                                <textarea
                                    value={description}
                                    onChange={(event) =>
                                        setDescription(
                                            event.target.value
                                        )
                                    }
                                    placeholder="Describe your issue"
                                    rows="5"
                                />

                            </div>


                            <div className="support-form-group">

                                <label>
                                    Priority
                                </label>

                                <select
                                    value={priority}
                                    onChange={(event) =>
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

                            </div>


                            <div className="support-form-actions">

                                <button
                                    type="button"
                                    className="support-cancel-button"
                                    onClick={closeModal}
                                    disabled={submitting}
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="support-submit-button"
                                    disabled={submitting}
                                >
                                    {submitting
                                        ? 'Submitting...'
                                        : 'Raise Ticket'}
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}


            {/* =================================================
                RESOLUTION / REPLY VIEW MODAL
            ================================================= */}

            {selectedTicket && (

                <div
                    className="support-resolution-modal-overlay"
                    onClick={closeResolutionModal}
                >

                    <div
                        className="support-resolution-modal"
                        onClick={(event) =>
                            event.stopPropagation()
                        }
                    >

                        <div className="support-resolution-modal-header">

                            <div>

                                <span>
                                    TKT-
                                    {String(selectedTicket.id)
                                        .padStart(5, '0')}
                                </span>

                                <h2>
                                    Ticket Resolution
                                </h2>

                            </div>


                            <button
                                type="button"
                                className="support-resolution-modal-close"
                                onClick={closeResolutionModal}
                            >
                                ×
                            </button>

                        </div>


                        <div className="support-resolution-details">

                            <div className="support-resolution-detail-row">

                                <span>
                                    Ticket ID
                                </span>

                                <strong>
                                    TKT-
                                    {String(selectedTicket.id)
                                        .padStart(5, '0')}
                                </strong>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Type
                                </span>

                                <strong>
                                    {selectedTicket.ticketType ===
                                    'COMMUNITY'
                                        ? 'Community'
                                        : 'Application'}
                                </strong>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Subject
                                </span>

                                <strong>
                                    {selectedTicket.subject}
                                </strong>

                            </div>


                            <div className="support-resolution-detail-row support-resolution-description">

                                <span>
                                    Description
                                </span>

                                <p>
                                    {selectedTicket.description}
                                </p>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Priority
                                </span>

                                <strong>
                                    {selectedTicket.priority || '-'}
                                </strong>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Status
                                </span>

                                <strong className="support-resolution-resolved-text">
                                    Resolved
                                </strong>

                            </div>


                            <div className="support-resolution-message">

                                <label>
                                    Resolution / Reply
                                </label>

                                <div>
                                    {selectedTicket.resolution ||
                                        'No resolution message available.'}
                                </div>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Resolved By
                                </span>

                                <strong>
                                    {selectedTicket.resolvedByName || '-'}
                                </strong>

                            </div>


                            <div className="support-resolution-detail-row">

                                <span>
                                    Resolved On
                                </span>

                                <strong>
                                    {formatDate(
                                        selectedTicket.resolvedAt
                                    )}
                                </strong>

                            </div>

                        </div>


                        <div className="support-resolution-modal-footer">

                            <button
                                type="button"
                                onClick={closeResolutionModal}
                            >
                                Close
                            </button>

                        </div>

                    </div>

                </div>

            )}


            <AIAssistant />

        </div>
    )
}

export default ResidentSupport