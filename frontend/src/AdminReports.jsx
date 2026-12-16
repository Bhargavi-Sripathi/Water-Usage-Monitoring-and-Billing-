import { useEffect, useMemo, useState } from 'react'
import './AdminReports.css'

function AdminReports({ embedded = false }) {

    const [report, setReport] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [activeTab, setActiveTab] = useState('overview')

    const [selectedPeriodId, setSelectedPeriodId] = useState('')
    const [invoices, setInvoices] = useState([])

    const admin = JSON.parse(
        localStorage.getItem('admin') || 'null'
    )

    const token =
        localStorage.getItem('adminToken')

    /* =====================================================
       FETCH REPORT
    ===================================================== */

    const fetchReport = async () => {

        try {

            setLoading(true)
            setError('')

            const response = await fetch(
                '/api/admin/reports',
                {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                }
            )

            if (!response.ok) {

                throw new Error(
                    `Failed to load reports (${response.status})`
                )
            }

            const data =
                await response.json()

            setReport(data)

            /*
             * Select the latest available
             * billing period by default.
             */
            if (
                Array.isArray(data.periods) &&
                data.periods.length > 0
            ) {

                setSelectedPeriodId(
                    String(
                        data.periods[0].billingCycleId
                    )
                )
            }

        } catch (err) {

            console.error(
                'Admin reports error:',
                err
            )

            setError(
                err.message ||
                'Unable to load community reports.'
            )

        } finally {

            setLoading(false)
        }
    }


    /* =====================================================
       FETCH ACTUAL INVOICE DATA
    ===================================================== */

    const fetchBillingData = async () => {

        try {

            const communityId =
                admin?.community?.id ||
                admin?.communityId

            if (!communityId) {
                return
            }

            const response = await fetch(
                `/api/invoices?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    `Failed to load invoice data (${response.status})`
                )
            }

            const data = await response.json()

            setInvoices(
                Array.isArray(data)
                    ? data
                    : Array.isArray(data?.invoices)
                        ? data.invoices
                        : Array.isArray(data?.content)
                            ? data.content
                            : []
            )

        } catch (err) {

            console.error(
                'Admin invoice data error:',
                err
            )

            setInvoices([])
        }
    }


    useEffect(() => {

        fetchReport()
        fetchBillingData()

    }, [])


    /* =====================================================
       SELECTED PERIOD
    ===================================================== */

    const selectedPeriod = useMemo(() => {

        if (!report?.periods) {
            return null
        }

        return report.periods.find(
            period =>
                String(period.billingCycleId) ===
                String(selectedPeriodId)
        ) || null

    }, [
        report,
        selectedPeriodId
    ])


    /* =====================================================
       SELECTED BILLING DATA
    ===================================================== */

    const selectedBilling = useMemo(() => {

        if (!selectedPeriodId) {
            return null
        }

        const cycleInvoices =
            invoices.filter(
                invoice =>
                    String(invoice?.billingCycle?.id) ===
                    String(selectedPeriodId)
            )

        if (cycleInvoices.length === 0) {
            return null
        }

        const billed =
            cycleInvoices.reduce(
                (sum, invoice) =>
                    sum +
                    Number(invoice?.totalAmount || 0),
                0
            )

        const collected =
            cycleInvoices.reduce(
                (sum, invoice) =>
                    invoice?.status?.toUpperCase() === 'PAID'
                        ? sum + Number(invoice?.totalAmount || 0)
                        : sum,
                0
            )

        const outstanding =
            cycleInvoices.reduce(
                (sum, invoice) =>
                    invoice?.status?.toUpperCase() !== 'PAID'
                        ? sum + Number(invoice?.totalAmount || 0)
                        : sum,
                0
            )

        const period =
            report?.periods?.find(
                item =>
                    String(item.billingCycleId) ===
                    String(selectedPeriodId)
            )

        return {
            billingCycleId: selectedPeriodId,
            period: period?.period || '-',
            invoiceCount: cycleInvoices.length,
            billed,
            collected,
            outstanding
        }

    }, [
        invoices,
        report,
        selectedPeriodId
    ])


    /* =====================================================
       SELECTED HOUSEHOLD DATA
    ===================================================== */

    const selectedHouseholds = useMemo(() => {

        if (
            !report?.householdComparison ||
            !selectedPeriodId
        ) {
            return []
        }

        return report.householdComparison
            .filter(
                item =>
                    String(item.billingCycleId) ===
                    String(selectedPeriodId)
            )
            .sort(
                (a, b) =>
                    Number(b.consumption || 0) -
                    Number(a.consumption || 0)
            )

    }, [
        report,
        selectedPeriodId
    ])


    /* =====================================================
       SELECTED HOUSEHOLD AVERAGE
    ===================================================== */

    const householdAverage = useMemo(() => {

        if (!selectedHouseholds.length) {
            return 0
        }

        const total =
            selectedHouseholds.reduce(
                (sum, item) =>
                    sum +
                    Number(
                        item.consumption || 0
                    ),
                0
            )

        return total /
            selectedHouseholds.length

    }, [
        selectedHouseholds
    ])


    /* =====================================================
       FORMATTING HELPERS
    ===================================================== */

    const formatCurrency = value => {

        return Number(
            value || 0
        ).toLocaleString(
            'en-IN',
            {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }
        )
    }


    const formatNumber = value => {

        return Number(
            value || 0
        ).toLocaleString(
            'en-IN',
            {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }
        )
    }


    const formatDate = value => {

        if (!value) {
            return '-'
        }

        const date =
            new Date(value)

        if (Number.isNaN(date.getTime())) {
            return value
        }

        return date.toLocaleDateString(
            'en-IN',
            {
                day: '2-digit',
                month: 'short',
                year: 'numeric'
            }
        )
    }


    const getCollectionRate = (
        billed,
        collected
    ) => {

        const total =
            Number(billed || 0)

        if (total <= 0) {
            return 0
        }

        return (
            Number(collected || 0) /
            total
        ) * 100
    }



    /* =====================================================
   DOWNLOAD MONTHLY CSV REPORT
===================================================== */

    const downloadMonthlyReport = () => {

        if (!selectedPeriod) {
            alert('Please select a billing month.')
            return
        }

        const selectedMonth =
            selectedPeriod.period

        const selectedMonthlyConsumption =
            monthlyConsumption.find(
                item =>
                    item.month ===
                    selectedMonth.replace(
                        /^September/,
                        'Sept'
                    )
            ) ||
            monthlyConsumption.find(
                item =>
                    item.month === selectedMonth
            )

        const consumption =
            Number(
                selectedMonthlyConsumption?.value || 0
            )

        const selectedHouseholdData =
            selectedHouseholds || []

        const totalHouseholds =
            selectedHouseholdData.length

        const communityAverage =
            totalHouseholds > 0
                ? selectedHouseholdData.reduce(
                (sum, item) =>
                    sum +
                    Number(
                        item.consumption || 0
                    ),
                0
            ) / totalHouseholds
                : 0

        const billed =
            Number(
                selectedBilling?.billed || 0
            )

        const collected =
            Number(
                selectedBilling?.collected || 0
            )

        const outstanding =
            Number(
                selectedBilling?.outstanding || 0
            )

        const collectionRate =
            getCollectionRate(
                billed,
                collected
            )

        const rows = [

            [
                'COMMUNITY MONTHLY REPORT'
            ],

            [],

            [
                'Billing Period',
                selectedMonth
            ],

            [],

            [
                'SUMMARY'
            ],

            [
                'Total Community Consumption (kL)',
                consumption.toFixed(2)
            ],

            [
                'Households',
                totalHouseholds
            ],

            [
                'Community Average (kL)',
                communityAverage.toFixed(2)
            ],

            [
                'Total Billed (₹)',
                billed.toFixed(2)
            ],

            [
                'Total Collected (₹)',
                collected.toFixed(2)
            ],

            [
                'Outstanding (₹)',
                outstanding.toFixed(2)
            ],

            [
                'Collection Rate (%)',
                collectionRate.toFixed(2)
            ],

            [],

            [
                'HOUSEHOLD CONSUMPTION'
            ],

            [
                'Flat',
                'Resident',
                'Consumption (kL)'
            ]

        ]

        selectedHouseholdData.forEach(
            item => {

                rows.push([
                    item.flatNumber || '-',
                    item.residentName || '-',
                    Number(
                        item.consumption || 0
                    ).toFixed(2)
                ])

            }
        )

        const csvContent =
            rows
                .map(row =>
                    row
                        .map(value =>
                            `"${String(value).replace(
                                /"/g,
                                '""'
                            )}"`
                        )
                        .join(',')
                )
                .join('\n')

        const blob =
            new Blob(
                [
                    '\uFEFF' +
                    csvContent
                ],
                {
                    type:
                        'text/csv;charset=utf-8;'
                }
            )

        const url =
            URL.createObjectURL(blob)

        const link =
            document.createElement('a')

        link.href = url

        link.download =
            `${selectedMonth.replace(
                /\s+/g,
                '_'
            )}_Community_Report.csv`

        document.body.appendChild(link)

        link.click()

        document.body.removeChild(link)

        URL.revokeObjectURL(url)
    }



    const billingSummary = useMemo(() => {

        if (!Array.isArray(report?.periods)) {
            return []
        }

        return report.periods.map(period => {

            const cycleInvoices =
                invoices.filter(
                    invoice =>
                        String(invoice?.billingCycle?.id) ===
                        String(period.billingCycleId)
                )

            const billed =
                cycleInvoices.reduce(
                    (sum, invoice) =>
                        sum + Number(invoice?.totalAmount || 0),
                    0
                )

            const collected =
                cycleInvoices.reduce(
                    (sum, invoice) =>
                        invoice?.status?.toUpperCase() === 'PAID'
                            ? sum + Number(invoice?.totalAmount || 0)
                            : sum,
                    0
                )

            const outstanding =
                cycleInvoices.reduce(
                    (sum, invoice) =>
                        invoice?.status?.toUpperCase() !== 'PAID'
                            ? sum + Number(invoice?.totalAmount || 0)
                            : sum,
                    0
                )

            return {
                billingCycleId: period.billingCycleId,
                period: period.period,
                invoiceCount: cycleInvoices.length,
                billed,
                collected,
                outstanding
            }
        })

    }, [
        report,
        invoices
    ])

    const invoiceSummary = useMemo(() => {

        return billingSummary.reduce(
            (totals, item) => ({
                totalBilled: totals.totalBilled + Number(item.billed || 0),
                totalCollected: totals.totalCollected + Number(item.collected || 0),
                outstanding: totals.outstanding + Number(item.outstanding || 0)
            }),
            {
                totalBilled: 0,
                totalCollected: 0,
                outstanding: 0
            }
        )

    }, [billingSummary])






    /* =====================================================
       LOADING
    ===================================================== */

    if (loading) {

        return (
            <div className="admin-reports-page">

                <div className="admin-reports-loading">

                    <div className="reports-loading-spinner">
                        ◌
                    </div>

                    <h3>
                        Loading reports
                    </h3>

                    <p>
                        Preparing community analytics...
                    </p>

                </div>

            </div>
        )
    }


    /* =====================================================
       ERROR
    ===================================================== */

    if (error) {

        return (
            <div className="admin-reports-page">

                <div className="admin-reports-error">

                    <div className="reports-error-icon">
                        !
                    </div>

                    <h3>
                        Unable to load reports
                    </h3>

                    <p>
                        {error}
                    </p>

                    <button
                        type="button"
                        onClick={fetchReport}
                        className="reports-retry-btn"
                    >
                        Try Again
                    </button>

                </div>

            </div>
        )
    }


    if (!report) {
        return null
    }


    const summary =
        report.summary || {}

    const monthlyConsumption =
        report.monthlyConsumption || []

    /* =====================================================
       RENDER
    ===================================================== */

    return (

        <div className="admin-reports-page">

            {/* =================================================
                HEADER
            ================================================= */}



            {/* =================================================
                TABS
            ================================================= */}

            <div className="admin-reports-tabs">

                <button
                    type="button"
                    className={
                        activeTab === 'overview'
                            ? 'reports-tab active'
                            : 'reports-tab'
                    }
                    onClick={() =>
                        setActiveTab('overview')
                    }
                >
                    Community Overview
                </button>

                <button
                    type="button"
                    className={
                        activeTab === 'consumption'
                            ? 'reports-tab active'
                            : 'reports-tab'
                    }
                    onClick={() =>
                        setActiveTab('consumption')
                    }
                >
                    Water Consumption
                </button>

                <button
                    type="button"
                    className={
                        activeTab === 'billing'
                            ? 'reports-tab active'
                            : 'reports-tab'
                    }
                    onClick={() =>
                        setActiveTab('billing')
                    }
                >
                    Billing & Collections
                </button>

                <button
                    type="button"
                    className={
                        activeTab === 'households'
                            ? 'reports-tab active'
                            : 'reports-tab'
                    }
                    onClick={() =>
                        setActiveTab('households')
                    }
                >
                    Household Comparison
                </button>
                <button
                    type="button"
                    className={
                        activeTab === 'household-insights'
                            ? 'reports-tab active'
                            : 'reports-tab'
                    }
                    onClick={() =>
                        setActiveTab('household-insights')
                    }
                >
                    Household Insights
                </button>

            </div>


            {/* =================================================
                PERIOD SELECTOR
            ================================================= */}

            <div className="reports-period-bar">

                <div>

                    <span>
                        REPORTING PERIOD
                    </span>

                    <strong>
                        {selectedPeriod?.period ||
                            'No billing period selected'}
                    </strong>

                </div>

                <div className="admin-month-report-actions">

                    <select
                        value={selectedPeriodId}
                        onChange={event =>
                            setSelectedPeriodId(
                                event.target.value
                            )
                        }
                    >

                        {(
                            report.periods || []
                        ).map(period => (

                            <option
                                key={period.billingCycleId}
                                value={period.billingCycleId}
                            >
                                {period.period}
                            </option>

                        ))}

                    </select>

                    <button
                        type="button"
                        className="admin-month-report-download"
                        onClick={
                            downloadMonthlyReport
                        }
                    >
                        ↓ Download Monthly Report
                    </button>

                </div>

            </div>


            {/* =================================================
                COMMUNITY OVERVIEW
            ================================================= */}

            {activeTab === 'overview' && (

                <section className="reports-section">

                    <div className="reports-section-heading">

                        <div>

                            <span>
                                COMMUNITY OVERVIEW
                            </span>

                            <h2>
                                Current community performance
                            </h2>

                        </div>

                        <p>
                            Summary of residents,
                            consumption and billing activity
                            available in the system.
                        </p>

                    </div>


                    <div className="reports-summary-grid">

                        <div className="reports-summary-card">

                            <span>
                                Residents
                            </span>

                            <strong>
                                {summary.residentCount || 0}
                            </strong>

                            <small>
                                Registered residents
                            </small>

                        </div>


                        <div className="reports-summary-card">

                            <span>
                                Total Consumption
                            </span>

                            <strong>
                                {formatNumber(
                                    summary.totalConsumption
                                )}
                                <em> kL</em>
                            </strong>

                            <small>
                                Recorded meter usage
                            </small>

                        </div>


                        <div className="reports-summary-card">

                            <span>
                                Total Billed
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                invoiceSummary.totalBilled
                            )}
                            </strong>

                            <small>
                                Generated invoices
                            </small>

                        </div>


                        <div className="reports-summary-card">

                            <span>
                                Total Collected
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                invoiceSummary.totalCollected
                            )}
                            </strong>

                            <small>
                                Recorded payments
                            </small>

                        </div>


                        <div className="reports-summary-card">

                            <span>
                                Outstanding
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                invoiceSummary.outstanding
                            )}
                            </strong>

                            <small>
                                Amount remaining
                            </small>

                        </div>


                        <div className="reports-summary-card">

                            <span>
                                Collection Rate
                            </span>

                            <strong>
                                {formatNumber(
                                    getCollectionRate(
                                        invoiceSummary.totalBilled,
                                        invoiceSummary.totalCollected
                                    )
                                )}
                                <em>%</em>
                            </strong>

                            <small>
                                Collected against billed
                            </small>

                        </div>

                    </div>


                    <div className="reports-two-column">

                        <div className="reports-panel">

                            <div className="reports-panel-header">

                                <div>

                                    <span>
                                        CONSUMPTION TREND
                                    </span>

                                    <h3>
                                        Monthly water consumption
                                    </h3>

                                </div>

                            </div>


                            <div className="reports-bar-chart">

                                {monthlyConsumption.length === 0 ? (

                                    <div className="reports-empty">
                                        No consumption data available.
                                    </div>

                                ) : (

                                    monthlyConsumption.map(
                                        item => {

                                            const max =
                                                Math.max(
                                                    ...monthlyConsumption.map(
                                                        value =>
                                                            Number(
                                                                value.value || 0
                                                            )
                                                    )
                                                )

                                            const percentage =
                                                max > 0
                                                    ? (
                                                    Number(
                                                        item.value || 0
                                                    ) / max
                                                ) * 100
                                                    : 0

                                            return (

                                                <div
                                                    className="reports-chart-column"
                                                    key={item.month}
                                                >

                                                    <div className="reports-chart-value">
                                                        {formatNumber(
                                                            item.value
                                                        )}
                                                    </div>

                                                    <div className="reports-chart-track">

                                                        <div
                                                            className="reports-chart-bar"
                                                            style={{
                                                                height:
                                                                    `${Math.max(
                                                                        percentage,
                                                                        4
                                                                    )}%`
                                                            }}
                                                        />

                                                    </div>

                                                    <span>
                                                        {item.month}
                                                    </span>

                                                </div>

                                            )
                                        }
                                    )

                                )}

                            </div>

                        </div>


                        <div className="reports-panel">

                            <div className="reports-panel-header">

                                <div>

                                    <span>
                                        SELECTED PERIOD
                                    </span>

                                    <h3>
                                        Billing snapshot
                                    </h3>

                                </div>

                            </div>


                            {selectedBilling ? (

                                <div className="reports-billing-snapshot">

                                    <div>
                                        <span>
                                            Billed
                                        </span>

                                        <strong>
                                            ₹{formatCurrency(
                                            selectedBilling.billed
                                        )}
                                        </strong>
                                    </div>

                                    <div>
                                        <span>
                                            Collected
                                        </span>

                                        <strong>
                                            ₹{formatCurrency(
                                            selectedBilling.collected
                                        )}
                                        </strong>
                                    </div>

                                    <div>
                                        <span>
                                            Outstanding
                                        </span>

                                        <strong>
                                            ₹{formatCurrency(
                                            selectedBilling.outstanding
                                        )}
                                        </strong>
                                    </div>

                                    <div>
                                        <span>
                                            Collection Rate
                                        </span>

                                        <strong>
                                            {formatNumber(
                                                getCollectionRate(
                                                    selectedBilling.billed,
                                                    selectedBilling.collected
                                                )
                                            )}
                                            %
                                        </strong>
                                    </div>

                                </div>

                            ) : (

                                <div className="reports-empty">
                                    No billing information available.
                                </div>

                            )}

                        </div>

                    </div>

                </section>
            )}


            {/* =================================================
                WATER CONSUMPTION
            ================================================= */}

            {activeTab === 'consumption' && (

                <section className="reports-section">

                    <div className="reports-section-heading">

                        <div>

                            <span>
                                WATER CONSUMPTION
                            </span>

                            <h2>
                                Community usage analysis
                            </h2>

                        </div>

                        <p>
                            Monthly water consumption
                            recorded through resident
                            meter readings.
                        </p>

                    </div>


                    <div className="reports-panel">

                        <div className="reports-panel-header">

                            <div>

                                <span>
                                    MONTHLY TREND
                                </span>

                                <h3>
                                    Community consumption
                                </h3>

                            </div>

                            <strong className="reports-panel-total">
                                {formatNumber(
                                    monthlyConsumption.reduce(
                                        (sum, item) =>
                                            sum +
                                            Number(
                                                item.value || 0
                                            ),
                                        0
                                    )
                                )} kL
                            </strong>

                        </div>


                        <div className="reports-large-chart">

                            {monthlyConsumption.length === 0 ? (

                                <div className="reports-empty">
                                    No consumption data available.
                                </div>

                            ) : (

                                monthlyConsumption.map(
                                    item => {

                                        const max =
                                            Math.max(
                                                ...monthlyConsumption.map(
                                                    value =>
                                                        Number(
                                                            value.value || 0
                                                        )
                                                )
                                            )

                                        const percentage =
                                            max > 0
                                                ? (
                                                Number(
                                                    item.value || 0
                                                ) / max
                                            ) * 100
                                                : 0

                                        return (

                                            <div
                                                className="reports-large-chart-item"
                                                key={item.month}
                                            >

                                                <strong>
                                                    {formatNumber(
                                                        item.value
                                                    )} kL
                                                </strong>

                                                <div className="reports-large-track">

                                                    <div
                                                        className="reports-large-bar"
                                                        style={{
                                                            width:
                                                                `${Math.max(
                                                                    percentage,
                                                                    3
                                                                )}%`
                                                        }}
                                                    />

                                                </div>

                                                <span>
                                                    {item.month}
                                                </span>

                                            </div>

                                        )
                                    }
                                )

                            )}

                        </div>

                    </div>

                </section>
            )}


            {/* =================================================
                BILLING & COLLECTIONS
            ================================================= */}

            {activeTab === 'billing' && (

                <section className="reports-section">

                    <div className="reports-section-heading">

                        <div>

                            <span>
                                BILLING & COLLECTIONS
                            </span>

                            <h2>
                                Billing performance
                            </h2>

                        </div>

                        <p>
                            Track generated billing,
                            payments received and outstanding
                            amounts across billing cycles.
                        </p>

                    </div>


                    <div className="reports-summary-grid billing-summary-grid">

                        <div className="reports-summary-card">

                            <span>
                                Selected Cycle Billed
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                selectedBilling?.billed
                            )}
                            </strong>

                            <small>
                                {selectedPeriod?.period || '-'}
                            </small>

                        </div>

                        <div className="reports-summary-card">

                            <span>
                                Collected
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                selectedBilling?.collected
                            )}
                            </strong>

                            <small>
                                Payments recorded
                            </small>

                        </div>

                        <div className="reports-summary-card">

                            <span>
                                Outstanding
                            </span>

                            <strong>
                                ₹{formatCurrency(
                                selectedBilling?.outstanding
                            )}
                            </strong>

                            <small>
                                Remaining balance
                            </small>

                        </div>

                        <div className="reports-summary-card">

                            <span>
                                Invoices
                            </span>

                            <strong>
                                {selectedBilling?.invoiceCount || 0}
                            </strong>

                            <small>
                                Generated in selected cycle
                            </small>

                        </div>

                    </div>


                    <div className="reports-panel">

                        <div className="reports-panel-header">

                            <div>

                                <span>
                                    BILLING HISTORY
                                </span>

                                <h3>
                                    Billing cycle performance
                                </h3>

                            </div>

                        </div>


                        <div className="reports-table-wrapper">

                            <table className="reports-table">

                                <thead>

                                <tr>

                                    <th>
                                        Billing Period
                                    </th>

                                    <th>
                                        Invoices
                                    </th>

                                    <th>
                                        Billed
                                    </th>

                                    <th>
                                        Collected
                                    </th>

                                    <th>
                                        Outstanding
                                    </th>

                                    <th>
                                        Collection Rate
                                    </th>

                                </tr>

                                </thead>

                                <tbody>

                                {billingSummary.length === 0 ? (

                                    <tr>

                                        <td
                                            colSpan="6"
                                            className="reports-table-empty"
                                        >
                                            No billing data available.
                                        </td>

                                    </tr>

                                ) : (

                                    billingSummary.map(
                                        item => {

                                            const rate =
                                                getCollectionRate(
                                                    item.billed,
                                                    item.collected
                                                )

                                            return (

                                                <tr
                                                    key={
                                                        item.billingCycleId
                                                    }
                                                >

                                                    <td>
                                                        <strong>
                                                            {item.period}
                                                        </strong>
                                                    </td>

                                                    <td>
                                                        {item.invoiceCount}
                                                    </td>

                                                    <td>
                                                        ₹{formatCurrency(
                                                        item.billed
                                                    )}
                                                    </td>

                                                    <td>
                                                        ₹{formatCurrency(
                                                        item.collected
                                                    )}
                                                    </td>

                                                    <td>
                                                        ₹{formatCurrency(
                                                        Math.max(
                                                            Number(item.billed || 0) -
                                                            Number(item.collected || 0),
                                                            0
                                                        )
                                                    )}
                                                    </td>

                                                    <td>

                                                        <div className="reports-rate-cell">

                                                                <span>
                                                                    {formatNumber(
                                                                        rate
                                                                    )}%
                                                                </span>

                                                            <div className="reports-rate-track">

                                                                <div
                                                                    className="reports-rate-fill"
                                                                    style={{
                                                                        width:
                                                                            `${Math.min(
                                                                                rate,
                                                                                100
                                                                            )}%`
                                                                    }}
                                                                />

                                                            </div>

                                                        </div>

                                                    </td>

                                                </tr>

                                            )
                                        }
                                    )

                                )}

                                </tbody>

                            </table>

                        </div>

                    </div>

                </section>
            )}


            {/* =================================================
                HOUSEHOLD COMPARISON
            ================================================= */}

            {activeTab === 'households' && (

                <section className="reports-section">

                    <div className="reports-section-heading">

                        <div>

                            <span>
                                HOUSEHOLD COMPARISON
                            </span>

                            <h2>
                                Resident consumption comparison
                            </h2>

                        </div>

                        <p>
                            Compare household consumption
                            for the selected billing period.
                        </p>

                    </div>


                    <div className="reports-summary-grid">

                        <div className="reports-summary-card">

                            <span>
                                Households
                            </span>

                            <strong>
                                {selectedHouseholds.length}
                            </strong>

                            <small>
                                In selected billing cycle
                            </small>

                        </div>

                        <div className="reports-summary-card">

                            <span>
                                Average Consumption
                            </span>

                            <strong>
                                {formatNumber(
                                    householdAverage
                                )}
                                <em> kL</em>
                            </strong>

                            <small>
                                Selected cycle average
                            </small>

                        </div>

                        <div className="reports-summary-card">

                            <span>
                                Highest Consumption
                            </span>

                            <strong>
                                {formatNumber(
                                    selectedHouseholds[0]?.consumption
                                )}
                                <em> kL</em>
                            </strong>

                            <small>
                                Highest recorded household
                            </small>

                        </div>

                    </div>


                    <div className="reports-panel">

                        <div className="reports-panel-header">

                            <div>

                                <span>
                                    HOUSEHOLD DATA
                                </span>

                                <h3>
                                    {selectedPeriod?.period ||
                                        'Selected period'}
                                </h3>

                            </div>

                        </div>


                        <div className="reports-table-wrapper">

                            <table className="reports-table household-table">

                                <thead>

                                <tr>

                                    <th>
                                        Rank
                                    </th>

                                    <th>
                                        Flat
                                    </th>

                                    <th>
                                        Resident
                                    </th>

                                    <th>
                                        Consumption
                                    </th>

                                    <th>
                                        Comparison
                                    </th>

                                </tr>

                                </thead>

                                <tbody>

                                {selectedHouseholds.length === 0 ? (

                                    <tr>

                                        <td
                                            colSpan="5"
                                            className="reports-table-empty"
                                        >
                                            No household data available
                                            for this billing period.
                                        </td>

                                    </tr>

                                ) : (

                                    selectedHouseholds.map(
                                        (item, index) => {

                                            const consumption =
                                                Number(
                                                    item.consumption || 0
                                                )

                                            const average =
                                                householdAverage

                                            const difference =
                                                consumption -
                                                average

                                            return (

                                                <tr
                                                    key={`${item.billingCycleId}-${item.residentId}`}
                                                >

                                                    <td>
                                                            <span className="reports-rank">
                                                                {index + 1}
                                                            </span>
                                                    </td>

                                                    <td>
                                                        <strong>
                                                            {item.flatNumber ||
                                                                '-'}
                                                        </strong>
                                                    </td>

                                                    <td>
                                                        {item.residentName ||
                                                            '-'}
                                                    </td>

                                                    <td>
                                                        <strong>
                                                            {formatNumber(
                                                                consumption
                                                            )} kL
                                                        </strong>
                                                    </td>

                                                    <td>

                                                        {Math.abs(
                                                            difference
                                                        ) < 0.01 ? (

                                                            <span className="reports-comparison equal">
                                                                    Community average
                                                                </span>

                                                        ) : difference > 0 ? (

                                                            <span className="reports-comparison higher">
                                                                    {formatNumber(
                                                                        Math.abs(
                                                                            difference
                                                                        )
                                                                    )} kL above average
                                                                </span>

                                                        ) : (

                                                            <span className="reports-comparison lower">
                                                                    {formatNumber(
                                                                        Math.abs(
                                                                            difference
                                                                        )
                                                                    )} kL below average
                                                                </span>

                                                        )}

                                                    </td>

                                                </tr>

                                            )
                                        }
                                    )

                                )}

                                </tbody>

                            </table>

                        </div>

                    </div>

                </section>
            )}

            {/* =================================================
    HOUSEHOLD INSIGHTS
================================================= */}

            {activeTab === 'household-insights' && (

                <section className="reports-section">

                    <div className="reports-section-heading">

                        <div>

                <span>
                    HOUSEHOLD INSIGHTS
                </span>

                            <h2>
                                Consumption distribution
                            </h2>

                        </div>

                        <p>
                            Visual comparison of household water
                            consumption for the selected billing period.
                        </p>

                    </div>


                    <div className="reports-panel">

                        <div className="reports-panel-header">

                            <div>

                    <span>
                        CONSUMPTION COMPARISON
                    </span>

                                <h3>
                                    {selectedPeriod?.period ||
                                        'Selected period'}
                                </h3>

                            </div>

                            <strong className="reports-panel-total">
                                Average {formatNumber(
                                householdAverage
                            )} kL
                            </strong>

                        </div>


                        {selectedHouseholds.length === 0 ? (

                            <div className="reports-empty">
                                No household consumption data available
                                for this billing period.
                            </div>

                        ) : (

                            <div className="household-insights-chart">

                                {selectedHouseholds.map(
                                    (item, index) => {

                                        const consumption =
                                            Number(
                                                item.consumption || 0
                                            )

                                        const maxConsumption =
                                            Math.max(
                                                ...selectedHouseholds.map(
                                                    household =>
                                                        Number(
                                                            household.consumption || 0
                                                        )
                                                )
                                            )

                                        const percentage =
                                            maxConsumption > 0
                                                ? (
                                                consumption /
                                                maxConsumption
                                            ) * 100
                                                : 0

                                        return (

                                            <div
                                                className="household-insight-row"
                                                key={`${item.billingCycleId}-${item.residentId}`}
                                            >

                                                <div className="household-insight-info">

                                        <span className="household-insight-rank">
                                            {index + 1}
                                        </span>

                                                    <div>

                                                        <strong>
                                                            {item.flatNumber || '-'}
                                                        </strong>

                                                        <small>
                                                            {item.residentName || '-'}
                                                        </small>

                                                    </div>

                                                </div>


                                                <div className="household-insight-bar-area">

                                                    <div className="household-insight-track">

                                                        <div
                                                            className="household-insight-bar"
                                                            style={{
                                                                width:
                                                                    `${Math.max(
                                                                        percentage,
                                                                        consumption > 0
                                                                            ? 4
                                                                            : 0
                                                                    )}%`
                                                            }}
                                                        />

                                                    </div>

                                                    <strong className="household-insight-value">
                                                        {formatNumber(
                                                            consumption
                                                        )} kL
                                                    </strong>

                                                </div>

                                            </div>

                                        )
                                    }
                                )}

                            </div>

                        )}

                    </div>

                </section>

            )}

        </div>
    )
}

export default AdminReports