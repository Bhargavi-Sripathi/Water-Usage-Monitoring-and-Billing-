import { useNavigate, useLocation } from 'react-router-dom'

function AdminSidebar() {

    const navigate = useNavigate()
    const location = useLocation()


    // =====================================================
    // LOGOUT
    // =====================================================

    const handleLogout = () => {

        localStorage.removeItem('adminName')
        localStorage.removeItem('adminEmail')
        localStorage.removeItem('communityName')
        localStorage.removeItem('admin')

        navigate('/signin')
    }


    // =====================================================
    // CHECK ACTIVE MENU
    // =====================================================

    const isActive = (path) => {

        return location.pathname === path
    }


    return (

        <aside className="admin-sidebar">


            {/* =================================================
                LOGO
            ================================================= */}

            <div className="admin-logo">

                <div className="admin-logo-icon"
                     translate="no">
                    W
                </div>


                <div>

                    <h2>
                        Water Master
                    </h2>

                    <span>
                        Community Portal
                    </span>

                </div>

            </div>


            {/* =================================================
                MENU
            ================================================= */}

            <nav className="admin-menu">


                {/* =================================================
                    DASHBOARD
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin')
                    }
                >

                    <span>
                        ⌂
                    </span>

                    Dashboard

                </button>


                {/* =================================================
                    HOUSEHOLDS DIRECTORY
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/residents')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/residents')
                    }
                >

                    <span>
                        ♙
                    </span>

                    Households Directory

                </button>


                {/* =================================================
                    METER READINGS
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/meter-readings')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/meter-readings')
                    }
                >

                    <span>
                        ◷
                    </span>

                    Meter Readings

                </button>


                {/* =================================================
                    BILLING
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/billing')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/billing')
                    }
                >

                    <span>
                        ₹
                    </span>

                    Billing Management

                </button>


                {/* =================================================
                    BULK PURCHASES
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/bulk-purchases')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/bulk-purchases')
                    }
                >

                    <span>
                        ▤
                    </span>

                    Bulk Purchases

                </button>


                {/* =================================================
                    REPORTS
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/reports')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/reports')
                    }
                >

                    <span>
                        ◒
                    </span>

                    Reports

                </button>


                {/* =================================================
                    WATER LEAKAGE
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/water-leakage')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/water-leakage')
                    }
                >

                    <span>
                        ♢
                    </span>

                    Water Leakage

                </button>


                {/* =================================================
                    SUPPORT
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/support')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/support')
                    }
                >

                    <span>
                        ?
                    </span>

                    Support / Concerns

                </button>


                {/* =================================================
                    TARIFF PLANS
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/tariff-plans')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/tariff-plans')
                    }
                >

                    <span>
                        ☷
                    </span>

                    Tariff Plans

                </button>


                {/* =================================================
                    ANNOUNCEMENTS
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/announcements')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/announcements')
                    }
                >

                    <span>
                        ⌁
                    </span>

                    Announcements

                </button>


                {/* =================================================
                    PROFILE
                ================================================= */}

                <button
                    className={`menu-item ${
                        isActive('/admin/profile')
                            ? 'active'
                            : ''
                    }`}
                    onClick={() =>
                        navigate('/admin/profile')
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
                className="logout-btn"
                onClick={handleLogout}
            >

                <span>
                    ↪
                </span>

                Logout

            </button>


        </aside>
    )
}

export default AdminSidebar