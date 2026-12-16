
import { useNavigate } from 'react-router-dom'
import { useEffect, useState } from 'react'
import './ResidentHome.css'
import AIAssistant from './components/AIAssistant/AIAssistant'

function ResidentHome() {

    const navigate = useNavigate()

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const [latestReading, setLatestReading] = useState(null)
    const [latestInvoice, setLatestInvoice] = useState(null)
    const [loadingDashboard, setLoadingDashboard] = useState(true)

    useEffect(() => {

        const fetchDashboardData = async () => {

            if (!resident?.id) {
                setLoadingDashboard(false)
                return
            }

            const token =
                localStorage.getItem('residentToken')

            try {

                const headers = {
                    Authorization: `Bearer ${token}`
                }

                // -----------------------------------------
                // FETCH METER READINGS
                // -----------------------------------------

                const meterResponse = await fetch(
                    `/api/meter-readings/resident/${resident.id}`,
                    {
                        headers
                    }
                )

                if (meterResponse.ok) {

                    const readings =
                        await meterResponse.json()

                    if (
                        Array.isArray(readings) &&
                        readings.length > 0
                    ) {

                        const sortedReadings =
                            [...readings].sort(
                                (a, b) =>
                                    new Date(
                                        b.readingDate ||
                                        b.createdAt
                                    ) -
                                    new Date(
                                        a.readingDate ||
                                        a.createdAt
                                    )
                            )

                        setLatestReading(
                            sortedReadings[0]
                        )
                    }
                }

                // -----------------------------------------
                // FETCH RESIDENT INVOICES
                // -----------------------------------------

                const invoiceResponse = await fetch(
                    `/api/invoices/resident/${resident.id}`,
                    {
                        headers
                    }
                )

                if (invoiceResponse.ok) {

                    const invoices =
                        await invoiceResponse.json()

                    if (
                        Array.isArray(invoices) &&
                        invoices.length > 0
                    ) {

                        setLatestInvoice(
                            invoices[0]
                        )
                    }
                }

            } catch (error) {

                console.error(
                    'Unable to load resident dashboard data:',
                    error
                )

            } finally {

                setLoadingDashboard(false)
            }
        }

        fetchDashboardData()

    }, [resident?.id])

    return (
        <>
            {/* =================================================
                COMMUNITY INFO
            ================================================= */}

            <section className="resident-community">

                <div>

                    <p className="community-label">
                        YOUR COMMUNITY
                    </p>

                    <h2>
                        {resident?.community?.communityName ||
                            'Community'}
                    </h2>

                    <p>
                        Welcome to your Resident Dashboard
                    </p>

                </div>


                <div className="community-drop">

    <span className="community-water-drop">
        💧
    </span>



                </div>

            </section>


            {/* =================================================
                HOUSEHOLD INFORMATION
            ================================================= */}

            <section className="household-section">

                <div className="section-title">

                    <div>

                        <p className="community-label">
                            HOUSEHOLD
                        </p>

                        <h2>
                            Household Information
                        </h2>

                    </div>

                </div>


                <div className="household-grid">

                    {/* FLAT NUMBER */}

                    <div className="household-card">

                        <div className="household-card-icon">
                            🏠
                        </div>

                        <div>

                            <span>
                                Flat Number
                            </span>

                            <strong>
                                {resident?.flatNumber || 'N/A'}
                            </strong>

                        </div>

                    </div>


                    {/* METER NUMBER */}

                    <div className="household-card">

                        <div className="household-card-icon">
                            💧
                        </div>

                        <div>

                            <span>
                                Meter Number
                            </span>

                            <strong>
                                {resident?.meterNumber || 'N/A'}
                            </strong>

                        </div>

                    </div>


                    {/* ACCOUNT STATUS */}

                    <div className="household-card">

                        <div className="household-card-icon">
                            ✓
                        </div>

                        <div>

                            <span>
                                Account Status
                            </span>

                            <strong
                                className={
                                    resident?.enabled
                                        ? 'status-active'
                                        : 'status-inactive'
                                }
                            >
                                {resident?.enabled
                                    ? 'Active'
                                    : 'Inactive'}
                            </strong>

                        </div>

                    </div>

                </div>

            </section>


            {/* =================================================
                WATER USAGE
            ================================================= */}

            <section className="usage-section">

                <div className="section-title">

                    <div>

                        <p className="community-label">
                            WATER MANAGEMENT
                        </p>

                        <h2>
                            Water Usage Overview
                        </h2>

                    </div>


                    <button
                        className="view-all-btn"
                        onClick={() =>
                            navigate(
                                '/resident/usage-history'
                            )
                        }
                    >
                        View Usage History →
                    </button>

                </div>


                <div className="usage-grid">

                    {/* CURRENT USAGE */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            💧
                        </div>

                        <span className="usage-card-label">
                            Current Usage
                        </span>

                        <strong>
                            {loadingDashboard
                                ? '...'
                                : `${latestInvoice?.consumptionKl ?? 0} KL`}
                        </strong>

                        <p>
                            This month
                        </p>

                    </div>


                    {/* METER READING */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            ▣
                        </div>

                        <span className="usage-card-label">
                            Meter Reading
                        </span>

                        <strong>
                            {loadingDashboard
                                ? '...'
                                : latestReading?.currentReading ?? 'N/A'}
                        </strong>

                        <p>
                            Latest reading
                        </p>

                    </div>


                    {/* CURRENT BILL */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            ₹
                        </div>

                        <span className="usage-card-label">
                            Current Bill
                        </span>

                        <strong>
                            {loadingDashboard
                                ? '...'
                                : `₹${Number(
                                    latestInvoice?.totalAmount ?? 0
                                ).toFixed(2)}`}
                        </strong>

                        <p>
                            Current billing cycle
                        </p>

                    </div>


                    {/* BILL STATUS */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            ₹
                        </div>

                        <span className="usage-card-label">
                            Bill Status
                        </span>

                        <strong
                            className={
                                latestInvoice?.status === 'PAID'
                                    ? 'status-active'
                                    : 'pending-status'
                            }
                        >
                            {loadingDashboard
                                ? '...'
                                : latestInvoice?.status || 'No Bill'}
                        </strong>
                        <p>
                            {latestInvoice?.status === 'PAID'
                                ? 'Payment completed'
                                : latestInvoice
                                    ? 'Payment required'
                                    : 'No current bill'}
                        </p>

                    </div>

                </div>

            </section>


            {/* =================================================
                RECENT ACTIVITY
            ================================================= */}

            <section className="activity-section">

                <div className="section-title">

                    <div>

                        <p className="community-label">
                            RECENT ACTIVITY
                        </p>

                        <h2>
                            Recent Updates
                        </h2>

                    </div>

                </div>


                <div className="activity-list">

                    {/* METER READING */}

                    <div className="activity-item">

                        <div className="activity-icon">
                            💧
                        </div>

                        <div className="activity-content">

                            <strong>
                                Latest meter reading recorded
                            </strong>

                            <p>
                                Meter reading: {
                                latestReading?.currentReading ?? 'N/A'
                            }
                            </p>

                        </div>

                        <span className="activity-time">
                            Recently
                        </span>

                    </div>


                    {/* BILL */}

                    <div className="activity-item">

                        <div className="activity-icon">
                            ₹
                        </div>

                        <div className="activity-content">

                            <strong>
                                New bill generated
                            </strong>

                            <p>
                                Amount due: ₹{
                                Number(
                                    latestInvoice?.totalAmount ?? 0
                                ).toFixed(2)
                            }
                            </p>
                        </div>

                        <span className="activity-time">
                            Recently
                        </span>

                    </div>


                    {/* NOTIFICATIONS */}

                    <div className="activity-item">

                        <div className="activity-icon">
                            🔔
                        </div>

                        <div className="activity-content">

                            <strong>
                                Check your notifications
                            </strong>

                            <p>
                                View announcements and updates
                            </p>

                        </div>

                        <button
                            className="activity-action"
                            onClick={() =>
                                navigate(
                                    '/resident/notifications'
                                )
                            }
                        >
                            View →
                        </button>

                    </div>

                </div>

            </section>


            {/* =================================================
                AI ASSISTANT
            ================================================= */}

            <AIAssistant />

        </>
    )
}

export default ResidentHome