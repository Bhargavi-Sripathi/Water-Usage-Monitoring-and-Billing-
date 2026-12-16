import { useState } from 'react'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import AIAssistant from '../components/AIAssistant/AIAssistant.jsx'
import LanguageSelector from '../components/LanguageSelector/LanguageSelector'
import './MainAdmin.css'

function MainAdminLayout() {

    const navigate = useNavigate()
    const location = useLocation()

    const [sidebarOpen, setSidebarOpen] = useState(false)

    const handleLogout = () => {
        localStorage.removeItem('mainAdminToken')
        localStorage.removeItem('mainAdmin')
        navigate('/main-admin/login')
    }

    const isActive = (path) => {
        if (path === '/main-admin') {
            return (
                location.pathname === '/main-admin' ||
                location.pathname === '/main-admin/dashboard'
            )
        }

        return location.pathname.startsWith(path)
    }

    const handleNavigation = (path) => {
        navigate(path)

    }

    return (
        <div
            className={
                sidebarOpen
                    ? 'main-admin-layout sidebar-open'
                    : 'main-admin-layout sidebar-closed'
            }
        >

            {/* ================================
                SIDEBAR
            ================================= */}

            <aside className="main-admin-sidebar">

                <div className="main-admin-brand">

                    <div
                        className="main-admin-brand-logo"
                        translate="no"
                    >
                        W
                    </div>

                    <div className="main-admin-brand-text">
                        <h2>Water Master</h2>
                        <span>Main Admin Portal</span>
                    </div>

                </div>

                <nav className="main-admin-navigation">

                    <button
                        className={
                            isActive('/main-admin')
                                ? 'main-admin-nav-item active'
                                : 'main-admin-nav-item'
                        }
                        onClick={() => handleNavigation('/main-admin')}
                    >
                        <span className="nav-icon">▦</span>
                        <span>Dashboard</span>
                    </button>

                    <button
                        className={
                            isActive('/main-admin/users')
                                ? 'main-admin-nav-item active'
                                : 'main-admin-nav-item'
                        }
                        onClick={() => handleNavigation('/main-admin/users')}
                    >
                        <span className="nav-icon">◉</span>
                        <span>User Management</span>
                    </button>

                    <button
                        className={
                            isActive('/main-admin/reports')
                                ? 'main-admin-nav-item active'
                                : 'main-admin-nav-item'
                        }
                        onClick={() => handleNavigation('/main-admin/reports')}
                    >
                        <span className="nav-icon">▤</span>
                        <span>Reports</span>
                    </button>

                    <button
                        className={
                            isActive('/main-admin/support')
                                ? 'main-admin-nav-item active'
                                : 'main-admin-nav-item'
                        }
                        onClick={() =>
                            handleNavigation('/main-admin/support')
                        }
                    >
                        <span className="nav-icon">?</span>
                        <span>Support / Concerns</span>
                    </button>

                    <button
                        className={
                            isActive('/main-admin/status')
                                ? 'main-admin-nav-item active'
                                : 'main-admin-nav-item'
                        }
                        onClick={() => handleNavigation('/main-admin/status')}
                    >
                        <span className="nav-icon">◌</span>
                        <span>Platform Status</span>
                    </button>

                </nav>

                {/* ================================
                    SIDEBAR BOTTOM
                ================================= */}

                <div className="main-admin-sidebar-bottom">

                    <div className="main-admin-user">

                        <div
                            className="main-admin-user-avatar"
                            translate="no"
                        >
                            MA
                        </div>

                        <div className="main-admin-user-info">
                            <strong>Main Admin</strong>
                            <span>Platform Owner</span>
                        </div>

                    </div>

                    <button
                        className="main-admin-logout"
                        onClick={handleLogout}
                    >
                        <span>↪</span>
                        Logout
                    </button>

                </div>

            </aside>

            {/* ================================
                MAIN AREA
            ================================= */}

            <main className="main-admin-main">

                {/* ================================
                    COMMON HEADER
                ================================= */}

                <header className="main-admin-header">

                    <div className="main-admin-header-left">

                        {/* HAMBURGER BUTTON */}

                        <button
                            className="main-admin-menu-button"
                            onClick={() => setSidebarOpen(!sidebarOpen)}
                            aria-label="Toggle menu"
                        >
                            <span></span>
                            <span></span>
                            <span></span>
                        </button>

                        <div className="main-admin-header-title">
                            <h2>Main Admin</h2>
                        </div>

                    </div>

                    <div className="main-admin-header-right">

                        <div className="main-admin-language-selector">
                            <LanguageSelector pageType="main-admin" />
                        </div>

                        <div className="main-admin-header-profile">

                            <div
                                className="main-admin-header-avatar"
                                translate="no"
                            >
                                MA
                            </div>

                            <div className="main-admin-header-profile-text">
                                <strong>Main Admin</strong>
                                <span>Platform Owner</span>
                            </div>

                        </div>

                    </div>


                </header>

                {/* ================================
                    PAGE CONTENT
                ================================= */}

                <div className="main-admin-page-content">
                    <Outlet />
                </div>

                <AIAssistant />

            </main>

        </div>
    )
}

export default MainAdminLayout