import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function MainAdminPlatformStatus() {
    const navigate = useNavigate()

    const [status, setStatus] = useState(null)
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
                setLoading(true)
                setError('')

                const statusResponse = await fetch(
                    '/api/auth/main-admin/platform-status',
                    {
                        method: 'PUT',
                        headers: {
                            'Content-Type': 'application/json',
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                const statusData = await statusResponse.json()

                if (!statusResponse.ok) {
                    throw new Error(
                        statusData.message ||
                        statusData.error ||
                        'Unable to load platform status'
                    )
                }

                setStatus(statusData)

                const usageResponse = await fetch(
                    '/api/auth/main-admin/monthly-water-usage',
                    {
                        method: 'GET',
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    }
                )

                const usageData = await usageResponse.json()

                if (!usageResponse.ok) {
                    throw new Error(
                        usageData.message ||
                        usageData.error ||
                        'Unable to load monthly water usage'
                    )
                }

                setMonthlyUsage(
                    Array.isArray(usageData) ? usageData : []
                )

            } catch (error) {
                setError(error.message)
            } finally {
                setLoading(false)
            }
        }

        loadPlatformStatus()
    }, [navigate])

    const formatAmount = (amount) => {
        if (amount === null || amount === undefined) {
            return '₹0.00'
        }

        return `₹${Number(amount).toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}`
    }

    const formatWater = (amount) => {
        if (amount === null || amount === undefined) {
            return '0.00 L'
        }

        return `${Number(amount).toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })} L`
    }

    const getMaxUsage = () => {
        if (monthlyUsage.length === 0) {
            return 1
        }

        return Math.max(
            ...monthlyUsage.map(item => Number(item.usage) || 0),
            1
        )
    }

    if (loading) {
        return (
            <div className="main-admin-page">
                <h1>Platform Status</h1>
                <p>Loading platform status...</p>
            </div>
        )
    }

    if (error) {
        return (
            <div className="main-admin-page">
                <h1>Platform Status</h1>

                <div className="main-admin-error">
                    {error}
                </div>
            </div>
        )
    }

    return (
        <div className="main-admin-page">

            <div className="main-admin-page-header">
                <div>
                    <h1>Platform Status</h1>
                    <p>
                        Monitor the current status of the Water Master platform.
                    </p>
                </div>
            </div>

            {status && (
                <>
                    {/* ============================= */}
                    {/* PLATFORM OVERVIEW               */}
                    {/* ============================= */}

                    <div className="platform-status-section">

                        <div className="platform-status-section-header">
                            <div>
                                <h2>Platform Overview</h2>
                                <p>
                                    Current platform-wide community and user status.
                                </p>
                            </div>
                        </div>

                        <div className="platform-status-grid">

                            <div className="status-card">
                                <h3>Total Communities</h3>

                                <div className="status-number">
                                    {status.totalCommunities}
                                </div>

                                <p>Registered communities</p>
                            </div>

                            <div className="status-card">
                                <h3>Active Communities</h3>

                                <div className="status-number">
                                    {status.activeCommunities}
                                </div>

                                <p>Currently active</p>
                            </div>

                            <div className="status-card">
                                <h3>Blocked Communities</h3>

                                <div className="status-number">
                                    {status.blockedCommunities}
                                </div>

                                <p>Currently blocked</p>
                            </div>

                            <div className="status-card">
                                <h3>Community Admins</h3>

                                <div className="status-number">
                                    {status.totalCommunityAdmins}
                                </div>

                                <p>Registered administrators</p>
                            </div>

                            <div className="status-card">
                                <h3>Residents</h3>

                                <div className="status-number">
                                    {status.totalResidents}
                                </div>

                                <p>Registered residents</p>
                            </div>

                        </div>

                    </div>


                    {/* ============================= */}
                    {/* WATER USAGE                     */}
                    {/* ============================= */}

                    <div className="platform-status-section">

                        <div className="platform-status-section-header">
                            <div>
                                <h2>Water Usage</h2>
                                <p>
                                    Platform-wide water consumption and meter statistics.
                                </p>
                            </div>
                        </div>

                        <div className="platform-status-grid">

                            <div className="status-card">
                                <h3>Total Water Recorded</h3>

                                <div className="status-number">
                                    {formatWater(status.totalWaterRecorded)}
                                </div>

                                <p>Total recorded consumption</p>
                            </div>

                            <div className="status-card">
                                <h3>Total Meters</h3>

                                <div className="status-number">
                                    {status.totalMeters}
                                </div>

                                <p>Registered water meters</p>
                            </div>

                            <div className="status-card">
                                <h3>Total Meter Readings</h3>

                                <div className="status-number">
                                    {status.totalMeterReadings}
                                </div>

                                <p>Recorded meter readings</p>
                            </div>

                            <div className="status-card">
                                <h3>Average Usage Per Meter</h3>

                                <div className="status-number">
                                    {formatWater(status.averageWaterUsagePerMeter)}
                                </div>

                                <p>Average recorded usage</p>
                            </div>

                            <div className="status-card">
                                <h3>Latest Meter Reading</h3>

                                <div className="status-number status-date">
                                    {status.latestMeterReadingDate || '-'}
                                </div>

                                <p>Most recent reading date</p>
                            </div>

                        </div>

                    </div>


                    {/* ============================= */}
                    {/* MONTHLY WATER USAGE            */}
                    {/* ============================= */}

                    <div className="platform-status-section">

                        <div className="platform-status-section-header">
                            <div>
                                <h2>Monthly Water Usage</h2>
                                <p>
                                    Platform-wide water consumption by month.
                                </p>
                            </div>
                        </div>

                        <div className="platform-status-chart-card">

                            {monthlyUsage.length === 0 ? (
                                <div className="platform-status-empty">
                                    No monthly water usage data available.
                                </div>
                            ) : (
                                <div className="platform-status-chart">

                                    <div className="platform-status-bars">

                                        {monthlyUsage.map((item, index) => {

                                            const usage =
                                                Number(item.usage) || 0

                                            const maxUsage =
                                                getMaxUsage()

                                            const height =
                                                Math.max(
                                                    (usage / maxUsage) * 100,
                                                    3
                                                )

                                            return (
                                                <div
                                                    className="platform-status-bar-item"
                                                    key={`${item.year}-${item.month}-${index}`}
                                                >

                                                    <div className="platform-status-bar-value">
                                                        {usage.toFixed(2)} L
                                                    </div>

                                                    <div className="platform-status-bar-container">

                                                        <div
                                                            className="platform-status-bar"
                                                            style={{
                                                                height: `${height}%`
                                                            }}
                                                        ></div>

                                                    </div>

                                                    <div className="platform-status-bar-label">
                                                        {item.monthName}
                                                    </div>

                                                    <div className="platform-status-bar-year">
                                                        {item.year}
                                                    </div>

                                                </div>
                                            )
                                        })}

                                    </div>

                                </div>
                            )}

                        </div>

                    </div>


                    {/* ============================= */}
                    {/* BILLING OVERVIEW                */}
                    {/* ============================= */}

                    <div className="platform-status-section">

                        <div className="platform-status-section-header">
                            <div>
                                <h2>Billing Overview</h2>
                                <p>
                                    Current platform-wide payment and outstanding balance.
                                </p>
                            </div>
                        </div>

                        <div className="platform-status-grid billing-status-grid">

                            <div className="status-card billing-paid-card">
                                <h3>Total Paid Amount</h3>

                                <div className="status-number">
                                    {formatAmount(status.totalPaidAmount)}
                                </div>

                                <p>Total payments received</p>
                            </div>

                            <div className="status-card billing-unpaid-card">
                                <h3>Total Unpaid Amount</h3>

                                <div className="status-number">
                                    {formatAmount(status.totalUnpaidAmount)}
                                </div>

                                <p>Total remaining invoice balance</p>
                            </div>

                        </div>

                    </div>

                </>
            )}

        </div>
    )
}

export default MainAdminPlatformStatus