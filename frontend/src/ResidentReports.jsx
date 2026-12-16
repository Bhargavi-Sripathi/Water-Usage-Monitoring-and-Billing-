
import { useEffect, useMemo, useState } from 'react'
import './ResidentReports.css'

function ResidentReports() {

    const [activeSection, setActiveSection] =
        useState('benchmark')

    const [report, setReport] = useState(null)

    const [loading, setLoading] =
        useState(true)

    const [error, setError] =
        useState('')

    const [activeBillingPoint, setActiveBillingPoint] =
        useState(null)

    const [selectedConsumptionMonth, setSelectedConsumptionMonth] =
        useState('')
    // --------------------------------------------------
    // LOAD REPORT DATA FROM BACKEND
    // --------------------------------------------------

    useEffect(() => {

        const fetchResidentReport = async () => {

            try {

                setLoading(true)
                setError('')

                /*
                 * The Reports API uses the currently
                 * authenticated resident.
                 *
                 * Make sure your application's login
                 * token is stored in localStorage.
                 */

                const token =
                    localStorage.getItem('residentToken')


                const headers = {
                    'Content-Type': 'application/json'
                }


                if (token) {
                    headers.Authorization =
                        `Bearer ${token}`
                }


                const response = await fetch(
                    '/api/resident/reports',
                    {
                        method: 'GET',
                        headers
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

            } catch (err) {

                console.error(
                    'Resident Reports Error:',
                    err
                )

                setError(
                    err.message ||
                    'Unable to load resident reports.'
                )

            } finally {

                setLoading(false)

            }

        }


        fetchResidentReport()

    }, [])


    // --------------------------------------------------
    // BENCHMARK MESSAGE
    // --------------------------------------------------

    const benchmarkMessage = useMemo(() => {

        if (!report?.benchmark) {
            return ''
        }


        if (
            report.benchmark.resident >
            report.benchmark.communityAverage
        ) {

            return `Your usage is ${Math.abs(
    report.efficiency
)}% above average.`

        }


        if (
            report.benchmark.resident <
            report.benchmark.communityAverage
        ) {

            return `Your usage is ${Math.abs(
    report.efficiency
)}% below average.`

        }


        return 'Your usage is equal to the community average.'

    }, [report])


    const downloadStatement = async () => {

        try {

            const token =
                localStorage.getItem('residentToken')

            const headers = {}

            if (token) {
                headers.Authorization =
                    `Bearer ${token}`
            }

            const response = await fetch(
                '/api/resident/reports/pdf',
                {
                    method: 'GET',
                    headers
                }
            )

            if (!response.ok) {

                throw new Error(
                    `Failed to download statement (${response.status})`
                )

            }

            const blob =
                await response.blob()

            const url =
                URL.createObjectURL(blob)

            const link =
                document.createElement('a')

            link.href = url

            link.download =
                'WaterMaster_Overall_Resident_Report.pdf'

            document.body.appendChild(link)

            link.click()

            document.body.removeChild(link)

            URL.revokeObjectURL(url)

        } catch (err) {

            console.error(
                'Resident Statement Download Error:',
                err
            )

            alert(
                'Unable to download the statement. Please try again.'
            )

        }

    }

// ==================================================
// MONTHLY REPORT DOWNLOAD
// ==================================================

    const downloadMonthlyReport = () => {

        if (!selectedMonth) {
            alert('Please select a billing month.')
            return
        }

        const selectedMonthData =
            monthlyConsumption.find(
                item => item.month === selectedMonth
            )

        if (!selectedMonthData) {
            alert('No data available for the selected month.')
            return
        }

        const communityData =
            monthlyCommunityAverage.find(
                item => item.month === selectedMonth
            )

        const consumption =
            Number(selectedMonthData.value || 0)

        const selectedCommunityAverage =
            Number(communityData?.value || 0)

        const difference =
            consumption - selectedCommunityAverage

        const selectedBilling =
            sortedBillingHistory.find(
                item => item.period === selectedMonth
            ) ||
            sortedBillingHistory.find(
                item =>
                    item.period?.includes(
                        selectedMonth.split(' ')[1]
                    )
            )

        const billAmount =
            Number(selectedBilling?.amount || 0)

        const paidAmount =
            Number(selectedBilling?.paidAmount || 0)

        const remainingAmount =
            Number(selectedBilling?.remainingAmount || 0)

        const status =
            selectedBilling?.status === 'SETTLED' ||
            selectedBilling?.status === 'PAID'
                ? 'PAID'
                : 'UNPAID'

        const dueDate =
            selectedBilling?.dueDate || ''

        const rows = [

            [
                'Billing Period',
                'Consumption (kL)',
                'Community Average (kL)',
                'Difference (kL)',
                'Bill Amount (₹)',
                'Paid Amount (₹)',
                'Remaining Amount (₹)',
                'Status',
                'Due Date'
            ],

            [
                selectedMonth,
                consumption.toFixed(2),
                selectedCommunityAverage.toFixed(2),
                difference.toFixed(2),
                billAmount.toFixed(2),
                paidAmount.toFixed(2),
                remainingAmount.toFixed(2),
                status,
                dueDate
            ]

        ]

        const csvContent =
            rows
                .map(row =>
                    row
                        .map(value =>
                            `"${String(value).replace(/"/g, '""')}"`
                        )
                        .join(',')
                )
                .join('\n')

        const blob =
            new Blob(
                [csvContent],
                {
                    type: 'text/csv;charset=utf-8;'
                }
            )

        const url =
            URL.createObjectURL(blob)

        const link =
            document.createElement('a')

        link.href = url

        link.download =
            `${selectedMonth.replace(/\s+/g, '_')}_Monthly_Report.csv`

        document.body.appendChild(link)

        link.click()

        document.body.removeChild(link)

        URL.revokeObjectURL(url)
    }



// --------------------------------------------------
// FORMAT CURRENCY
// --------------------------------------------------

const formatCurrency = (value) => {

    return new Intl.NumberFormat(
        'en-IN',
        {
            style: 'currency',
            currency: 'INR',
            maximumFractionDigits: 2
        }
    ).format(value ?? 0)

}


// --------------------------------------------------
// STATUS CLASS
// --------------------------------------------------

    const getStatusClass = (status) => {

        if (status === 'SETTLED' || status === 'PAID') {

            return 'resident-report-status settled'

        }

        return 'resident-report-status unpaid'

    }

// --------------------------------------------------
// LOADING STATE
// --------------------------------------------------

if (loading) {

    return (

        <div className="resident-reports-page">

            <div className="resident-report-loading">

                <h2>
                    Loading Reports...
                </h2>

                <p>
                    Fetching your water consumption
                    and billing information.
                </p>

            </div>

        </div>

    )

}


// --------------------------------------------------
// ERROR STATE
// --------------------------------------------------

if (error || !report) {

    return (

        <div className="resident-reports-page">

            <div className="resident-report-error">

                <h2>
                    Unable to Load Reports
                </h2>

                <p>
                    {error ||
                        'No report data was returned from the server.'}
                </p>

                <button
                    onClick={() =>
                        window.location.reload()
                    }
                >
                    Try Again
                </button>

            </div>

        </div>

    )

}


// --------------------------------------------------
// SAFE DATA VALUES
// --------------------------------------------------

const monthlyConsumption =
    report.monthlyConsumption || []

    const monthlyCommunityAverage =
        report.monthlyCommunityAverage || []


    const billingHistory =
        report.billingHistory || []


    const monthOrder = {
        January: 0,
        February: 1,
        March: 2,
        April: 3,
        May: 4,
        June: 5,
        July: 6,
        August: 7,
        September: 8,
        October: 9,
        November: 10,
        December: 11
    }


    const sortedBillingHistory =
        [...billingHistory].sort((a, b) => {

            const [monthA, yearA] =
                a.period.split(' ')

            const [monthB, yearB] =
                b.period.split(' ')

            const dateA =
                Number(yearA) * 12 +
                monthOrder[monthA]

            const dateB =
                Number(yearB) * 12 +
                monthOrder[monthB]

            return dateA - dateB
        })

const benchmark =
    report.benchmark || {
        resident: 0,
        communityAverage: 0,
        efficientTarget: 0
    }




// --------------------------------------------------
// MONTHLY CONSUMPTION ANALYSIS
// --------------------------------------------------

    const selectedMonth =
        selectedConsumptionMonth ||
        monthlyConsumption[
        monthlyConsumption.length - 1
            ]?.month ||
        ''


    const selectedMonthIndex =
        monthlyConsumption.findIndex(
            item => item.month === selectedMonth
        )


    const selectedMonthData =
        selectedMonthIndex >= 0
            ? monthlyConsumption[selectedMonthIndex]
            : null

    const selectedMonthCommunityData =
        monthlyCommunityAverage.find(
            item => item.month === selectedMonth
        )

    const selectedMonthCommunityAverage =
        Number(
            selectedMonthCommunityData?.value || 0
        )


    const previousMonthData =
        selectedMonthIndex > 0
            ? monthlyConsumption[selectedMonthIndex - 1]
            : null


    const selectedMonthConsumption =
        Number(
            selectedMonthData?.value || 0
        )


    const previousMonthConsumption =
        Number(
            previousMonthData?.value || 0
        )


    const communityAverage =
        Number(
            benchmark.communityAverage || 0
        )


    const monthlyChange =
        previousMonthConsumption > 0
            ? (
            (
                selectedMonthConsumption -
                previousMonthConsumption
            ) /
            previousMonthConsumption
        ) * 100
            : null


    const monthlyComparisonMax =
        Math.max(
            selectedMonthConsumption,
            previousMonthConsumption,
            selectedMonthCommunityAverage,
            1
        )


// --------------------------------------------------
// BENCHMARK MAX VALUE
// --------------------------------------------------

const benchmarkMax =
    Math.max(
        benchmark.resident || 0,
        benchmark.communityAverage || 0,
        benchmark.efficientTarget || 0,
        1
    )


// --------------------------------------------------
// MONTHLY MAX VALUE
// --------------------------------------------------

const monthlyMax =
    Math.max(
        ...monthlyConsumption.map(
            item => Number(item.value) || 0
        ),
        1
    )


// --------------------------------------------------
// DAILY MAX VALUE
// --------------------------------------------------



// --------------------------------------------------
// BILLING CHART DATA
// --------------------------------------------------

    const billingChartData =
        [...sortedBillingHistory]

// --------------------------------------------------
// BILLING CHART DIMENSIONS
// --------------------------------------------------

    const billingChartWidth =
        Math.max(
            900,
            billingChartData.length * 220
        )

    const billingChartHeight = 420


    const billingChartLeft = 65
    const billingChartRight = 25
    const billingChartTop = 25
    const billingChartBottom = 55

    const billingPlotWidth =
        billingChartWidth -
        billingChartLeft -
        billingChartRight

    const billingPlotHeight =
        billingChartHeight -
        billingChartTop -
        billingChartBottom


    const billingMax =
        Math.max(
            ...billingChartData.map(
                item => Number(item.amount) || 0
            ),
            1
        )


    const billingPoints =
        billingChartData.map(
            (item, index) => {

                const x =
                    billingChartData.length === 1
                        ? billingChartLeft +
                        billingPlotWidth / 2
                        : billingChartLeft +
                        (
                            index /
                            (billingChartData.length - 1)
                        ) *
                        billingPlotWidth


                const amount =
                    Number(item.amount) || 0


                const y =
                    billingChartTop +
                    billingPlotHeight -
                    (
                        amount /
                        billingMax
                    ) *
                    billingPlotHeight


                return {
                    ...item,
                    x,
                    y
                }

            }
        )


    const billingLinePath =
        billingPoints.length > 0
            ? billingPoints
                .map(
                    (point, index) =>
                        `${index === 0 ? 'M' : 'L'} ${point.x} ${point.y}`
                )
                .join(' ')
            : ''


return (

    <div className="resident-reports-page">

        {/* =================================================
                PAGE HEADER
            ================================================= */}

        <div className="resident-reports-header">

            <div>


                <p>
                    View your water consumption, billing,
                    efficiency and community benchmarks.
                </p>

            </div>


            {/* DOWNLOAD STATEMENT */}

            <button
                className="resident-report-download"
                onClick={downloadStatement}
            >
                <span>↓</span>

                Download My Statement

            </button>
        </div>

        {/* =================================================
                SUMMARY CARDS
            ================================================= */}

        <section className="resident-report-summary-grid">

            {/* TOTAL CONSUMPTION */}

            <div className="resident-report-summary-card">

                <div className="resident-report-summary-icon blue">
                    💧
                </div>

                <div>

                        <span>
                            My Total Consumption
                        </span>

                    <strong>
                        {Number(
                            report.totalConsumption || 0
                        ).toFixed(2)} kL
                    </strong>

                    <small>
                        Across all billed cycles
                    </small>

                </div>

            </div>


            {/* MONTHLY AVERAGE */}

            <div className="resident-report-summary-card">

                <div className="resident-report-summary-icon purple">
                    ◴
                </div>

                <div>

                        <span>
                            My Monthly Average
                        </span>

                    <strong>
                        {Number(
                            report.monthlyAverage || 0
                        ).toFixed(2)} kL
                    </strong>

                    <small>
                        Your household baseline
                    </small>

                </div>

            </div>


            {/* EFFICIENCY */}

            <div className="resident-report-summary-card">

                <div className="resident-report-summary-icon green">
                    ↗
                </div>

                <div>

                        <span>
                            Efficiency Standing
                        </span>

                    <strong className="green-text">

                        {Number(
                            report.efficiency || 0
                        ).toFixed(0)}%

                        {benchmark.resident >
                        benchmark.communityAverage
                            ? ' Higher'
                            : benchmark.resident <
                            benchmark.communityAverage
                                ? ' Lower'
                                : ' Equal'}

                    </strong>

                    <small>
                        Compared with community average
                    </small>

                </div>

            </div>


            {/* OUTSTANDING DUES */}

            <div className="resident-report-summary-card">

                <div className="resident-report-summary-icon orange">
                    ₹
                </div>

                <div>

                        <span>
                            Outstanding Dues
                        </span>

                    <strong className="orange-text">
                        {formatCurrency(
                            report.outstandingDues
                        )}
                    </strong>

                    <small>
                        Payment pending
                    </small>

                </div>

            </div>

        </section>


        {/* =================================================
                CONSERVATION SCORE
            ================================================= */}

        <section className="resident-report-score-card">

            <div className="resident-report-score-left">

                <div className="resident-report-score-icon">
                    ★
                </div>

                <div>

                        <span>
                            WATER CONSERVATION SCORE
                        </span>

                    <h2>
                        Efficient Water Saver
                    </h2>

                    <p>
                        Your consumption performance is being
                        compared with the community benchmark.
                    </p>

                </div>

            </div>


            <div className="resident-report-score">

                <strong>
                    {Number(
                        report.conservationScore || 0
                    )}
                </strong>

                <span>
                        /100
                    </span>

            </div>

        </section>


        {/* =================================================
                SECTION TABS
            ================================================= */}

        <div className="resident-report-tabs">

            {/* BENCHMARK */}

            <button
                className={
                    activeSection === 'benchmark'
                        ? 'active'
                        : ''
                }
                onClick={() =>
                    setActiveSection('benchmark')
                }
            >
                ◉ Peer Benchmarking
            </button>

            {/* MONTHLY CONSUMPTION */}

            <button
                className={
                    activeSection === 'monthly'
                        ? 'active'
                        : ''
                }
                onClick={() =>
                    setActiveSection('monthly')
                }
            >
                ▥ Monthly Consumption
            </button>


            {/* HISTORICAL CONSUMPTION */}

            <button
                className={
                    activeSection === 'historical'
                        ? 'active'
                        : ''
                }
                onClick={() =>
                    setActiveSection('historical')
                }
            >
                ▤ Historical Consumption
            </button>


            {/* BILLING */}

            <button
                className={
                    activeSection === 'billing'
                        ? 'active'
                        : ''
                }
                onClick={() =>
                    setActiveSection('billing')
                }
            >
                ▣ Billing History
            </button>

        </div>


        {/* =================================================
                BENCHMARK SECTION
            ================================================= */}

        {activeSection === 'benchmark' && (

            <section className="resident-report-main-grid">

                {/* PEER BENCHMARK */}

                <div className="resident-report-panel">

                    <div className="resident-report-panel-header">

                        <div>

                            <h2>
                                Peer Benchmarking & Community Comparison
                            </h2>

                            <p>
                                Compare your household consumption
                                against anonymous community benchmarks.
                            </p>

                        </div>

                    </div>


                    <div className="benchmark-chart">

                        {/* MY HOUSEHOLD */}

                        <div className="benchmark-row">

                                <span>
                                    My Household
                                </span>

                            <div className="benchmark-track">

                                <div
                                    className="benchmark-bar resident"
                                    style={{
                                        width: `${Math.min(
                                            (
                                                Number(
                                                    benchmark.resident
                                                ) /
                                                benchmarkMax
                                            ) * 100,
                                            100
                                        )}%`
                                    }}
                                />

                            </div>

                            <strong>
                                {Number(
                                    benchmark.resident || 0
                                ).toFixed(2)} kL
                            </strong>

                        </div>


                        {/* COMMUNITY AVERAGE */}

                        <div className="benchmark-row">

                                <span>
                                    Community Average
                                </span>

                            <div className="benchmark-track">

                                <div
                                    className="benchmark-bar average"
                                    style={{
                                        width: `${Math.min(
                                            (
                                                Number(
                                                    benchmark.communityAverage
                                                ) /
                                                benchmarkMax
                                            ) * 100,
                                            100
                                        )}%`
                                    }}
                                />

                            </div>

                            <strong>
                                {Number(
                                    benchmark.communityAverage || 0
                                ).toFixed(2)} kL
                            </strong>

                        </div>


                        {/* EFFICIENT TARGET */}

                        <div className="benchmark-row">

                                <span>
                                    Efficient Target
                                </span>

                            <div className="benchmark-track">

                                <div
                                    className="benchmark-bar target"
                                    style={{
                                        width: `${Math.min(
                                            (
                                                Number(
                                                    benchmark.efficientTarget
                                                ) /
                                                benchmarkMax
                                            ) * 100,
                                            100
                                        )}%`
                                    }}
                                />

                            </div>

                            <strong>
                                {Number(
                                    benchmark.efficientTarget || 0
                                ).toFixed(2)} kL
                            </strong>

                        </div>

                    </div>


                    <div className="resident-report-insight">

                            <span>
                                ↗
                            </span>

                        <strong>
                            {benchmarkMessage}
                        </strong>

                    </div>

                </div>



            </section>

        )}

        {/* =================================================
        MONTHLY CONSUMPTION
    ================================================= */}

        {activeSection === 'monthly' && (

            <section className="resident-report-panel full">

                <div className="resident-report-panel-header">

                    <div>

                        <h2>
                            Monthly Consumption
                        </h2>

                        <p>
                            Review your consumption for a selected
                            billing month and compare it with the
                            previous month and community benchmark.
                        </p>

                    </div>

                </div>



                {/* =================================================
    MONTH SELECTOR
================================================= */}

                <div className="monthly-consumption-selector">

                    <label>
                        Select Billing Month
                    </label>

                    <select
                        value={selectedMonth}
                        onChange={(event) =>
                            setSelectedConsumptionMonth(
                                event.target.value
                            )
                        }
                    >

                        {monthlyConsumption.length === 0 ? (

                            <option value="">
                                No months available
                            </option>

                        ) : (

                            monthlyConsumption.map(
                                (item, index) => (

                                    <option
                                        key={index}
                                        value={item.month}
                                    >
                                        {item.month}
                                    </option>

                                )
                            )

                        )}

                    </select>

                    <button
                        type="button"
                        className="resident-report-download monthly-report-download"
                        onClick={downloadMonthlyReport}
                        title="Download Monthly Report"
                    >
                        <span>↓</span>
                        Download Monthly Report
                    </button>

                </div>



                {/* =================================================
                MONTHLY SUMMARY CARDS
            ================================================= */}

                <div className="monthly-consumption-summary">

                    {/* CURRENT MONTH */}

                    <div className="monthly-consumption-card">

                <span>
                    Selected Month
                </span>

                        <strong>
                            {selectedMonthConsumption.toFixed(2)} kL
                        </strong>

                        <small>
                            {selectedMonth || 'No month selected'}
                        </small>

                    </div>


                    {/* PREVIOUS MONTH */}

                    <div className="monthly-consumption-card">

                <span>
                    Previous Month
                </span>

                        <strong>
                            {previousMonthData
                                ? `${previousMonthConsumption.toFixed(2)} kL`
                                : 'N/A'}
                        </strong>

                        <small>
                            {previousMonthData?.month ||
                                'No previous month available'}
                        </small>

                    </div>


                    {/* COMMUNITY AVERAGE */}

                    <div className="monthly-consumption-card">
                        <span>Community Average</span>
                        <strong>
                            {selectedMonthCommunityAverage.toFixed(2)} kL
                        </strong>
                        <small>
                            {selectedMonth || 'Selected month'} community average
                        </small>
                    </div>
                </div>


                {/* =================================================
                USAGE COMPARISON
            ================================================= */}

                <div className="monthly-consumption-chart-section">

                    <div className="monthly-consumption-chart-header">

                        <div>

                            <h3>
                                Usage Comparison
                            </h3>

                            <p>
                                Consumption comparison for the selected
                                billing month.
                            </p>

                        </div>

                        <span>
                    Consumption (kL)
                </span>

                    </div>


                    {monthlyConsumption.length === 0 ? (

                        <div className="monthly-consumption-empty">

                            No monthly consumption data available.

                        </div>

                    ) : (

                        <div className="monthly-consumption-bars">

                            {/* SELECTED MONTH */}

                            <div className="monthly-consumption-bar-column">

                                <div className="monthly-consumption-bar-value">

                                    {selectedMonthConsumption.toFixed(2)} kL

                                </div>

                                <div className="monthly-consumption-bar-area">

                                    <div
                                        className="monthly-consumption-bar current"
                                        style={{
                                            height:
                                                `${Math.max(
                                                    (
                                                        selectedMonthConsumption /
                                                        monthlyComparisonMax
                                                    ) * 100,
                                                    3
                                                )}%`
                                        }}
                                    />

                                </div>

                                <span>
                            {selectedMonth || 'Selected Month'}
                        </span>

                            </div>


                            {/* PREVIOUS MONTH */}

                            <div className="monthly-consumption-bar-column">

                                <div className="monthly-consumption-bar-value">

                                    {previousMonthData
                                        ? `${previousMonthConsumption.toFixed(2)} kL`
                                        : 'N/A'}

                                </div>

                                <div className="monthly-consumption-bar-area">

                                    {previousMonthData && (

                                        <div
                                            className="monthly-consumption-bar previous"
                                            style={{
                                                height:
                                                    `${Math.max(
                                                        (
                                                            previousMonthConsumption /
                                                            monthlyComparisonMax
                                                        ) * 100,
                                                        3
                                                    )}%`
                                            }}
                                        />

                                    )}

                                </div>

                                <span>
                            {previousMonthData?.month ||
                                'Previous Month'}
                        </span>

                            </div>


                            {/* COMMUNITY AVERAGE */}

                            <div className="monthly-consumption-bar-column">

                                <div className="monthly-consumption-bar-value">
                                    {selectedMonthCommunityAverage.toFixed(2)} kL
                                </div>

                                <div className="monthly-consumption-bar-area">

                                    <div
                                        className="monthly-consumption-bar community"
                                        style={{
                                            height:
                                                `${Math.max(
                                                    (
                                                        selectedMonthCommunityAverage /
                                                        monthlyComparisonMax
                                                    ) * 100,
                                                    3
                                                )}%`
                                        }}
                                    />

                                </div>

                                <span>
                            Community Average
                        </span>

                            </div>

                        </div>

                    )}

                </div>


                {/* =================================================
                MONTHLY CHANGE
            ================================================= */}

                <div className="monthly-consumption-change">

                    <div>

                <span>
                    Change from Previous Month
                </span>

                        <strong>
                            {monthlyChange === null
                                ? 'N/A'
                                : `${monthlyChange >= 0 ? '+' : ''}${monthlyChange.toFixed(1)}%`}
                        </strong>

                    </div>


                    <p>

                        {monthlyChange === null

                            ? 'A previous month is required to calculate the change.'

                            : monthlyChange > 0

                                ? `Your consumption increased by ${Math.abs(monthlyChange).toFixed(1)}% compared with ${previousMonthData?.month}.`

                                : monthlyChange < 0

                                    ? `Your consumption decreased by ${Math.abs(monthlyChange).toFixed(1)}% compared with ${previousMonthData?.month}.`

                                    : `Your consumption is unchanged compared with ${previousMonthData?.month}.`

                        }

                    </p>

                </div>


                {/* =================================================
                MONTHLY INTERPRETATION
            ================================================= */}

                <div className="monthly-consumption-insight">

            <span>
                ↗
            </span>

                    <div>

                        <strong>
                            Monthly Usage Insight
                        </strong>

                        <p>

                            {selectedMonthConsumption >
                            selectedMonthCommunityAverage
                                ? `Your consumption for ${selectedMonth} is ${(
                                    selectedMonthConsumption -
                                    selectedMonthCommunityAverage
                                ).toFixed(2)} kL above the community average.`

                                :selectedMonthConsumption <
                                selectedMonthCommunityAverage
                                    ? `Your consumption for ${selectedMonth} is ${(
                                        selectedMonthCommunityAverage -
                                        selectedMonthConsumption
                                    ).toFixed(2)} kL below the community average.`

                                    : `Your consumption for ${selectedMonth} is equal to the community average.`

                            }

                        </p>

                    </div>

                </div>

            </section>

        )}
        {/* =================================================
                HISTORICAL CONSUMPTION
            ================================================= */}

        {activeSection === 'historical' && (

            <section className="resident-report-panel full">

                <div className="resident-report-panel-header">

                    <div>

                        <h2>
                            Historical Consumption
                        </h2>

                        <p>
                            Review your monthly water consumption
                            across available billing periods.
                        </p>

                    </div>

                    <span className="historical-consumption-unit">
                        Consumption (kL)
                    </span>

                </div>


                {monthlyConsumption.length === 0 ? (

                    <div className="historical-consumption-empty">

                        No consumption history available.

                    </div>

                ) : (

                    <div className="historical-consumption-chart-wrapper">

                        <div
                            className="historical-consumption-chart"
                            style={{
                                minWidth: `${Math.max(
                                    monthlyConsumption.length * 110,
                                    760
                                )}px`
                            }}
                        >

                            {/* Y AXIS */}

                            <div className="historical-y-axis">

                                <span>
                                    {monthlyMax.toFixed(0)}
                                </span>

                                <span>
                                    {(monthlyMax * 0.75).toFixed(0)}
                                </span>

                                <span>
                                    {(monthlyMax * 0.50).toFixed(0)}
                                </span>

                                <span>
                                    {(monthlyMax * 0.25).toFixed(0)}
                                </span>

                                <span>
                                    0
                                </span>

                            </div>


                            {/* CHART AREA */}

                            <div className="historical-chart-area">

                                {/* GRID LINES */}

                                <div className="historical-grid-line line-100" />
                                <div className="historical-grid-line line-75" />
                                <div className="historical-grid-line line-50" />
                                <div className="historical-grid-line line-25" />
                                <div className="historical-grid-line line-0" />


                                {/* BARS */}

                                <div className="historical-bars">

                                    {monthlyConsumption.map(
                                        (item, index) => {

                                            const value =
                                                Number(
                                                    item.value
                                                ) || 0

                                            const height =
                                                monthlyMax > 0
                                                    ? Math.max(
                                                        (
                                                            value /
                                                            monthlyMax
                                                        ) * 100,
                                                        value > 0
                                                            ? 2
                                                            : 0
                                                    )
                                                    : 0

                                            return (

                                                <div
                                                    className="historical-bar-column"
                                                    key={index}
                                                >

                                                    <div className="historical-bar-value">

                                                        {value.toFixed(2)} kL

                                                    </div>


                                                    <div className="historical-bar-area">

                                                        <div
                                                            className="historical-bar"
                                                            style={{
                                                                height:
                                                                    `${height}%`
                                                            }}
                                                        />

                                                    </div>


                                                    <span className="historical-month-label">
                                                        {item.month}
                                                    </span>

                                                </div>

                                            )

                                        }
                                    )}

                                </div>

                            </div>

                        </div>

                    </div>

                )}


                <div className="historical-consumption-note">

                    <span>
                        ↗
                    </span>

                    <p>
                        Historical consumption is based on your
                        recorded monthly water usage for each
                        available billing period.
                    </p>

                </div>

            </section>

        )}


        {/* =================================================
        BILLING HISTORY
    ================================================= */}

        {activeSection === 'billing' && (

            <section className="resident-report-panel full">

                <div className="resident-report-panel-header">

                    <div>

                        <h2>
                            Billing History & Payment Analysis
                        </h2>

                        <p>
                            Review your billing records and track
                            how your billed amount changes over time.
                        </p>

                    </div>

                </div>


                {/* =================================================
                BILLING TABLE
            ================================================= */}

                {billingHistory.length === 0 ? (

                    <div className="resident-billing-empty">

                        <h3>
                            No Billing History Available
                        </h3>

                        <p>
                            Billing records will appear here once
                            invoices are generated.
                        </p>

                    </div>

                ) : (

                    <>

                        <div className="resident-billing-table-wrapper">

                            <table className="resident-billing-table">

                                <thead>

                                <tr>

                                    <th>
                                        Billing Period
                                    </th>

                                    <th>
                                        Consumption
                                    </th>

                                    <th>
                                        Bill Amount
                                    </th>

                                    <th>
                                        Paid Amount
                                    </th>

                                    <th>
                                        Remaining
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                </tr>

                                </thead>


                                <tbody>

                                {sortedBillingHistory.map(
                                    (item, index) => (

                                        <tr key={index}>

                                            <td>

                                                <strong>
                                                    {item.period}
                                                </strong>

                                            </td>


                                            <td>

                                                {Number(
                                                    item.consumption || 0
                                                ).toFixed(2)} kL

                                            </td>


                                            <td>

                                                {formatCurrency(
                                                    item.amount
                                                )}

                                            </td>


                                            <td>

                                                {formatCurrency(
                                                    item.paidAmount
                                                )}

                                            </td>


                                            <td>

                                                {formatCurrency(
                                                    item.remainingAmount
                                                )}

                                            </td>


                                            <td>

                                        <span
                                            className={
                                                getStatusClass(
                                                    item.status
                                                )
                                            }
                                        >

                                            {item.status === 'SETTLED' ||
                                            item.status === 'PAID'
                                                ? 'Paid'
                                                : 'Unpaid'}

                                        </span>

                                            </td>

                                        </tr>

                                    )
                                )}

                                </tbody>

                            </table>

                        </div>


                        {/* =================================================
                        BILLING AMOUNT TREND
                    ================================================= */}

                        <div className="resident-billing-chart-section">

                            <div className="resident-billing-chart-header">

                                <div>

                                    <h3>
                                        Billing Amount Trend
                                    </h3>

                                    <p>
                                        Monthly billed amount across
                                        your billing history.
                                    </p>

                                </div>

                                <span>
                            Amount (₹)
                        </span>

                            </div>


                            {billingPoints.length === 0 ? (

                                <div className="resident-billing-empty-chart">

                                    No billing data available for chart.

                                </div>

                            ) : (

                                <div className="resident-billing-chart-wrapper">


                                    <div className="resident-billing-chart-scroll-content">


                                        <svg
                                            className="resident-billing-chart"
                                            style={{
                                                width: `${billingChartWidth}px`,
                                                minWidth: `${billingChartWidth}px`,
                                                height: `${billingChartHeight}px`
                                            }}
                                            viewBox={`0 0 ${billingChartWidth} ${billingChartHeight}`}
                                            preserveAspectRatio="none"
                                            onMouseLeave={() =>
                                                setActiveBillingPoint(null)
                                            }
                                        >

                                        {/* ================================
                                    HORIZONTAL GRID LINES
                                ================================= */}

                                        {[0, 25, 50, 75, 100].map(
                                            percentage => {

                                                const y =
                                                    billingChartTop +
                                                    billingPlotHeight -
                                                    (
                                                        percentage /
                                                        100
                                                    ) *
                                                    billingPlotHeight

                                                const value =
                                                    (
                                                        billingMax *
                                                        percentage /
                                                        100
                                                    )

                                                return (

                                                    <g
                                                        key={percentage}
                                                    >

                                                        <line
                                                            x1={
                                                                billingChartLeft
                                                            }
                                                            x2={
                                                                billingChartWidth -
                                                                billingChartRight
                                                            }
                                                            y1={y}
                                                            y2={y}
                                                            className="billing-grid-line"
                                                        />

                                                        <text
                                                            x="5"
                                                            y={y + 4}
                                                            className="billing-axis-label"
                                                        >
                                                            ₹{Math.round(value)}
                                                        </text>

                                                    </g>

                                                )

                                            }
                                        )}


                                        {/* ================================
                                    X AXIS
                                ================================= */}

                                        <line
                                            x1={billingChartLeft}
                                            x2={
                                                billingChartWidth -
                                                billingChartRight
                                            }
                                            y1={
                                                billingChartTop +
                                                billingPlotHeight
                                            }
                                            y2={
                                                billingChartTop +
                                                billingPlotHeight
                                            }
                                            className="billing-axis-line"
                                        />


                                        {/* ================================
                                    BILLING LINE
                                ================================= */}

                                        <path
                                            d={billingLinePath}
                                            className="billing-trend-line"
                                            fill="none"
                                        />


                                        {/* ================================
                                    HOVER AREAS
                                ================================= */}

                                        {billingPoints.map(
                                            (point, index) => (

                                                <rect
                                                    key={index}
                                                    x={
                                                        point.x -
                                                        45
                                                    }
                                                    y={
                                                        billingChartTop
                                                    }
                                                    width="90"
                                                    height={
                                                        billingPlotHeight
                                                    }
                                                    fill="transparent"
                                                    className="billing-hover-area"
                                                    onMouseEnter={() =>
                                                        setActiveBillingPoint(
                                                            point
                                                        )
                                                    }
                                                />

                                            )
                                        )}


                                        {/* ================================
                                    X AXIS LABELS
                                ================================= */}

                                        {billingPoints.map(
                                            (point, index) => (

                                                <text
                                                    key={index}
                                                    x={point.x}
                                                    y={
                                                        billingChartHeight -
                                                        18
                                                    }
                                                    textAnchor="middle"
                                                    className="billing-month-label"
                                                >
                                                    {point.period}
                                                </text>

                                            )
                                        )}

                                    </svg>



                                </div>




                            {/* ================================
TOOLTIP
================================= */}

                            {activeBillingPoint && (

                                        <div
                                            className="resident-billing-tooltip"
                                            style={{
                                                left: `${Math.min(
                                                    Math.max(
                                                        (
                                                            activeBillingPoint.x /
                                                            billingChartWidth
                                                        ) * 100,
                                                        16
                                                    ),
                                                    84
                                                )}%`,

                                                top: `${Math.min(
                                                    Math.max(
                                                        (
                                                            activeBillingPoint.y /
                                                            billingChartHeight
                                                        ) * 100,
                                                        22
                                                    ),
                                                    78
                                                )}%`
                                            }}
                                        >

                                            <strong>
                                                {activeBillingPoint.period}
                                            </strong>


                                            <div>

                                        <span>
                                            Bill Amount
                                        </span>

                                                <b>
                                                    {formatCurrency(
                                                        activeBillingPoint.amount
                                                    )}
                                                </b>

                                            </div>


                                            <div>

                                        <span>
                                            Consumption
                                        </span>

                                                <b>
                                                    {Number(
                                                        activeBillingPoint.consumption || 0
                                                    ).toFixed(2)} kL
                                                </b>

                                            </div>


                                            <div>

                                        <span>
                                            Paid
                                        </span>

                                                <b>
                                                    {formatCurrency(
                                                        activeBillingPoint.paidAmount
                                                    )}
                                                </b>

                                            </div>


                                            <div>

                                        <span>
                                            Remaining
                                        </span>

                                                <b>
                                                    {formatCurrency(
                                                        activeBillingPoint.remainingAmount
                                                    )}
                                                </b>

                                            </div>

                                        </div>

                                    )}

                                </div>

                            )}

                        </div>

                    </>

                )}

            </section>

        )}

    </div>

)

}

export default ResidentReports

