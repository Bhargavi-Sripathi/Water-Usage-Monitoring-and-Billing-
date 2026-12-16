import { useLocation, useNavigate } from 'react-router-dom'

function AdminHeader({ sidebarOpen, onMenuClick }) {

    const location = useLocation()
    const navigate = useNavigate()

    const adminName =
        localStorage.getItem('adminName') || 'Community Admin'

    const communityName =
        localStorage.getItem('communityName') || 'Water Master'

    const getInitial = (name) => {
        if (!name) return 'A'
        return name.charAt(0).toUpperCase()
    }

    const getHeaderDetails = () => {

        const path = location.pathname

        if (path === '/admin') {
            return {
                label: 'WELCOME BACK',
                title: communityName,
                description: 'Community Admin'
            }
        }

        if (path === '/admin/residents') {
            return {
                label: 'COMMUNITY MANAGEMENT',
                title: 'Households Directory',
                description:
                    'Add, update, and manage the residents living in your community.'
            }
        }

        if (path === '/admin/residents/add') {
            return {
                label: 'RESIDENT MANAGEMENT',
                title: 'Add Resident',
                description:
                    'Add a new resident to your community.'
            }
        }

        if (path === '/admin/meter-readings') {
            return {
                label: 'WATER MANAGEMENT',
                title: 'Meter Readings',
                description:
                    'Monitor and manage household water meter readings.'
            }
        }

        if (path === '/admin/billing') {
            return {
                label: 'BILLING MANAGEMENT',
                title: 'Billing Management',
                description:
                    'Generate and manage community water bills.'
            }
        }

        if (path === '/admin/bulk-purchases') {
            return {
                label: 'WATER MANAGEMENT',
                title: 'Bulk Purchases',
                description:
                    'Manage bulk water purchases for your community.'
            }
        }

        if (path === '/admin/tariff-plans') {
            return {
                label: 'TARIFF PLANS',
                title: 'Tariff Plans',
                description:
                    'Configure water tariff plans and pricing tiers for your community'
            }
        }

        if (path === '/admin/reports') {
            return {
                label: 'COMMUNITY ANALYTICS',
                title: 'Reports',
                description:
                    'Analyze water consumption,\n' +
                    '                        billing performance, household\n' +
                    '                        usage and community water balance.'
            }
        }

        if (path === '/admin/water-leakage') {
            return {
                label: 'WATER MONITORING',
                title: 'Water Leakage',
                description:
                    'Monitor and manage reported water leakage issues in the community.'
            }
        }

        if (path === '/admin/support') {
            return {
                label: 'COMMUNITY SUPPORT',
                title: 'Support / Concerns',
                description:
                    'Manage resident support requests and raise a ticket to Main Admin for application-related issues.  '
            }
        }

        if (path === '/admin/announcements') {
            return {
                label: 'COMMUNITY MANAGEMENT',
                title: 'Announcements',
                description:
                    'Manage community announcements.'
            }
        }

        if (path === '/admin/profile') {
            return {
                label: 'ACCOUNT',
                title: 'Profile',
                description:
                    'View and manage your community admin profile.'
            }
        }

        return {
            label: 'COMMUNITY PORTAL',
            title: 'Water Master',
            description: 'Smart Community Water Management'
        }
    }

    const header = getHeaderDetails()

    return (

        <header className="admin-common-header">

            {/* =================================================
                LEFT SIDE
            ================================================= */}

            <div className="admin-header-left">

                {/* MENU BUTTON */}

                <button
                    className="admin-menu-toggle"
                    onClick={onMenuClick}
                    aria-label="Toggle menu"
                    title="Menu"
                >
                    <span></span>
                    <span></span>
                    <span></span>
                </button>


                {/* BACK BUTTON */}

                {location.pathname === '/admin/residents/add' && (

                    <button
                        className="admin-header-back-btn"
                        onClick={() => navigate('/admin/residents')}
                    >
                        ← Back
                    </button>

                )}


                {/* HEADER TEXT */}

                <div>

                    <p className="admin-header-label">
                        {header.label}
                    </p>

                    <h1>
                        {header.title}
                    </h1>

                    <p className="admin-header-description">
                        {header.description}
                    </p>

                </div>

            </div>


            {/* =================================================
                PROFILE
            ================================================= */}

            <div
                className="admin-header-profile"
                onClick={() => navigate('/admin/profile')}
                role="button"
                tabIndex={0}
                title="Profile"
            >

                <div
                    className="admin-header-avatar"
                    translate="no"
                >
                    {getInitial(adminName)}
                </div>

                <div className="admin-header-profile-info">

                    <strong>
                        {adminName}
                    </strong>

                    <span>
            Community Admin
        </span>

                </div>

            </div>

        </header>
    )
}

export default AdminHeader