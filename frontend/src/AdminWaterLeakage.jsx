import React, { useEffect, useMemo, useState } from "react";
import "./AdminWaterLeakage.css";

const API_BASE = "/api/water-leakages";

function AdminWaterLeakage() {
    const [leakages, setLeakages] = useState([]);
    const [loading, setLoading] = useState(true);

    const [searchText, setSearchText] = useState("");
    const [statusFilter, setStatusFilter] = useState("ALL");
    const [locationFilter, setLocationFilter] = useState("ALL");
    const [priorityFilter, setPriorityFilter] = useState("ALL");

    const [showReportModal, setShowReportModal] = useState(false);
    const [selectedLeakage, setSelectedLeakage] = useState(null);

    const [formData, setFormData] = useState({
        location: "",
        leakageType: "",
        description: "",
        priority: "MEDIUM",
        remarks: ""
    });

    const [updateStatus, setUpdateStatus] = useState("OPEN");
    const [updateRemarks, setUpdateRemarks] = useState("");
    const [saving, setSaving] = useState(false);

    // =========================================================
    // GET LEAKAGES
    // =========================================================

    const fetchLeakages = async () => {
        try {
            setLoading(true);

            const token = localStorage.getItem("adminToken");

            const response = await fetch(API_BASE, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error("Failed to fetch water leakages");
            }

            const data = await response.json();

            setLeakages(data);
        } catch (error) {
            console.error("Error fetching leakages:", error);
            //alert("Unable to load water leakage reports.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchLeakages();
    }, []);

    // =========================================================
    // SUMMARY COUNTS
    // =========================================================

    const totalReports = leakages.length;

    const openReports = leakages.filter(
        leakage => leakage.status === "OPEN"
    ).length;

    const investigatingReports = leakages.filter(
        leakage => leakage.status === "IN_PROGRESS"
    ).length;

    const resolvedReports = leakages.filter(
        leakage => leakage.status === "RESOLVED"
    ).length;

    // =========================================================
    // LOCATION OPTIONS
    // =========================================================

    const locationOptions = useMemo(() => {
        const locations = leakages
            .map(leakage => leakage.location)
            .filter(Boolean);

        return [...new Set(locations)];
    }, [leakages]);

    // =========================================================
    // FILTER LEAKAGES
    // =========================================================

    const filteredLeakages = useMemo(() => {

        const search = searchText
            .trim()
            .toLowerCase();

        return leakages.filter(leakage => {

            const leakageId =
                `L-${String(leakage.id).padStart(2, "0")}`;

            const location =
                (leakage.location || "").toLowerCase();

            const leakageType =
                (leakage.leakageType || "").toLowerCase();

            const matchesSearch =
                !search ||
                leakageId.toLowerCase().includes(search) ||
                String(leakage.id).includes(search) ||
                location.includes(search) ||
                leakageType.includes(search);

            const matchesStatus =
                statusFilter === "ALL" ||
                leakage.status === statusFilter;

            const matchesLocation =
                locationFilter === "ALL" ||
                leakage.location === locationFilter;

            const matchesPriority =
                priorityFilter === "ALL" ||
                leakage.priority === priorityFilter;

            return (
                matchesSearch &&
                matchesStatus &&
                matchesLocation &&
                matchesPriority
            );
        });

    }, [
        leakages,
        searchText,
        statusFilter,
        locationFilter,
        priorityFilter
    ]);

    // =========================================================
    // FORMATTERS
    // =========================================================

    const formatLeakageId = id => {
        return `L-${String(id).padStart(2, "0")}`;
    };

    const formatStatus = status => {

        if (status === "IN_PROGRESS") {
            return "Investigating";
        }

        if (status === "OPEN") {
            return "Open";
        }

        if (status === "RESOLVED") {
            return "Resolved";
        }

        return status;
    };

    const formatPriority = priority => {
        if (!priority) return "";

        return (
            priority.charAt(0) +
            priority.slice(1).toLowerCase()
        );
    };

    const formatLeakageType = type => {

        if (!type) return "";

        const value = type
            .toLowerCase()
            .replaceAll("_", " ");

        return value.charAt(0).toUpperCase() +
            value.slice(1);
    };

    const formatDateTime = dateValue => {

        if (!dateValue) {
            return "—";
        }

        const date = new Date(dateValue);

        return date.toLocaleString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    };

    // =========================================================
    // OPEN DETAILS
    // =========================================================

    const openLeakageDetails = async leakage => {

        try {

            const token =
                localStorage.getItem("adminToken")

            const response = await fetch(
                `${API_BASE}/${leakage.id}`,
                {
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            );

            if (!response.ok) {
                throw new Error(
                    "Failed to fetch leakage details"
                );
            }

            const data = await response.json();

            setSelectedLeakage(data);

            setUpdateStatus(
                data.status || "OPEN"
            );

            setUpdateRemarks(
                data.remarks || ""
            );

        } catch (error) {

            console.error(
                "Error fetching leakage details:",
                error
            );

            alert(
                "Unable to load leakage details."
            );
        }
    };

    // =========================================================
    // REPORT FORM
    // =========================================================

    const openReportModal = () => {

        setFormData({
            location: "",
            leakageType: "",
            description: "",
            priority: "MEDIUM",
            remarks: ""
        });

        setShowReportModal(true);
    };

    const closeReportModal = () => {
        if (!saving) {
            setShowReportModal(false);
        }
    };

    const handleFormChange = event => {

        const {
            name,
            value
        } = event.target;

        setFormData(previous => ({
            ...previous,
            [name]: value
        }));
    };

    // =========================================================
    // CREATE LEAKAGE
    // =========================================================

    const handleCreateLeakage = async event => {

        event.preventDefault();

        if (!formData.location.trim()) {
            alert("Please enter the leakage location.");
            return;
        }

        if (!formData.leakageType.trim()) {
            alert("Please enter the leakage type.");
            return;
        }

        try {

            setSaving(true);

            const token =
                localStorage.getItem("adminToken")
            const response = await fetch(
                API_BASE,
                {
                    method: "POST",
                    headers: {
                        "Content-Type":
                            "application/json",
                        Authorization:
                            `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        location:
                            formData.location.trim(),

                        leakageType:
                            formData.leakageType.trim(),

                        description:
                            formData.description.trim(),

                        priority:
                        formData.priority,

                        remarks:
                            formData.remarks.trim()
                    })
                }
            );

            if (!response.ok) {

                const errorText =
                    await response.text();

                throw new Error(errorText);
            }

            setShowReportModal(false);

            await fetchLeakages();

            alert(
                "Water leakage reported successfully."
            );

        } catch (error) {

            console.error(
                "Error creating leakage:",
                error
            );

            alert(
                "Unable to report water leakage."
            );

        } finally {
            setSaving(false);
        }
    };

    // =========================================================
    // UPDATE LEAKAGE
    // =========================================================

    const handleUpdateLeakage = async () => {

        if (!selectedLeakage) {
            return;
        }

        if (
            updateStatus === "RESOLVED" &&
            !updateRemarks.trim()
        ) {
            alert(
                "Please enter admin notes before resolving the leakage."
            );
            return;
        }

        try {

            setSaving(true);

            const token =
                localStorage.getItem("adminToken")

            const response = await fetch(
                `${API_BASE}/${selectedLeakage.id}`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type":
                            "application/json",
                        Authorization:
                            `Bearer ${token}`
                    },
                    body: JSON.stringify({
                        status:
                        updateStatus,

                        remarks:
                            updateRemarks.trim()
                    })
                }
            );

            if (!response.ok) {

                const errorText =
                    await response.text();

                throw new Error(errorText);
            }

            const updated =
                await response.json();

            setSelectedLeakage(updated);

            setUpdateStatus(
                updated.status
            );

            setUpdateRemarks(
                updated.remarks || ""
            );

            await fetchLeakages();

            alert(
                "Leakage updated successfully."
            );

        } catch (error) {

            console.error(
                "Error updating leakage:",
                error
            );

            alert(
                "Unable to update leakage."
            );

        } finally {
            setSaving(false);
        }
    };

    // =========================================================
    // DELETE LEAKAGE
    // =========================================================

    const handleDeleteLeakage = async () => {

        if (!selectedLeakage) {
            return;
        }

        const confirmed =
            window.confirm(
                "Are you sure you want to delete this leakage report?"
            );

        if (!confirmed) {
            return;
        }

        try {

            setSaving(true);

            const token =
                localStorage.getItem("adminToken")



            const response = await fetch(
                `${API_BASE}/${selectedLeakage.id}`,
                {
                    method: "DELETE",
                    headers: {
                        Authorization:
                            `Bearer ${token}`
                    }
                }
            );

            if (!response.ok) {
                throw new Error(
                    "Failed to delete leakage"
                );
            }

            setSelectedLeakage(null);

            await fetchLeakages();

            alert(
                "Leakage report deleted successfully."
            );

        } catch (error) {

            console.error(
                "Error deleting leakage:",
                error
            );

            alert(
                "Unable to delete leakage."
            );

        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="admin-water-leakage-page">

            {/* =====================================================
                PAGE HEADER
            ===================================================== */}

            <div className="water-leakage-page-header">



                <button
                    className="report-leakage-btn"
                    onClick={openReportModal}
                >
                    <span>+</span>
                    Report Leakage
                </button>

            </div>


            {/* =====================================================
                SUMMARY CARDS
            ===================================================== */}

            <div className="leakage-summary-grid">

                <div className="leakage-summary-card">

                    <span className="summary-label">
                        Total Reports
                    </span>

                    <strong>
                        {totalReports}
                    </strong>

                </div>


                <div className="leakage-summary-card">

                    <span className="summary-label">
                        Open
                    </span>

                    <strong>
                        {openReports}
                    </strong>

                </div>


                <div className="leakage-summary-card">

                    <span className="summary-label">
                        Investigating
                    </span>

                    <strong>
                        {investigatingReports}
                    </strong>

                </div>


                <div className="leakage-summary-card">

                    <span className="summary-label">
                        Resolved
                    </span>

                    <strong>
                        {resolvedReports}
                    </strong>

                </div>

            </div>


            {/* =====================================================
                REPORT TABLE
            ===================================================== */}

            <div className="leakage-reports-section">

                <div className="leakage-section-title">
                    Leakage Reports
                </div>


                <div className="leakage-filter-row">

                    <div className="leakage-search-wrapper">

                        <input
                            type="text"
                            placeholder="Search..."
                            value={searchText}
                            onChange={event =>
                                setSearchText(
                                    event.target.value
                                )
                            }
                        />

                    </div>


                    <select
                        value={statusFilter}
                        onChange={event =>
                            setStatusFilter(
                                event.target.value
                            )
                        }
                    >
                        <option value="ALL">
                            Status
                        </option>

                        <option value="OPEN">
                            Open
                        </option>

                        <option value="IN_PROGRESS">
                            Investigating
                        </option>

                        <option value="RESOLVED">
                            Resolved
                        </option>

                    </select>


                    <select
                        value={locationFilter}
                        onChange={event =>
                            setLocationFilter(
                                event.target.value
                            )
                        }
                    >

                        <option value="ALL">
                            Location
                        </option>

                        {locationOptions.map(
                            location => (
                                <option
                                    key={location}
                                    value={location}
                                >
                                    {location}
                                </option>
                            )
                        )}

                    </select>


                    <select
                        value={priorityFilter}
                        onChange={event =>
                            setPriorityFilter(
                                event.target.value
                            )
                        }
                    >

                        <option value="ALL">
                            Priority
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


                <div className="leakage-table-wrapper">

                    <table className="leakage-table">

                        <thead>

                        <tr>

                            <th>ID</th>
                            <th>Location</th>
                            <th>Type</th>
                            <th>Priority</th>
                            <th>Status</th>
                            <th>Action</th>

                        </tr>

                        </thead>

                        <tbody>

                        {loading ? (

                            <tr>
                                <td
                                    colSpan="6"
                                    className="leakage-empty-cell"
                                >
                                    Loading leakage reports...
                                </td>
                            </tr>

                        ) : filteredLeakages.length === 0 ? (

                            <tr>
                                <td
                                    colSpan="6"
                                    className="leakage-empty-cell"
                                >
                                    No leakage reports found.
                                </td>
                            </tr>

                        ) : (

                            filteredLeakages.map(
                                leakage => (

                                    <tr
                                        key={leakage.id}
                                    >

                                        <td>
                                                <span className="leakage-id">
                                                    {formatLeakageId(
                                                        leakage.id
                                                    )}
                                                </span>
                                        </td>

                                        <td>
                                            {leakage.location}
                                        </td>

                                        <td>
                                            {formatLeakageType(
                                                leakage.leakageType
                                            )}
                                        </td>

                                        <td>

                                                <span
                                                    className={`leakage-priority priority-${(
                                                        leakage.priority ||
                                                        ""
                                                    ).toLowerCase()}`}
                                                >
                                                    {formatPriority(
                                                        leakage.priority
                                                    )}
                                                </span>

                                        </td>

                                        <td>

                                                <span
                                                    className={`leakage-status status-${(
                                                        leakage.status ||
                                                        ""
                                                    ).toLowerCase()}`}
                                                >
                                                    {formatStatus(
                                                        leakage.status
                                                    )}
                                                </span>

                                        </td>

                                        <td>

                                            <button
                                                className="leakage-view-btn"
                                                onClick={() =>
                                                    openLeakageDetails(
                                                        leakage
                                                    )
                                                }
                                            >
                                                View
                                            </button>

                                        </td>

                                    </tr>

                                )
                            )

                        )}

                        </tbody>

                    </table>

                </div>

            </div>


            {/* =====================================================
                REPORT LEAKAGE MODAL
            ===================================================== */}

            {showReportModal && (

                <div className="water-leakage-overlay">

                    <div className="water-leakage-modal report-modal">

                        <div className="water-leakage-modal-header">

                            <div>
                                <h2>
                                    Report Leakage
                                </h2>

                                <p>
                                    Record a new water leakage issue
                                </p>
                            </div>

                            <button
                                className="water-leakage-close-btn"
                                onClick={closeReportModal}
                            >
                                ×
                            </button>

                        </div>


                        <form
                            onSubmit={
                                handleCreateLeakage
                            }
                        >

                            <div className="water-leakage-form-grid">

                                <div className="water-leakage-form-group">

                                    <label>
                                        Location
                                    </label>

                                    <input
                                        type="text"
                                        name="location"
                                        value={
                                            formData.location
                                        }
                                        onChange={
                                            handleFormChange
                                        }
                                        placeholder="Example: Block A - Ground Floor"
                                    />

                                </div>


                                <div className="water-leakage-form-group">

                                    <label>
                                        Leakage Type
                                    </label>

                                    <input
                                        type="text"
                                        name="leakageType"
                                        value={
                                            formData.leakageType
                                        }
                                        onChange={
                                            handleFormChange
                                        }
                                        placeholder="Example: PIPE"
                                    />

                                </div>


                                <div className="water-leakage-form-group">

                                    <label>
                                        Priority
                                    </label>

                                    <select
                                        name="priority"
                                        value={
                                            formData.priority
                                        }
                                        onChange={
                                            handleFormChange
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


                                <div className="water-leakage-form-group full-width">

                                    <label>
                                        Description
                                    </label>

                                    <textarea
                                        name="description"
                                        value={
                                            formData.description
                                        }
                                        onChange={
                                            handleFormChange
                                        }
                                        placeholder="Describe the leakage issue..."
                                        rows="4"
                                    />

                                </div>


                                <div className="water-leakage-form-group full-width">

                                    <label>
                                        Admin Notes
                                    </label>

                                    <textarea
                                        name="remarks"
                                        value={
                                            formData.remarks
                                        }
                                        onChange={
                                            handleFormChange
                                        }
                                        placeholder="Add any initial notes..."
                                        rows="3"
                                    />

                                </div>

                            </div>


                            <div className="water-leakage-modal-actions">

                                <button
                                    type="button"
                                    className="water-leakage-cancel-btn"
                                    onClick={
                                        closeReportModal
                                    }
                                    disabled={saving}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    className="water-leakage-save-btn"
                                    disabled={saving}
                                >
                                    {saving
                                        ? "Saving..."
                                        : "Report Leakage"}
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}


            {/* =====================================================
                LEAKAGE DETAILS MODAL
            ===================================================== */}

            {selectedLeakage && (

                <div className="water-leakage-overlay">

                    <div className="water-leakage-modal details-modal">

                        <div className="water-leakage-modal-header">

                            <div>
                                <h2>
                                    Leakage Details
                                </h2>
                            </div>

                            <button
                                className="water-leakage-close-btn"
                                onClick={() =>
                                    setSelectedLeakage(null)
                                }
                                disabled={saving}
                            >
                                ×
                            </button>

                        </div>


                        <div className="leakage-details-body">

                            <div className="leakage-details-grid">

                                <div className="detail-item">
                                    <span>
                                        Leakage ID
                                    </span>

                                    <strong>
                                        {formatLeakageId(
                                            selectedLeakage.id
                                        )}
                                    </strong>
                                </div>


                                <div className="detail-item">
                                    <span>
                                        Location
                                    </span>

                                    <strong>
                                        {selectedLeakage.location}
                                    </strong>
                                </div>


                                <div className="detail-item">
                                    <span>
                                        Leakage Type
                                    </span>

                                    <strong>
                                        {formatLeakageType(
                                            selectedLeakage.leakageType
                                        )}
                                    </strong>
                                </div>


                                <div className="detail-item">
                                    <span>
                                        Priority
                                    </span>

                                    <strong>
                                        {formatPriority(
                                            selectedLeakage.priority
                                        )}
                                    </strong>
                                </div>


                                <div className="detail-item">
                                    <span>
                                        Reported On
                                    </span>

                                    <strong>
                                        {formatDateTime(
                                            selectedLeakage.reportedDate
                                        )}
                                    </strong>
                                </div>

                            </div>


                            <div className="leakage-detail-section">

                                <label>
                                    Description
                                </label>

                                <div className="leakage-detail-box">
                                    {selectedLeakage.description ||
                                        "No description provided."}
                                </div>

                            </div>


                            <div className="leakage-detail-section">

                                <label>
                                    Status
                                </label>

                                <select
                                    value={
                                        updateStatus
                                    }
                                    onChange={event =>
                                        setUpdateStatus(
                                            event.target.value
                                        )
                                    }
                                >

                                    <option value="OPEN">
                                        Open
                                    </option>

                                    <option value="IN_PROGRESS">
                                        Investigating
                                    </option>

                                    <option value="RESOLVED">
                                        Resolved
                                    </option>

                                </select>

                            </div>


                            <div className="leakage-detail-section">

                                <label>
                                    Admin Notes
                                </label>

                                <textarea
                                    value={
                                        updateRemarks
                                    }
                                    onChange={event =>
                                        setUpdateRemarks(
                                            event.target.value
                                        )
                                    }
                                    placeholder="Add notes about the leakage..."
                                    rows="4"
                                />

                            </div>

                        </div>


                        <div className="water-leakage-modal-actions">

                            <button
                                type="button"
                                className="water-leakage-delete-btn"
                                onClick={
                                    handleDeleteLeakage
                                }
                                disabled={saving}
                            >
                                Delete
                            </button>

                            <div className="water-leakage-action-right">

                                <button
                                    type="button"
                                    className="water-leakage-cancel-btn"
                                    onClick={() =>
                                        setSelectedLeakage(null)
                                    }
                                    disabled={saving}
                                >
                                    Close
                                </button>

                                <button
                                    type="button"
                                    className="water-leakage-save-btn"
                                    onClick={
                                        handleUpdateLeakage
                                    }
                                    disabled={saving}
                                >
                                    {saving
                                        ? "Updating..."
                                        : "Update Leakage"}
                                </button>

                            </div>

                        </div>

                    </div>

                </div>

            )}

        </div>
    );
}

export default AdminWaterLeakage;