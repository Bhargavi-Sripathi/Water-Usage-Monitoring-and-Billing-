import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './ResidentUsageHistory.css'
import AIAssistant from './components/AIAssistant/AIAssistant'

function ResidentUsageHistory() {

    const navigate = useNavigate()

    const [readings, setReadings] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const userId = resident?.id

    useEffect(() => {

        if (!resident || !userId) {
            navigate('/signin')
            return
        }

        const token =
            localStorage.getItem('residentToken')

        if (!token) {
            navigate('/signin')
            return
        }

        fetchUsageHistory()

    }, [navigate, userId])

    const fetchUsageHistory = async () => {

        try {

            const token =
                localStorage.getItem('residentToken')

            console.log(
                '========== USAGE HISTORY DEBUG =========='
            )

            console.log(
                'Resident from localStorage:',
                resident
            )

            console.log(
                'Resident ID:',
                userId
            )

            console.log(
                'Resident token exists:',
                !!token
            )

            const url =
                `/api/meter-readings/resident/${userId}`

            console.log(
                'Usage History URL:',
                url
            )

            const response = await fetch(
                url,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            console.log(
                'Usage History status:',
                response.status
            )

            const responseText =
                await response.text()

            console.log(
                'Usage History response:',
                responseText
            )

            if (!response.ok) {

                throw new Error(
                    `Failed to fetch usage history (${response.status})`
                )
            }

            const data =
                JSON.parse(responseText)

            console.log(
                'Usage History parsed data:',
                data
            )

            setReadings(
                Array.isArray(data)
                    ? data
                    : []
            )

            setError('')
            setLoading(false)

        } catch (error) {

            console.error(
                'Usage history error:',
                error
            )

            setError(
                error.message ||
                'Unable to load usage history'
            )

            setLoading(false)
        }
    }

    const totalUsage =
        readings.reduce(
            (total, reading) =>
                total +
                Number(
                    reading.monthlyUsage || 0
                ),
            0
        )

    const latestUsage =
        readings.length > 0
            ? Number(readings[0].monthlyUsage || 0)
            : 0

    return (
        <>



            {/* SUMMARY */}

            <section className="usage-summary-section">

                <div className="section-title">

                    <span>
                        USAGE OVERVIEW
                    </span>

                    <h2>
                        Your consumption summary
                    </h2>

                </div>


                <div className="usage-summary-cards">

                    <div className="history-card">

                        <div className="history-icon">
                            💧
                        </div>

                        <span>
                            Total Usage
                        </span>

                        <strong>
                            {totalUsage.toFixed(2)} KL
                        </strong>

                        <small>
                            Recorded consumption
                        </small>

                    </div>


                    <div className="history-card">

                        <div className="history-icon">
                            ▣
                        </div>

                        <span>
    Latest Monthly Usage
</span>

                        <strong>
                            {latestUsage.toFixed(2)} KL
                        </strong>

                        <small>
                            Most recent recorded consumption
                        </small>

                    </div>


                    <div className="history-card">

                        <div className="history-icon">
                            ◷
                        </div>

                        <span>
                            Total Records
                        </span>

                        <strong>
                            {readings.length}
                        </strong>

                        <small>
                            Meter reading records
                        </small>

                    </div>

                </div>

            </section>


            {/* HOUSEHOLD */}

            <section className="household-section">

                <div className="section-title">

                    <span>
                        HOUSEHOLD INFORMATION
                    </span>

                    <h2>
                        Your household
                    </h2>

                </div>


                <div className="household-cards">

                    <div className="info-card">

                        <span>
                            Flat Number
                        </span>

                        <strong>
                            {resident?.flatNumber || '-'}
                        </strong>

                    </div>


                    <div className="info-card">

                        <span>
                            Meter Number
                        </span>

                        <strong>
                            {resident?.meterNumber || '-'}
                        </strong>

                    </div>


                    <div className="info-card">

                        <span>
                            Account Status
                        </span>

                        <strong className="active-status">
                            {resident?.enabled
                                ? 'Active'
                                : 'Inactive'}
                        </strong>

                    </div>

                </div>

            </section>


            {/* HISTORY */}

            <section className="history-section">

                <div className="section-title">

                    <span>
                        READING HISTORY
                    </span>

                    <h2>
                        Your monthly usage
                    </h2>

                </div>


                {/* LOADING */}

                {loading && (

                    <div className="history-message">
                        Loading usage history...
                    </div>

                )}


                {/* ERROR */}

                {error && !loading && (

                    <div className="history-message error">
                        {error}
                    </div>

                )}


                {/* NO DATA */}

                {!loading &&
                    !error &&
                    readings.length === 0 && (

                        <div className="history-message">

                            No usage history available yet.

                        </div>
                    )}


                {/* TABLE */}

                {!loading &&
                    !error &&
                    readings.length > 0 && (

                        <div className="history-table-card">

                            <div className="history-table-wrapper">

                                <table>

                                    <thead>

                                    <tr>

                                        <th>
                                            DATE
                                        </th>

                                        <th>
                                            METER
                                        </th>

                                        <th>
                                            MONTHLY USAGE
                                        </th>

                                    </tr>

                                    </thead>


                                    <tbody>

                                    {readings.map(
                                        reading => (

                                            <tr
                                                key={
                                                    reading.id
                                                }
                                            >

                                                <td>
                                                    {
                                                        reading.readingDate
                                                    }
                                                </td>

                                                <td>
                                                    {
                                                        reading.meterNumber
                                                    }
                                                </td>

                                                <td className="usage-value">

                                                    +
                                                    {Number(
                                                        reading.monthlyUsage
                                                    ).toFixed(2)}
                                                    {' '}
                                                    kL

                                                </td>

                                            </tr>

                                        )
                                    )}

                                    </tbody>

                                </table>

                            </div>

                        </div>
                    )}

            </section>


            {/* AI ASSISTANT */}

            <AIAssistant />
        </>
    )
}

export default ResidentUsageHistory