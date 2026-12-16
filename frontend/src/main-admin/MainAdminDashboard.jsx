import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function MainAdminDashboard() {

    const navigate = useNavigate()

    const [status, setStatus] = useState(null)
    const [waterSummary, setWaterSummary] = useState(null)
    const [monthlyUsage, setMonthlyUsage] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {

        const token = localStorage.getItem('mainAdminToken')

        if (!token) {
            navigate('/main-admin/login')
            return
        }

        const loadPlatformStatus = async () => {

            try {

                const response = await fetch(
                    '/api/auth/main-admin/platform-status',
                    {
                        method: 'PUT',
                        headers: {
                            'Content-Type': 'application/json',
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                const data = await response.json()

                if (!response.ok) {
                    throw new Error(
                        data.message ||
                        data.error ||
                        'Unable to load platform status'
                    )
                }

                const waterResponse = await fetch(
                    '/api/auth/main-admin/water-summary',
                    {
                        method: 'GET',
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                const waterData = await waterResponse.json()

                if (!waterResponse.ok) {
                    throw new Error(
                        waterData.message ||
                        waterData.error ||
                        'Unable to load water summary'
                    )
                }

                setWaterSummary(waterData)

                setStatus(data)
                const monthlyResponse = await fetch(
                    '/api/auth/main-admin/monthly-water-usage',
                    {
                        method: 'GET',
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                const monthlyData = await monthlyResponse.json()

                if (!monthlyResponse.ok) {
                    throw new Error(
                        monthlyData.message ||
                        monthlyData.error ||
                        'Unable to load monthly water usage'
                    )
                }

                setMonthlyUsage(monthlyData.slice(-12))

            } catch (error) {

                setError(error.message)

            } finally {

                setLoading(false)

            }
        }

        loadPlatformStatus()

    }, [navigate])

    if (loading) {
        return (
            <div className="main-admin-loading">
                Loading Main Admin Dashboard...
            </div>
        )
    }

    if (error) {
        return (
            <div className="main-admin-error-page">
                <p>{error}</p>

                <button
                    onClick={() => navigate('/main-admin/login')}
                >
                    Back to Login
                </button>
            </div>
        )
    }

    return (
        <div className="main-admin-dashboard">

            {/* Welcome Section */}
            <section className="main-admin-welcome">

                <h1>Welcome, Main Admin!</h1>

                <p>
                    Here's an overview of the Water Master platform.
                </p>

            </section>

            {/* Statistics Cards */}
            <section className="main-admin-stat-grid">

                <div className="main-admin-stat-card">

                    <div className="main-admin-stat-icon community-icon">
                        ▦
                    </div>

                    <div className="main-admin-stat-content">
                        <h3>Total Communities</h3>

                        <strong>
                            {status?.totalCommunities ?? 0}
                        </strong>

                        <span>
                            Registered communities
                        </span>
                    </div>

                </div>

                <div className="main-admin-stat-card">

                    <div className="main-admin-stat-icon active-icon">
                        ◉
                    </div>

                    <div className="main-admin-stat-content">
                        <h3>Active Communities</h3>

                        <strong>
                            {status?.activeCommunities ?? 0}
                        </strong>

                        <span>
                            Currently active
                        </span>
                    </div>

                </div>

                <div className="main-admin-stat-card">

                    <div className="main-admin-stat-icon blocked-icon">
                        ⊘
                    </div>

                    <div className="main-admin-stat-content">
                        <h3>Blocked Communities</h3>

                        <strong>
                            {status?.blockedCommunities ?? 0}
                        </strong>

                        <span>
                            Currently blocked
                        </span>
                    </div>

                </div>

                <div className="main-admin-stat-card">

                    <div className="main-admin-stat-icon resident-icon">
                        ◯
                    </div>

                    <div className="main-admin-stat-content">
                        <h3>Residents</h3>

                        <strong>
                            {status?.totalResidents ?? 0}
                        </strong>

                        <span>
                            Registered residents
                        </span>
                    </div>

                </div>

                {/* Water Recorded - LAST */}
                <div className="main-admin-stat-card">

                    <div className="main-admin-stat-icon water-icon">
                        💧
                    </div>

                    <div className="main-admin-stat-content">
                        <h3>Water Recorded</h3>
                        <strong className="water-recorded-value">
                            {waterSummary?.totalWaterRecorded ?? 0} L
                        </strong>

                        <span>
                            Total water usage (liters)
                        </span>
                    </div>

                </div>

            </section>

            {/* Water Usage Summary */}
            <section className="main-admin-water-summary">

                <div className="main-admin-water-summary-left">

                    <div className="main-admin-water-drop">
                        💧
                    </div>

                    <div className="main-admin-water-total">

                        <h2>Total Water Recorded</h2>
                        <strong>
                            {waterSummary?.totalWaterRecorded ?? 0} L
                        </strong>

                        <p>
                            From all communities
                        </p>

                    </div>

                </div>

                <div className="main-admin-water-details">

                    <div className="water-detail-item">

                        <span className="water-detail-icon">
                            ▦
                        </span>

                        <div>
                            <small>Communities</small>

                            <strong>
                                {status?.totalCommunities ?? 0}
                            </strong>
                        </div>

                    </div>

                    <div className="water-detail-item">

                        <span className="water-detail-icon">
                            ◯
                        </span>

                        <div>
                            <small>Residents</small>

                            <strong>
                                {status?.totalResidents ?? 0}
                            </strong>
                        </div>

                    </div>

                    <div className="water-detail-item">

                        <span className="water-detail-icon">
                            ◉
                        </span>

                        <div>
                            <small>Meters</small>
                            <strong>
                                {waterSummary?.totalMeters ?? 0}
                            </strong>

                        </div>

                    </div>

                </div>

                <div className="main-admin-water-trend">

                    <h2>Water Usage Trend</h2>



                    <div className="main-admin-trend-chart">

                        {monthlyUsage.length === 0 ? (

                            <div className="main-admin-no-data">
                                No water usage data available
                            </div>

                        ) : (

                            <div className="main-admin-bars">

                                {monthlyUsage.map((item) => {

                                    const maxUsage = Math.max(
                                        ...monthlyUsage.map(
                                            usage => usage.usage
                                        )
                                    )

                                    const height =
                                        maxUsage > 0
                                            ? (item.usage / maxUsage) * 100
                                            : 0

                                    return (
                                        <div
                                            className="main-admin-bar-item"
                                            key={`${item.year}-${item.month}`}
                                        >

                                            <div className="main-admin-bar-value">
                                                {item.usage}
                                            </div>

                                            <div className="main-admin-bar-container">

                                                <div
                                                    className="main-admin-bar"
                                                    style={{
                                                        height: `${height}%`
                                                    }}
                                                    title={`${item.monthName} ${item.year}: ${item.usage} L`}
                                                />

                                            </div>

                                            <div className="main-admin-bar-label">
                                                {item.monthName}
                                            </div>

                                            <div className="main-admin-bar-year">
                                                {item.year}
                                            </div>

                                        </div>
                                    )

                                })}

                            </div>

                        )}

                    </div>

                </div>

            </section>

        </div>
    )
}

export default MainAdminDashboard