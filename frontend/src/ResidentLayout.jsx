import { useState } from 'react'
import { useLocation, useNavigate, Outlet } from 'react-router-dom'
import LanguageSelector from './components/LanguageSelector/LanguageSelector'
import './ResidentLayout.css'
import ResidentNotificationBadge from './ResidentNotificationBadge'

function ResidentLayout() {

    const navigate = useNavigate()
    const location = useLocation()

    const [sidebarOpen, setSidebarOpen] = useState(false)

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const residentName =
        resident?.fullName || 'Resident'

    const residentInitial =
        residentName
            .charAt(0)
            .toUpperCase()

    /* =========================================================
       LOGOUT
    ========================================================= */

    const handleLogout = () => {

        localStorage.removeItem('resident')
        localStorage.removeItem('residentToken')
        localStorage.removeItem('residentEmail')

        navigate('/signin')
    }


    /* =========================================================
       ACTIVE MENU
    ========================================================= */

    const isActive = (path) => {

        if (path === '/resident') {
            return location.pathname === '/resident'
        }

        return location.pathname.startsWith(path)
    }


    /* =========================================================
       NAVIGATION
    ========================================================= */

    const handleNavigation = (path) => {
        navigate(path)
    }


    /* =========================================================
       PAGE HEADER

       IMPORTANT:
       "Resident Portal" is NOT used here.
       Each page gets its own header.
    ========================================================= */

    const getHeaderDetails = () => {

        const path = location.pathname


        /* DASHBOARD */

        if (path === '/resident') {

            return {
                label: 'WELCOME BACK',
                title: 'Resident Dashboard'
            }
        }


        /* USAGE HISTORY */

        if (
            path === '/resident/usage-history'
        ) {

            return {
                label: 'WATER MONITORING',
                title: 'Usage History'
            }
        }


        /* METER READING */

        if (
            path === '/resident/meter-reading'
        ) {

            return {
                label: 'WATER MONITORING',
                title: 'Meter Reading'
            }
        }


        /* MY BILLS */

        if (
            path === '/resident/bills'
        ) {

            return {
                label: 'BILLING',
                title: 'My Bills'
            }
        }


        /* BILL DETAILS */

        if (
            path.startsWith('/resident/bills/')
        ) {

            return {
                label: 'BILL DETAILS',
                title: 'View detailed information about your water bill'
            }
        }


        /* RECOMMENDATIONS */

        if (
            path === '/resident/recommendations'
        ) {

            return {
                label: 'SMART WATER MANAGEMENT',
                title: 'Recommendations'
            }
        }


        /* NOTIFICATIONS */

        if (
            path === '/resident/notifications'
        ) {

            return {
                label: 'UPDATES',
                title: 'Notifications & Alerts'
            }
        }


        /* PROFILE */

        if (
            path === '/resident/profile'
        ) {

            return {
                label: 'ACCOUNT',
                title: 'Profile'
            }
        }

        /* SUPPORT / CONCERNS */

        if (
            path.startsWith('/resident/support')
        ) {

            return {
                label: 'SUPPORT',
                title: 'Support & Concerns'
            }
        }

        /* REPORTS */


        if (
            path.startsWith('/resident/reports')
        ) {

            return {
                label: 'REPORTS & ANALYTICS',
                title: 'Reports'


            }
        }




        /* DEFAULT */

        return {
            label: 'WELCOME BACK',
            title: 'Resident Dashboard'
        }

    }


    const headerDetails =
        getHeaderDetails()


    return (

        <div
            className={
                `resident-layout ${
                    sidebarOpen
                        ? 'resident-sidebar-open'
                        : 'resident-sidebar-closed'
                }`
            }
        >

            {/* =================================================
                SIDEBAR
            ================================================= */}

            <aside className="resident-sidebar">

                {/* LOGO */}

                <div className="resident-logo">

                    <div
                        className="resident-logo-icon"
                        translate="no"
                    >
                        W
                    </div>

                    <div>

                        <h2>
                            Water Master
                        </h2>

                        <span>
                            Resident Portal
                        </span>

                    </div>

                </div>


                {/* =================================================
                    NAVIGATION
                ================================================= */}

                <nav className="resident-menu">


                    {/* DASHBOARD */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive('/resident')
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation('/resident')
                        }
                    >

                        <span>
                            ⌂
                        </span>

                        Dashboard

                    </button>


                    {/* USAGE HISTORY */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive(
                                    '/resident/usage-history'
                                )
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation(
                                '/resident/usage-history'
                            )
                        }
                    >

                        <span>
                            ◷
                        </span>

                        Usage History

                    </button>


                    {/* MY BILLS */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive(
                                    '/resident/bills'
                                )
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation(
                                '/resident/bills'
                            )
                        }
                    >

                        <span>
                            ₹
                        </span>

                        My Bills

                    </button>


                    {/* RECOMMENDATIONS */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive(
                                    '/resident/recommendations'
                                )
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation(
                                '/resident/recommendations'
                            )
                        }
                    >

                        <span>
                            ✦
                        </span>

                        Recommendations

                    </button>


                    {/* REPORTS */}

                    <button
                        className="resident-menu-item"
                        onClick={() =>
                            navigate('/resident/reports')
                        }
                    >

    <span>
        ◒
    </span>

                        Reports

                    </button>


                    {/* SUPPORT / CONCERNS */}

                    <button
                        className={`resident-menu-item ${
                            location.pathname.startsWith('/resident/support')
                                ? 'active'
                                : ''
                        }`}
                        onClick={() =>
                            navigate('/resident/support')
                        }
                    >
                        <span>?</span>
                        Support / Concerns
                    </button>


                    {/* NOTIFICATIONS */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive(
                                    '/resident/notifications'
                                )
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation(
                                '/resident/notifications'
                            )
                        }
                    >

                    <span>
    ♢
</span>

                        <span className="resident-notification-text">
    Notifications
</span>

                        <ResidentNotificationBadge />

                    </button>
                    {/* PROFILE */}

                    <button
                        className={
                            `resident-menu-item ${
                                isActive(
                                    '/resident/profile'
                                )
                                    ? 'active'
                                    : ''
                            }`
                        }
                        onClick={() =>
                            handleNavigation(
                                '/resident/profile'
                            )
                        }
                    >

                        <span>
                            ♙
                        </span>

                        Profile

                    </button>

                </nav>


                {/* =================================================
                    LOGOUT
                ================================================= */}

                <button
                    className="resident-logout"
                    onClick={handleLogout}
                >

                    <span>
                        ↪
                    </span>

                    Logout

                </button>

            </aside>


            {/* =================================================
                MAIN
            ================================================= */}

            <main className="resident-main">


                {/* =================================================
                    COMMON HEADER

                    ONLY PAGE NAME CHANGES.
                    "Resident Portal" IS NOT HERE.
                ================================================= */}

                <header className="resident-header">

                    <div className="resident-header-left">


                        {/* HAMBURGER */}

                        <button
                            className="resident-menu-toggle"
                            onClick={() =>
                                setSidebarOpen(
                                    prev => !prev
                                )
                            }
                            aria-label="Toggle menu"
                            title="Menu"
                        >

                            <span></span>
                            <span></span>
                            <span></span>

                        </button>


                        {/* PAGE TITLE */}

                        <div>

                            <p className="resident-welcome">
                                {headerDetails.label}
                            </p>

                            <h1>
                                {headerDetails.title}
                            </h1>

                        </div>

                    </div>


                    {/* =================================================
                        RESIDENT PROFILE
                    ================================================= */}

                    <div className="resident-header-right">
                        <LanguageSelector />
                        <div
                            className="resident-profile"
                            onClick={() => navigate('/resident/profile')}
                            role="button"
                            tabIndex={0}
                            title="Profile"
                        >

                            <div
                                className="resident-avatar"
                                translate="no"
                            >
                                {residentInitial}
                            </div>

                            <div>

                                <strong>
                                    {residentName}
                                </strong>

                                <span>
            Resident
        </span>

                            </div>

                        </div>

                    </div>

                </header>


                {/* =================================================
                    PAGE CONTENT
                ================================================= */}

                <div className="resident-page-content">

                    <Outlet />

                </div>

            </main>

        </div>
    )
}

export default ResidentLayout