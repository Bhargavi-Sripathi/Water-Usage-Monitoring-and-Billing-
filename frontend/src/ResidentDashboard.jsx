import './ResidentDashboard.css'

function ResidentDashboard() {

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const residentName =
        resident?.fullName || 'Resident'

    const communityName =
        resident?.community?.communityName ||
        'Green Valley Apartments'

    const flatNumber =
        resident?.flatNumber || '-'

    const meterNumber =
        resident?.meterNumber || '-'

    const accountStatus =
        resident?.enabled === false
            ? 'Inactive'
            : 'Active'


    return (

        <div className="resident-dashboard">


            {/* =====================================================
                COMMUNITY BANNER
            ===================================================== */}

            <section className="community-banner">

                <div className="community-banner-content">

                    <span className="banner-label">
                        YOUR COMMUNITY
                    </span>

                    <h2>
                        {communityName}
                    </h2>

                    <p>
                        Monitor your household water usage,
                        meter readings and bills from one place.
                    </p>

                </div>


                <div className="banner-drop">
                    💧
                </div>

            </section>



            {/* =====================================================
                HOUSEHOLD INFORMATION
            ===================================================== */}

            <section className="dashboard-section household-section">

                <div className="section-title">

                    <span>
                        HOUSEHOLD INFORMATION
                    </span>

                    <h2>
                        Your household
                    </h2>

                </div>


                <div className="household-cards">


                    {/* FLAT NUMBER */}

                    <div className="info-card">

                        <span>
                            Flat Number
                        </span>

                        <strong>
                            {flatNumber}
                        </strong>

                    </div>


                    {/* METER NUMBER */}

                    <div className="info-card">

                        <span>
                            Meter Number
                        </span>

                        <strong>
                            {meterNumber}
                        </strong>

                    </div>


                    {/* ACCOUNT STATUS */}

                    <div className="info-card">

                        <span>
                            Account Status
                        </span>

                        <strong
                            className={
                                accountStatus === 'Active'
                                    ? 'active-status'
                                    : 'inactive-status'
                            }
                        >
                            {accountStatus}
                        </strong>

                    </div>

                </div>

            </section>



            {/* =====================================================
                WATER MONITORING
            ===================================================== */}

            <section className="dashboard-section usage-section">

                <div className="section-title">

                    <span>
                        WATER MONITORING
                    </span>

                    <h2>
                        Your water usage
                    </h2>

                </div>


                <div className="usage-cards">


                    {/* THIS MONTH */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            💧
                        </div>

                        <div className="usage-card-content">

                            <span>
                                This Month
                            </span>

                            <strong>
                                4.8 KL
                            </strong>

                            <small>
                                Current consumption
                            </small>

                        </div>

                    </div>


                    {/* LATEST METER READING */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            ▣
                        </div>

                        <div className="usage-card-content">

                            <span>
                                Latest Meter Reading
                            </span>

                            <strong>
                                1284
                            </strong>

                            <small>
                                Current reading
                            </small>

                        </div>

                    </div>


                    {/* CURRENT BILL */}

                    <div className="usage-card">

                        <div className="usage-icon">
                            ₹
                        </div>

                        <div className="usage-card-content">

                            <span>
                                Current Bill
                            </span>

                            <strong>
                                ₹486
                            </strong>

                            <small>
                                Payment pending
                            </small>

                        </div>

                    </div>

                </div>

            </section>



            {/* =====================================================
                RECENT ACTIVITY
            ===================================================== */}

            <section className="dashboard-section activity-section">

                <div className="section-title">

                    <span>
                        RECENT ACTIVITY
                    </span>

                    <h2>
                        Latest updates
                    </h2>

                </div>


                <div className="activity-card">


                    {/* METER READING */}

                    <div className="activity-item">

                        <div className="activity-icon">
                            ▣
                        </div>


                        <div className="activity-details">

                            <strong>
                                Meter reading updated
                            </strong>

                            <span>
                                Latest reading: 1284
                            </span>

                        </div>


                        <small>
                            Recently
                        </small>

                    </div>



                    {/* WATER BILL */}

                    <div className="activity-item">

                        <div className="activity-icon">
                            ₹
                        </div>


                        <div className="activity-details">

                            <strong>
                                Water bill generated
                            </strong>

                            <span>
                                Current bill: ₹486
                            </span>

                        </div>


                        <small>
                            This month
                        </small>

                    </div>

                </div>

            </section>


        </div>
    )
}

export default ResidentDashboard