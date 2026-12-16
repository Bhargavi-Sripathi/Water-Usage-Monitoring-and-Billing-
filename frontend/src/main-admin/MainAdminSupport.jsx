import { useEffect, useMemo, useState } from "react";
import AIAssistant from "../components/AIAssistant/AIAssistant";
import "./MainAdminSupport.css";

const API_BASE = "http://localhost:8080";

function MainAdminSupport() {
    const [tickets, setTickets] = useState([]);
    const [selectedTicket, setSelectedTicket] = useState(null);

    const [statusFilter, setStatusFilter] = useState("ALL");
    const [priorityFilter, setPriorityFilter] = useState("ALL");
    const [roleFilter, setRoleFilter] = useState("ALL");
    const [searchText, setSearchText] = useState("");

    const [updateStatus, setUpdateStatus] = useState("");
    const [resolution, setResolution] = useState("");

    const [loading, setLoading] = useState(true);
    const [updating, setUpdating] = useState(false);
    const [error, setError] = useState("");

    const token = localStorage.getItem("mainAdminToken");

    useEffect(() => {
        fetchTickets();
    }, []);

    const fetchTickets = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await fetch(
                `${API_BASE}/api/support-tickets/main-admin`,
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json",
                    },
                }
            );

            if (!response.ok) {
                throw new Error("Failed to load support tickets.");
            }

            const data = await response.json();

            const ticketData = Array.isArray(data) ? data : [];

            setTickets(ticketData);

            if (selectedTicket) {
                const updatedSelected = ticketData.find(
                    (ticket) => ticket.id === selectedTicket.id
                );

                if (updatedSelected) {
                    setSelectedTicket(updatedSelected);
                    setUpdateStatus(updatedSelected.status || "");
                    setResolution(updatedSelected.resolution || "");
                }
            }
        } catch (err) {
            console.error(
                "Error fetching Main Admin support tickets:",
                err
            );

            setError(
                err.message ||
                "Unable to load support tickets."
            );
        } finally {
            setLoading(false);
        }
    };

    const filteredTickets = useMemo(() => {
        const search = searchText.trim().toLowerCase();

        return tickets.filter((ticket) => {
            const statusMatch =
                statusFilter === "ALL" ||
                ticket.status === statusFilter;

            const priorityMatch =
                priorityFilter === "ALL" ||
                ticket.priority === priorityFilter;

            const roleMatch =
                roleFilter === "ALL" ||
                ticket.raisedByRole === roleFilter;

            const ticketId =
                `TKT-${String(ticket.id).padStart(5, "0")}`;

            const ticketIdNumber =
                String(ticket.id);

            const subject =
                (ticket.subject || "").toLowerCase();

            const raisedByName =
                (ticket.raisedByName || "").toLowerCase();

            const matchesSearch =
                !search ||
                ticketId.toLowerCase().includes(search) ||
                ticketIdNumber.includes(search) ||
                subject.includes(search) ||
                raisedByName.includes(search);

            return (
                statusMatch &&
                priorityMatch &&
                roleMatch &&
                matchesSearch
            );
        });
    }, [
        tickets,
        statusFilter,
        priorityFilter,
        roleFilter,
        searchText,
    ]);

    const summary = useMemo(() => {
        return {
            total: tickets.length,

            open: tickets.filter(
                (ticket) => ticket.status === "OPEN"
            ).length,

            inProgress: tickets.filter(
                (ticket) => ticket.status === "IN_PROGRESS"
            ).length,

            resolved: tickets.filter(
                (ticket) => ticket.status === "RESOLVED"
            ).length,

            residents: tickets.filter(
                (ticket) => ticket.raisedByRole === "RESIDENT"
            ).length,

            communityAdmins: tickets.filter(
                (ticket) =>
                    ticket.raisedByRole === "COMMUNITY_ADMIN"
            ).length,
        };
    }, [tickets]);

    const handleSelectTicket = (ticket) => {
        setSelectedTicket(ticket);
        setUpdateStatus(ticket.status || "OPEN");
        setResolution(ticket.resolution || "");
    };

    const closeTicketModal = () => {
        if (updating) {
            return;
        }

        setSelectedTicket(null);
        setUpdateStatus("");
        setResolution("");
    };

    const handleUpdateTicket = async () => {
        if (!selectedTicket) {
            return;
        }

        if (
            updateStatus === "RESOLVED" &&
            !resolution.trim()
        ) {
            alert(
                "Please enter a resolution before resolving the ticket."
            );
            return;
        }

        try {
            setUpdating(true);

            const url =
                `${API_BASE}/api/support-tickets/${selectedTicket.id}` +
                `?status=${encodeURIComponent(updateStatus)}` +
                `&resolution=${encodeURIComponent(resolution)}`;

            const response = await fetch(url, {
                method: "PUT",
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
            });

            if (!response.ok) {
                const message = await response.text();

                throw new Error(
                    message ||
                    "Failed to update support ticket."
                );
            }

            const updatedTicket = await response.json();

            setTickets((previousTickets) =>
                previousTickets.map((ticket) =>
                    ticket.id === updatedTicket.id
                        ? updatedTicket
                        : ticket
                )
            );

            setSelectedTicket(updatedTicket);
            setUpdateStatus(
                updatedTicket.status || ""
            );
            setResolution(
                updatedTicket.resolution || ""
            );

            alert(
                "Support ticket updated successfully."
            );
        } catch (err) {
            console.error(
                "Error updating support ticket:",
                err
            );

            alert(
                err.message ||
                "Unable to update the support ticket."
            );
        } finally {
            setUpdating(false);
        }
    };

    const formatDate = (dateValue) => {
        if (!dateValue) {
            return "—";
        }

        const date = new Date(dateValue);

        if (Number.isNaN(date.getTime())) {
            return dateValue;
        }

        return date.toLocaleString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
        });
    };

    const formatShortDate = (dateValue) => {
        if (!dateValue) {
            return "—";
        }

        const date = new Date(dateValue);

        if (Number.isNaN(date.getTime())) {
            return dateValue;
        }

        return date.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
        });
    };

    const getRoleLabel = (role) => {
        if (role === "COMMUNITY_ADMIN") {
            return "Community Admin";
        }

        if (role === "RESIDENT") {
            return "Resident";
        }

        return role || "—";
    };

    const getStatusLabel = (status) => {
        if (status === "IN_PROGRESS") {
            return "In Progress";
        }

        if (status === "OPEN") {
            return "Open";
        }

        if (status === "RESOLVED") {
            return "Resolved";
        }

        return status || "—";
    };

    const getPriorityLabel = (priority) => {
        if (!priority) {
            return "—";
        }

        return (
            priority.charAt(0).toUpperCase() +
            priority.slice(1).toLowerCase()
        );
    };

    const getActionLabel = (status) => {
        if (status === "RESOLVED") {
            return "View";
        }

        return "View / Update";
    };

    return (
        <div className="main-admin-support-page">

            {/* =====================================================
                PAGE HEADER
               ===================================================== */}

            <div className="main-admin-support-intro">

                <div>
                    <p className="main-admin-support-eyebrow">
                        PLATFORM SUPPORT
                    </p>

                    <h1>
                        Support &amp; Concerns
                    </h1>

                    <p>
                        Manage application-related support requests
                        raised by residents and community administrators.
                    </p>
                </div>

                <div className="main-admin-support-intro-icon">
                    ?
                </div>

            </div>


            {/* =====================================================
                SUMMARY CARDS
               ===================================================== */}

            <div className="main-admin-support-summary">

                <div className="main-admin-support-summary-card total">

                    <div className="main-admin-support-summary-icon">
                        #
                    </div>

                    <div>
                        <span>
                            Total Tickets
                        </span>

                        <strong>
                            {summary.total}
                        </strong>
                    </div>

                </div>


                <div className="main-admin-support-summary-card open">

                    <div className="main-admin-support-summary-icon">
                        !
                    </div>

                    <div>
                        <span>
                            Open
                        </span>

                        <strong>
                            {summary.open}
                        </strong>
                    </div>

                </div>


                <div className="main-admin-support-summary-card progress">

                    <div className="main-admin-support-summary-icon">
                        ↻
                    </div>

                    <div>
                        <span>
                            In Progress
                        </span>

                        <strong>
                            {summary.inProgress}
                        </strong>
                    </div>

                </div>


                <div className="main-admin-support-summary-card resolved">

                    <div className="main-admin-support-summary-icon">
                        ✓
                    </div>

                    <div>
                        <span>
                            Resolved
                        </span>

                        <strong>
                            {summary.resolved}
                        </strong>
                    </div>

                </div>

            </div>


            {/* =====================================================
                SOURCE SUMMARY
               ===================================================== */}

            <div className="main-admin-support-source-summary">

                <div className="main-admin-support-source-item">

                    <span className="source-dot resident"></span>

                    <span>
                        Resident Applications
                    </span>

                    <strong>
                        {summary.residents}
                    </strong>

                </div>


                <div className="main-admin-support-source-item">

                    <span className="source-dot community-admin"></span>

                    <span>
                        Community Admin Applications
                    </span>

                    <strong>
                        {summary.communityAdmins}
                    </strong>

                </div>

            </div>


            {/* =====================================================
                TICKET TABLE
               ===================================================== */}

            <section className="main-admin-support-table-card">

                <div className="main-admin-support-table-header">

                    <div>

                        <h2>
                            Application Tickets
                        </h2>

                        <span>
                            {filteredTickets.length} ticket
                            {filteredTickets.length !== 1
                                ? "s"
                                : ""}
                        </span>

                    </div>


                    <button
                        type="button"
                        className="main-admin-support-refresh"
                        onClick={fetchTickets}
                        disabled={loading}
                        title="Refresh"
                    >
                        ↻
                    </button>

                </div>


                {/* =================================================
                    TABS
                   ================================================= */}

                <div className="main-admin-support-tabs">

                    <button
                        type="button"
                        className={
                            roleFilter === "ALL"
                                ? "active"
                                : ""
                        }
                        onClick={() => {
                            setRoleFilter("ALL");
                        }}
                    >
                        All Tickets
                    </button>


                    <button
                        type="button"
                        className={
                            roleFilter === "RESIDENT"
                                ? "active"
                                : ""
                        }
                        onClick={() => {
                            setRoleFilter("RESIDENT");
                        }}
                    >
                        Resident Tickets
                    </button>


                    <button
                        type="button"
                        className={
                            roleFilter === "COMMUNITY_ADMIN"
                                ? "active"
                                : ""
                        }
                        onClick={() => {
                            setRoleFilter(
                                "COMMUNITY_ADMIN"
                            );
                        }}
                    >
                        Community Admin Tickets
                    </button>

                </div>


                {/* =================================================
                    SEARCH + FILTER
                   ================================================= */}

                <div className="main-admin-support-toolbar">

                    <div className="main-admin-support-search">

                        <input
                            type="text"
                            value={searchText}
                            onChange={(e) =>
                                setSearchText(
                                    e.target.value
                                )
                            }
                            placeholder="Search by ticket ID, subject, or user..."
                        />

                    </div>


                    <div className="main-admin-support-toolbar-filters">

                        <select
                            value={statusFilter}
                            onChange={(e) =>
                                setStatusFilter(
                                    e.target.value
                                )
                            }
                        >
                            <option value="ALL">
                                All Status
                            </option>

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


                        <select
                            value={priorityFilter}
                            onChange={(e) =>
                                setPriorityFilter(
                                    e.target.value
                                )
                            }
                        >
                            <option value="ALL">
                                All Priority
                            </option>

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

                </div>


                {/* =================================================
                    TABLE
                   ================================================= */}

                <div className="main-admin-support-table-wrapper">

                    {loading ? (

                        <div className="main-admin-support-state">
                            <div className="main-admin-support-spinner"></div>

                            <p>
                                Loading support tickets...
                            </p>
                        </div>

                    ) : error ? (

                        <div className="main-admin-support-state error">

                            <div className="state-icon">
                                !
                            </div>

                            <h3>
                                Unable to load tickets
                            </h3>

                            <p>
                                {error}
                            </p>

                            <button
                                type="button"
                                onClick={fetchTickets}
                                className="main-admin-support-retry"
                            >
                                Try Again
                            </button>

                        </div>

                    ) : filteredTickets.length === 0 ? (

                        <div className="main-admin-support-state">

                            <div className="state-icon">
                                ✓
                            </div>

                            <h3>
                                No application tickets
                            </h3>

                            <p>
                                There are no tickets matching
                                the selected filters.
                            </p>

                        </div>

                    ) : (

                        <table className="main-admin-support-table">

                            <thead>

                            <tr>

                                <th>
                                    Ticket ID
                                </th>

                                <th>
                                    Raised By
                                </th>

                                <th>
                                    Role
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
                                    Priority
                                </th>

                                <th>
                                    Status
                                </th>

                                <th>
                                    Actions
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {filteredTickets.map(
                                (ticket) => (

                                    <tr
                                        key={ticket.id}
                                    >

                                        <td>
                                                <span className="main-admin-support-ticket-id">
                                                    TKT-
                                                    {String(
                                                        ticket.id
                                                    ).padStart(
                                                        5,
                                                        "0"
                                                    )}
                                                </span>
                                        </td>


                                        <td>
                                                <span className="main-admin-support-raised-name">
                                                    {ticket.raisedByName ||
                                                        "Unknown"}
                                                </span>
                                        </td>


                                        <td>

                                                <span
                                                    className={`main-admin-support-role-badge ${
                                                        ticket.raisedByRole ===
                                                        "RESIDENT"
                                                            ? "resident"
                                                            : "community-admin"
                                                    }`}
                                                >
                                                    {getRoleLabel(
                                                        ticket.raisedByRole
                                                    )}
                                                </span>

                                        </td>


                                        <td>
                                                <span className="main-admin-support-type-badge">
                                                    {ticket.ticketType ===
                                                    "COMMUNITY"
                                                        ? "Community"
                                                        : "Application"}
                                                </span>
                                        </td>


                                        <td>

                                                <span className="main-admin-support-subject">
                                                    {ticket.subject}
                                                </span>

                                        </td>


                                        <td>
                                                <span className="main-admin-support-date">
                                                    {formatShortDate(
                                                        ticket.createdAt
                                                    )}
                                                </span>
                                        </td>


                                        <td>

                                                <span
                                                    className={`main-admin-support-priority-badge ${
                                                        ticket.priority
                                                            ?.toLowerCase() ||
                                                        ""
                                                    }`}
                                                >
                                                    {getPriorityLabel(
                                                        ticket.priority
                                                    )}
                                                </span>

                                        </td>


                                        <td>

                                                <span
                                                    className={`main-admin-support-status-badge ${
                                                        ticket.status
                                                            ?.toLowerCase()
                                                            .replace(
                                                                "_",
                                                                "-"
                                                            ) || ""
                                                    }`}
                                                >
                                                    {getStatusLabel(
                                                        ticket.status
                                                    )}
                                                </span>

                                        </td>


                                        <td>

                                            <button
                                                type="button"
                                                className="main-admin-support-action-button"
                                                onClick={() =>
                                                    handleSelectTicket(
                                                        ticket
                                                    )
                                                }
                                            >
                                                {getActionLabel(
                                                    ticket.status
                                                )}
                                            </button>

                                        </td>

                                    </tr>

                                )
                            )}

                            </tbody>

                        </table>

                    )}

                </div>

            </section>


            {/* =====================================================
                CENTERED TICKET MODAL
               ===================================================== */}

            {selectedTicket && (

                <div
                    className="main-admin-support-modal-overlay"
                    onMouseDown={(event) => {

                        if (
                            event.target ===
                            event.currentTarget
                        ) {
                            closeTicketModal();
                        }

                    }}
                >

                    <div className="main-admin-support-modal">

                        {/* MODAL HEADER */}

                        <div className="main-admin-support-modal-header">

                            <div>

                                <span className="detail-ticket-number">
                                    Ticket #
                                    {selectedTicket.id}
                                </span>

                                <h2>
                                    {selectedTicket.subject}
                                </h2>

                            </div>


                            <div className="main-admin-support-modal-header-right">

                                <span
                                    className={`main-admin-support-status-badge large ${
                                        selectedTicket.status
                                            ?.toLowerCase()
                                            .replace(
                                                "_",
                                                "-"
                                            ) || ""
                                    }`}
                                >
                                    {getStatusLabel(
                                        selectedTicket.status
                                    )}
                                </span>


                                <button
                                    type="button"
                                    className="main-admin-support-modal-close"
                                    onClick={
                                        closeTicketModal
                                    }
                                    disabled={updating}
                                    aria-label="Close"
                                >
                                    ×
                                </button>

                            </div>

                        </div>


                        {/* MODAL BODY */}

                        <div className="main-admin-support-modal-body">

                            {/* REQUESTER */}

                            <div className="main-admin-support-detail-section">

                                <h3>
                                    Requester Information
                                </h3>


                                <div className="main-admin-support-detail-grid">

                                    <div>

                                        <span>
                                            Raised By
                                        </span>

                                        <strong>
                                            {selectedTicket.raisedByName ||
                                                "—"}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Role
                                        </span>

                                        <strong>
                                            {getRoleLabel(
                                                selectedTicket.raisedByRole
                                            )}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Community
                                        </span>

                                        <strong>
                                            {selectedTicket.communityName ||
                                                "Platform"}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Ticket Type
                                        </span>

                                        <strong>
                                            {selectedTicket.ticketType ||
                                                "APPLICATION"}
                                        </strong>

                                    </div>

                                </div>

                            </div>


                            {/* DESCRIPTION */}

                            <div className="main-admin-support-detail-section">

                                <h3>
                                    Concern Details
                                </h3>

                                <div className="main-admin-support-description">
                                    {selectedTicket.description}
                                </div>

                            </div>


                            {/* TICKET INFORMATION */}

                            <div className="main-admin-support-detail-section">

                                <h3>
                                    Ticket Information
                                </h3>


                                <div className="main-admin-support-detail-grid">

                                    <div>

                                        <span>
                                            Priority
                                        </span>

                                        <strong>
                                            {getPriorityLabel(
                                                selectedTicket.priority
                                            )}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Created
                                        </span>

                                        <strong>
                                            {formatDate(
                                                selectedTicket.createdAt
                                            )}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Last Updated
                                        </span>

                                        <strong>
                                            {formatDate(
                                                selectedTicket.updatedAt
                                            )}
                                        </strong>

                                    </div>


                                    <div>

                                        <span>
                                            Resolved At
                                        </span>

                                        <strong>
                                            {formatDate(
                                                selectedTicket.resolvedAt
                                            )}
                                        </strong>

                                    </div>

                                </div>

                            </div>


                            {/* EXISTING RESOLUTION */}

                            {selectedTicket.resolution && (

                                <div className="main-admin-support-existing-resolution">

                                    <div className="resolution-title">

                                        <span>
                                            ✓
                                        </span>

                                        Previous Resolution

                                    </div>


                                    <p>
                                        {selectedTicket.resolution}
                                    </p>


                                    {selectedTicket.resolvedByName && (

                                        <small>

                                            Resolved by{" "}

                                            <strong>
                                                {
                                                    selectedTicket.resolvedByName
                                                }
                                            </strong>

                                        </small>

                                    )}

                                </div>

                            )}


                            {/* MANAGE TICKET */}

                            <div className="main-admin-support-update">

                                <h3>
                                    Manage Ticket
                                </h3>


                                <div className="main-admin-support-update-field">

                                    <label>
                                        Status
                                    </label>


                                    <select
                                        value={updateStatus}
                                        onChange={(e) =>
                                            setUpdateStatus(
                                                e.target.value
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

                                </div>


                                {updateStatus ===
                                    "RESOLVED" && (

                                        <div className="main-admin-support-update-field">

                                            <label>
                                                Resolution / Reply
                                            </label>


                                            <textarea
                                                value={resolution}
                                                onChange={(e) =>
                                                    setResolution(
                                                        e.target.value
                                                    )
                                                }
                                                placeholder="Enter the resolution or reply for this application ticket..."
                                                rows="5"
                                            />

                                        </div>

                                    )}


                                <div className="main-admin-support-modal-actions">

                                    <button
                                        type="button"
                                        className="main-admin-support-cancel-button"
                                        onClick={
                                            closeTicketModal
                                        }
                                        disabled={updating}
                                    >
                                        Cancel
                                    </button>


                                    <button
                                        type="button"
                                        className="main-admin-support-update-button"
                                        onClick={
                                            handleUpdateTicket
                                        }
                                        disabled={updating}
                                    >
                                        {updating
                                            ? "Updating..."
                                            : "Update Ticket"}
                                    </button>

                                </div>

                            </div>

                        </div>

                    </div>

                </div>

            )}


            <AIAssistant />

        </div>
    );
}

export default MainAdminSupport;