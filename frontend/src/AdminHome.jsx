import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './AdminHome.css'
import AdminSidebar from './AdminSidebar'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx";

function AdminHome({ embedded = false }) {

    const navigate = useNavigate()

    const [admin, setAdmin] = useState(null)
    const [loading, setLoading] = useState(true)

    const [totalResidents, setTotalResidents] = useState(0)
    const [totalHouseholds, setTotalHouseholds] = useState(0)
    const [waterUsage, setWaterUsage] = useState(0)


    // =====================================================
    // LOAD LOGGED-IN ADMIN + DASHBOARD DATA
    // =====================================================

    useEffect(() => {

        const adminData =
            localStorage.getItem('admin')


        // =================================================
        // CHECK ADMIN SESSION
        // =================================================

        if (!adminData) {

            alert(
                'Admin session not found. Please login again.'
            )

            navigate('/signin')

            return
        }


        try {

            const loggedInAdmin =
                JSON.parse(adminData)


            console.log(
                '===================================='
            )

            console.log(
                'LOGGED-IN ADMIN:',
                loggedInAdmin
            )

            console.log(
                '===================================='
            )


            // =================================================
            // SAVE ADMIN INFORMATION
            // =================================================

            setAdmin(loggedInAdmin)

            const adminToken =
                localStorage.getItem('adminToken')

            if (!adminToken) {

                alert(
                    'Admin authentication token not found. Please login again.'
                )

                localStorage.removeItem('admin')
                localStorage.removeItem('adminToken')

                navigate('/signin')

                return
            }

            // =================================================
            // GET ADMIN EMAIL
            // =================================================



            // =================================================
            // FETCH RESIDENTS
            // =================================================



            fetch(
                '/api/auth/residents',
                {
                    headers: {
                        'Authorization': `Bearer ${adminToken}`
                    }
                }
            )
                .then((response) => {

                    if (!response.ok) {

                        return response.text()
                            .then((message) => {

                                throw new Error(
                                    message ||
                                    'Failed to fetch residents'
                                )

                            })

                    }

                    return response.json()

                })
                .then((data) => {

                    console.log(
                        'DASHBOARD RESIDENTS:',
                        data
                    )


                    const residentList =
                        Array.isArray(data)
                            ? data
                            : []


                    // =================================================
                    // TOTAL RESIDENTS
                    // =================================================

                    setTotalResidents(
                        residentList.length
                    )


                    // =================================================
                    // TOTAL HOUSEHOLDS
                    // =================================================

                    const uniqueFlats =
                        new Set(
                            residentList
                                .map(
                                    resident =>
                                        resident.flatNumber
                                )
                                .filter(Boolean)
                        )


                    setTotalHouseholds(
                        uniqueFlats.size
                    )


                    setLoading(false)

                })
                .catch((error) => {

                    console.error(
                        'Dashboard residents fetch error:',
                        error
                    )

                    setTotalResidents(0)
                    setTotalHouseholds(0)
                    setLoading(false)

                })


            // =================================================
            // FETCH METER READINGS
            // =================================================

            const communityId =
                loggedInAdmin?.community?.id


            if (!communityId) {

                console.error(
                    'Community ID not found for logged-in admin'
                )

                setWaterUsage(0)

            } else {

                fetch(
                    `/api/meter-readings?communityId=${communityId}`,
                    {
                        headers: {
                            'Authorization': `Bearer ${adminToken}`
                        }
                    }
                )
                    .then((response) => {

                        if (!response.ok) {

                            return response.text()
                                .then((message) => {

                                    throw new Error(
                                        message ||
                                        'Failed to fetch meter readings'
                                    )

                                })

                        }

                        return response.json()

                    })
                    .then((data) => {

                        console.log(
                            'DASHBOARD COMMUNITY METER READINGS:',
                            data
                        )


                        const readings =
                            Array.isArray(data)
                                ? data
                                : []


                        // =================================================
                        // CALCULATE TOTAL WATER USAGE
                        // =================================================

                        const totalUsage =
                            readings.reduce(
                                (total, reading) =>
                                    total +
                                    Number(
                                        reading.monthlyUsage || 0
                                    ),
                                0
                            )


                        setWaterUsage(
                            totalUsage
                        )

                    })
                    .catch((error) => {

                        console.error(
                            'Dashboard meter readings error:',
                            error
                        )

                        setWaterUsage(0)

                    })

            }

        } catch (error) {

            console.error(
                'Admin data parsing error:',
                error
            )


            alert(
                'Invalid admin session. Please login again.'
            )


            localStorage.removeItem('admin')

            navigate('/signin')

        }

    }, [navigate])


    // =====================================================
    // LOGOUT
    // =====================================================

    const handleLogout = () => {

        localStorage.removeItem('adminName')
        localStorage.removeItem('adminEmail')
        localStorage.removeItem('communityName')
        localStorage.removeItem('admin')
        localStorage.removeItem('adminToken')

        navigate('/signin')

    }


    // =====================================================
    // GET ADMIN NAME
    // =====================================================

    const adminName =
        admin?.fullName ||
        'Community Admin'


    // =====================================================
    // GET COMMUNITY NAME
    // =====================================================

    const communityName =
        admin?.community?.communityName ||
        'My Community'


    // =====================================================
    // GET INITIAL
    // =====================================================

    const getInitial = (name) => {

        if (!name) {
            return 'A'
        }

        return name
            .charAt(0)
            .toUpperCase()

    }


    // =====================================================
    // DASHBOARD CONTENT
    // =====================================================

    const dashboardContent = (

        <>




            {/* =================================================
                INTRO
            ================================================= */}

            <section className="admin-intro">

                <div>

                    <span className="intro-label">
                        COMMUNITY OVERVIEW
                    </span>


                    <h2>

                        Manage your community

                        <br />

                        <span>
                            with confidence.
                        </span>

                    </h2>


                    <p>

                        Keep track of residents and manage
                        your apartment community from one
                        simple place.

                    </p>

                </div>


                <div className="water-drop">
                    💧
                </div>

            </section>


            {/* =================================================
                STATS
            ================================================= */}

            <section className="admin-stats">


                {/* TOTAL RESIDENTS */}

                <div className="stat-card">

                    <div className="stat-icon">
                        ♙
                    </div>


                    <span>
                        Total Residents
                    </span>


                    <strong>

                        {loading
                            ? '...'
                            : totalResidents}

                    </strong>

                </div>


                {/* HOUSEHOLDS */}

                <div className="stat-card">

                    <div className="stat-icon">
                        ⌂
                    </div>


                    <span>
                        Households
                    </span>


                    <strong>

                        {loading
                            ? '...'
                            : totalHouseholds}

                    </strong>

                </div>


                {/* WATER USAGE */}

                <div className="stat-card">

                    <div className="stat-icon">
                        💧
                    </div>


                    <span>
                        Water Usage
                    </span>


                    <strong>

                        {waterUsage.toFixed(2)}
                        {' '}
                        KL

                    </strong>

                </div>


            </section>


            {/* =================================================
                QUICK ACTIONS
            ================================================= */}

            <section className="quick-section">

                <div className="section-heading">

                    <div>

                        <span>
                            QUICK ACTIONS
                        </span>


                        <h2>
                            What would you like to do?
                        </h2>

                    </div>

                </div>


                <div className="quick-cards">


                    {/* RESIDENTS */}

                    <div
                        className="quick-card"
                        onClick={() =>
                            navigate(
                                '/admin/residents'
                            )
                        }
                    >

                        <div className="quick-icon">
                            +
                        </div>


                        <h3>
                            Add Residents
                        </h3>


                        <p>

                            Add residents to your
                            community and manage
                            their household information.

                        </p>


                        <span className="card-link">
                            Manage Residents →
                        </span>

                    </div>


                    {/* WATER MONITORING */}

                    <div
                        className="quick-card"
                        onClick={() =>
                            navigate(
                                '/admin/meter-readings'
                            )
                        }
                    >

                        <div className="quick-icon">
                            💧
                        </div>


                        <h3>
                            Water Monitoring
                        </h3>


                        <p>

                            Monitor household water
                            usage and meter readings.

                        </p>


                        <span className="card-link">
                            View Meter Readings →
                        </span>

                    </div>


                    {/* BILLING */}

                    <div
                        className="quick-card"
                        onClick={() =>
                            navigate(
                                '/admin/billing'
                            )
                        }
                    >

                        <div className="quick-icon">
                            ₹
                        </div>


                        <h3>
                            Billing
                        </h3>


                        <p>

                            View water bills and monitor
                            payment status.

                        </p>


                        <span className="card-link">
                            Manage Billing →
                        </span>

                    </div>


                </div>

            </section>

        </>

    )


    // =====================================================
    // EMBEDDED MODE
    // =====================================================

    if (embedded) {

        return (

            <div className="admin-home-embedded">

                {dashboardContent}

            </div>

        )

    }


    // =====================================================
    // STANDALONE MODE
    // =====================================================
    return (

        <div className={`admin-page ${embedded ? 'embedded-admin-page' : ''}`}>

            {!embedded && <AdminSidebar />}

            <main className="admin-main">


                {dashboardContent}

            </main>
            <AIAssistant />
        </div>

    )
}

export default AdminHome