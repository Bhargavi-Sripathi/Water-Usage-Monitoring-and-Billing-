import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function MainAdminReports() {
    const navigate = useNavigate()

    const [reports, setReports] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [selectedPeriod, setSelectedPeriod] = useState('3')
    const [startDate, setStartDate] = useState('')
    const [endDate, setEndDate] = useState('')

    const [search, setSearch] = useState('')
    const [sortBy, setSortBy] = useState('usage')
    const [sortAsc, setSortAsc] = useState(false)

    const loadReports = async (
        period = selectedPeriod,
        customStart = startDate,
        customEnd = endDate
    ) => {
        const token = localStorage.getItem('mainAdminToken')

        if (!token) {
            navigate('/main-admin/login')
            return
        }

        try {
            setLoading(true)
            setError('')

            let url =
                '/api/auth/main-admin/reports'

            if (period === 'custom') {
                if (!customStart || !customEnd) {
                    setLoading(false)
                    return
                }

                url +=
                    `?startDate=${customStart}` +
                    `&endDate=${customEnd}`
            } else {
                url += `?months=${period}`
            }

            const response = await fetch(url, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                }
            })

            const data = await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    data.error ||
                    'Unable to load reports'
                )
            }

            setReports(data)

        } catch (error) {
            setError(error.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadReports('3')
    }, [])

    const handlePeriodChange = (period) => {
        setSelectedPeriod(period)

        if (period !== 'custom') {
            setStartDate('')
            setEndDate('')
            loadReports(period)
        }
    }

    const handleCustomReport = () => {
        if (!startDate || !endDate) {
            setError('Please select both start date and end date')
            return
        }

        loadReports('custom', startDate, endDate)
    }

    const filteredCommunities = useMemo(() => {
        if (!reports?.communities) {
            return []
        }

        let result = [...reports.communities]

        const searchText = search.trim().toLowerCase()

        if (searchText) {
            result = result.filter((community) =>
                String(
                    community.communityName || ''
                ).toLowerCase().includes(searchText) ||
                String(
                    community.adminName || ''
                ).toLowerCase().includes(searchText)
            )
        }

        result.sort((a, b) => {
            let valueA
            let valueB

            if (sortBy === 'usage') {
                valueA = Number(a.usage || 0)
                valueB = Number(b.usage || 0)
            } else if (sortBy === 'billed') {
                valueA = Number(a.billed || 0)
                valueB = Number(b.billed || 0)
            } else if (sortBy === 'residents') {
                valueA = Number(a.residents || 0)
                valueB = Number(b.residents || 0)
            } else {
                valueA = String(
                    a.communityName || ''
                ).toLowerCase()

                valueB = String(
                    b.communityName || ''
                ).toLowerCase()
            }

            if (typeof valueA === 'string') {
                return sortAsc
                    ? valueA.localeCompare(valueB)
                    : valueB.localeCompare(valueA)
            }

            return sortAsc
                ? valueA - valueB
                : valueB - valueA
        })

        return result
    }, [reports, search, sortBy, sortAsc])

    const handleSort = (value) => {
        if (sortBy === value) {
            setSortAsc(!sortAsc)
        } else {
            setSortBy(value)
            setSortAsc(false)
        }
    }

    const formatAmount = (value) => {
        return Number(value || 0).toLocaleString(
            'en-IN',
            {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }
        )
    }

    const formatUsage = (value) => {
        return Number(value || 0).toLocaleString(
            'en-IN',
            {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }
        )
    }

    /*
     * Create a continuous month list between startDate and endDate.
     * This allows months with no readings/invoices to appear as 0.
     */
    const getMonthList = () => {
        if (!reports?.summary) {
            return []
        }

        const start = new Date(
            `${reports.summary.startDate}T00:00:00`
        )

        const end = new Date(
            `${reports.summary.endDate}T00:00:00`
        )

        const months = []

        const current = new Date(
            start.getFullYear(),
            start.getMonth(),
            1
        )

        const last = new Date(
            end.getFullYear(),
            end.getMonth(),
            1
        )

        while (current <= last) {
            months.push({
                year: current.getFullYear(),
                month: current.getMonth() + 1,
                monthName: current.toLocaleString(
                    'en-US',
                    { month: 'short' }
                )
            })

            current.setMonth(
                current.getMonth() + 1
            )
        }

        return months
    }

    const monthlyUsage = useMemo(() => {
        const months = getMonthList()

        return months.map((month) => {
            const found =
                reports?.monthlyUsage?.find(
                    (item) =>
                        Number(item.year) === month.year &&
                        Number(item.month) === month.month
                )

            return {
                ...month,
                usage: found
                    ? Number(found.usage || 0)
                    : 0
            }
        })
    }, [reports])

    const monthlyBilling = useMemo(() => {
        const months = getMonthList()

        return months.map((month) => {
            const found =
                reports?.monthlyBilling?.find(
                    (item) =>
                        Number(item.year) === month.year &&
                        Number(item.month) === month.month
                )

            return {
                ...month,
                amount: found
                    ? Number(found.amount || 0)
                    : 0
            }
        })
    }, [reports])

    const getChartScale = (actualMax) => {
        if (!actualMax || actualMax <= 0) {
            return [0, 1, 2, 3, 4]
        }

        const rawStep = actualMax / 4

        const magnitude = Math.pow(
            10,
            Math.floor(Math.log10(rawStep))
        )

        const normalized = rawStep / magnitude

        let niceStep

        if (normalized <= 1) {
            niceStep = 1
        } else if (normalized <= 2) {
            niceStep = 2
        } else if (normalized <= 5) {
            niceStep = 5
        } else {
            niceStep = 10
        }

        niceStep *= magnitude

        const maxScale = niceStep * 4

        return [
            0,
            niceStep,
            niceStep * 2,
            niceStep * 3,
            maxScale
        ]
    }

    const usageActualMax = Math.max(
        0,
        ...monthlyUsage.map(item => Number(item.usage) || 0)
    )

    const billingActualMax = Math.max(
        0,
        ...monthlyBilling.map(item => Number(item.amount) || 0)
    )

    const usageScale = getChartScale(usageActualMax)
    const billingScale = getChartScale(billingActualMax)

    const usageChartMax =
        usageScale[usageScale.length - 1]

    const billingChartMax =
        billingScale[billingScale.length - 1]
    if (loading) {
        return (
            <div className="main-admin-page">
                <div className="main-admin-page-header">
                    <div>
                        <h1>Reports</h1>
                        <p>
                            View platform-wide water usage,
                            billing and community reports.
                        </p>
                    </div>
                </div>

                <div className="main-admin-loading">
                    Loading reports...
                </div>
            </div>
        )
    }

    if (error) {
        return (
            <div className="main-admin-page">
                <div className="main-admin-page-header">
                    <div>
                        <h1>Reports</h1>
                        <p>
                            View platform-wide water usage,
                            billing and community reports.
                        </p>
                    </div>
                </div>

                <div className="main-admin-error">
                    {error}
                </div>
            </div>
        )
    }

    return (
        <div className="main-admin-page">

            {/* =================================================
                PAGE HEADER
            ================================================= */}

            <div className="main-admin-page-header">
                <div>
                    <h1>Reports</h1>
                    <p>
                        View platform-wide water usage,
                        billing and community reports.
                    </p>
                </div>
            </div>


            {/* =================================================
                PERIOD FILTER
            ================================================= */}

            <div className="reports-period-section">

                <div className="reports-period-buttons">

                    <button
                        className={
                            selectedPeriod === '3'
                                ? 'report-period-btn active'
                                : 'report-period-btn'
                        }
                        onClick={() =>
                            handlePeriodChange('3')
                        }
                    >
                        3 Months
                    </button>

                    <button
                        className={
                            selectedPeriod === '6'
                                ? 'report-period-btn active'
                                : 'report-period-btn'
                        }
                        onClick={() =>
                            handlePeriodChange('6')
                        }
                    >
                        6 Months
                    </button>

                    <button
                        className={
                            selectedPeriod === '12'
                                ? 'report-period-btn active'
                                : 'report-period-btn'
                        }
                        onClick={() =>
                            handlePeriodChange('12')
                        }
                    >
                        12 Months
                    </button>

                    <button
                        className={
                            selectedPeriod === 'custom'
                                ? 'report-period-btn active'
                                : 'report-period-btn'
                        }
                        onClick={() =>
                            handlePeriodChange('custom')
                        }
                    >
                        Custom
                    </button>

                </div>


                {selectedPeriod === 'custom' && (

                    <div className="reports-custom-date">

                        <div className="report-date-field">
                            <label>Start Date</label>

                            <input
                                type="date"
                                value={startDate}
                                onChange={(e) =>
                                    setStartDate(
                                        e.target.value
                                    )
                                }
                            />
                        </div>

                        <div className="report-date-field">
                            <label>End Date</label>

                            <input
                                type="date"
                                value={endDate}
                                onChange={(e) =>
                                    setEndDate(
                                        e.target.value
                                    )
                                }
                            />
                        </div>

                        <button
                            className="report-generate-btn"
                            onClick={
                                handleCustomReport
                            }
                        >
                            Generate Report
                        </button>

                    </div>
                )}

            </div>


            {/* =================================================
                REPORT SUMMARY
            ================================================= */}

            {reports?.summary && (

                <div className="reports-summary-grid">

                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Total Communities
                        </span>

                        <strong>
                            {reports.summary.totalCommunities}
                        </strong>

                        <small>
                            Registered communities
                        </small>
                    </div>


                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Total Residents
                        </span>

                        <strong>
                            {reports.summary.totalResidents}
                        </strong>

                        <small>
                            Registered residents
                        </small>
                    </div>


                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Total Water Recorded
                        </span>

                        <strong>
                            {formatUsage(
                                reports.summary.overallUsage
                            )} L
                        </strong>

                        <small>
                            Platform-wide consumption
                        </small>
                    </div>


                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Total Billed Amount
                        </span>

                        <strong>
                            ₹{formatAmount(
                            reports.summary.overallBilled
                        )}
                        </strong>

                        <small>
                            Generated invoice value
                        </small>
                    </div>


                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Avg Usage / Resident
                        </span>

                        <strong>
                            {formatUsage(
                                reports.summary
                                    .averageUsagePerResident
                            )} L
                        </strong>

                        <small>
                            Average consumption
                        </small>
                    </div>


                    <div className="report-summary-card">
                        <span className="report-card-label">
                            Avg Bill / Resident
                        </span>

                        <strong>
                            ₹{formatAmount(
                            reports.summary
                                .averageBillPerResident
                        )}
                        </strong>

                        <small>
                            Average billed amount
                        </small>
                    </div>

                </div>
            )}





            {/* =================================================
    CHARTS
================================================= */}

            <div className="reports-charts-grid">


                {/* MONTHLY WATER USAGE */}

                <div className="reports-chart-card">

                    <div className="reports-chart-header">
                        <div>
                            <h2>
                                Monthly Water Usage
                            </h2>

                            <p>
                                Platform-wide water
                                consumption by month.
                            </p>
                        </div>
                    </div>


                    <div className="reports-chart-wrapper">

                        <div className="reports-y-axis">
                            {[...usageScale].reverse().map((value) => (
                                <span key={value}>
            {formatUsage(value)}
        </span>
                            ))}
                        </div>


                        <div className="reports-chart-scroll">

                            <div className="reports-bars">
                                {monthlyUsage.map((item) => {

                                    const usage = Number(item.usage) || 0

                                    const height =
                                        usage > 0
                                            ? Math.max(
                                                (usage / usageChartMax) * 200,
                                                5
                                            )
                                            : 3

                                    return (
                                        <div
                                            className="reports-bar-item"
                                            key={`${item.year}-${item.month}`}
                                        >

            <span className="reports-bar-value">
                {formatUsage(usage)} L
            </span>

                                            <div className="reports-bar-container">

                                                <div
                                                    className="reports-bar"
                                                    style={{
                                                        height: `${height}px`
                                                    }}
                                                />

                                            </div>

                                            <span className="reports-bar-label">
                {item.monthName}
            </span>

                                            <span className="reports-bar-year">
                {item.year}
            </span>

                                        </div>
                                    )
                                })}

                            </div>

                        </div>

                    </div>

                </div>


                {/* MONTHLY BILLING */}

                <div className="reports-chart-card">

                    <div className="reports-chart-header">
                        <div>
                            <h2>
                                Monthly Billing
                            </h2>

                            <p>
                                Platform-wide generated
                                invoice value by month.
                            </p>
                        </div>
                    </div>


                    <div className="reports-chart-wrapper">

                        <div className="reports-y-axis">
                            {[...billingScale].reverse().map((value) => (
                                <span key={value}>
            ₹{formatAmount(value)}
        </span>
                            ))}
                        </div>


                        <div className="reports-chart-scroll">

                            <div className="reports-bars">

                                {monthlyBilling.map((item) => {

                                    const amount = Number(item.amount) || 0

                                    const height =
                                        amount > 0
                                            ? Math.max(
                                                (amount / billingChartMax) * 200,
                                                5
                                            )
                                            : 3

                                    return (
                                        <div
                                            className="reports-bar-item"
                                            key={`${item.year}-${item.month}`}
                                        >

            <span className="reports-bar-value">
                ₹{formatAmount(amount)}
            </span>

                                            <div className="reports-bar-container">

                                                <div
                                                    className="reports-bar"
                                                    style={{
                                                        height: `${height}px`
                                                    }}
                                                />

                                            </div>

                                            <span className="reports-bar-label">
                {item.monthName}
            </span>

                                            <span className="reports-bar-year">
                {item.year}
            </span>

                                        </div>
                                    )
                                })}

                            </div>

                        </div>

                    </div>

                </div>


            </div>


            {/* =================================================
                COMMUNITY REPORT
            ================================================= */}

            <div className="reports-community-section">

                <div className="reports-community-header">

                    <div>
                        <h2>
                            Community Report
                        </h2>

                        <p>
                            Community-wise water usage
                            and billing information.
                        </p>
                    </div>

                </div>


                {/* SEARCH + SORT */}

                <div className="reports-table-controls">

                    <div className="reports-search-box">

                        <span>⌕</span>

                        <input
                            type="text"
                            placeholder="Search community or admin..."
                            value={search}
                            onChange={(e) =>
                                setSearch(
                                    e.target.value
                                )
                            }
                        />

                    </div>


                    <div className="reports-sort-controls">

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
                            <option value="usage">
                                Usage
                            </option>

                            <option value="billed">
                                Billed Amount
                            </option>

                            <option value="residents">
                                Residents
                            </option>

                            <option value="name">
                                Community Name
                            </option>
                        </select>


                        <button
                            className="reports-sort-direction"
                            onClick={() =>
                                handleSort(sortBy)
                            }
                        >
                            {sortAsc
                                ? '↑ Asc'
                                : '↓ Desc'}
                        </button>

                    </div>

                </div>


                {/* TABLE */}

                {filteredCommunities.length > 0 ? (

                    <div className="reports-table-wrapper">

                        <table className="main-admin-table reports-table">

                            <thead>

                            <tr>

                                <th>
                                    Community
                                </th>

                                <th>
                                    Admin
                                </th>

                                <th>
                                    Residents
                                </th>

                                <th>
                                    Usage
                                </th>

                                <th>
                                    Billed
                                </th>

                                <th>
                                    Avg Usage / Resident
                                </th>

                                <th>
                                    Avg Bill / Resident
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {filteredCommunities.map(
                                (community) => (

                                    <tr
                                        key={
                                            community.communityId
                                        }
                                    >

                                        <td>
                                            <strong>
                                                {
                                                    community.communityName
                                                }
                                            </strong>
                                        </td>

                                        <td>
                                            {
                                                community.adminName ||
                                                '-'
                                            }
                                        </td>

                                        <td>
                                            {
                                                community.residents
                                            }
                                        </td>

                                        <td>
                                            {
                                                formatUsage(
                                                    community.usage
                                                )
                                            } L
                                        </td>

                                        <td>
                                            ₹{
                                            formatAmount(
                                                community.billed
                                            )
                                        }
                                        </td>

                                        <td>
                                            {
                                                formatUsage(
                                                    community.averageUsage
                                                )
                                            } L
                                        </td>

                                        <td>
                                            ₹{
                                            formatAmount(
                                                community.averageBill
                                            )
                                        }
                                        </td>

                                    </tr>

                                )
                            )}

                            </tbody>

                        </table>

                    </div>

                ) : (

                    <div className="reports-empty-state">
                        No communities found.
                    </div>

                )}

            </div>

        </div>
    )
}

export default MainAdminReports