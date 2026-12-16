
import {
    BrowserRouter,
    Routes,
    Route,
    useNavigate,
    useLocation
} from 'react-router-dom'

import './App.css'

import SignIn from './SignIn'
import AdminRegister from './AdminRegister'
import AdminLayout from './AdminLayout'
import MainAdminLogin from './main-admin/MainAdminLogin'
import MainAdminDashboard from './main-admin/MainAdminDashboard'
import MainAdminUserManagement from './main-admin/MainAdminUserManagement'
import MainAdminLayout from './main-admin/MainAdminLayout'
import MainAdminPlatformStatus from './main-admin/MainAdminPlatformStatus'
import MainAdminSupport from './main-admin/MainAdminSupport.jsx'
import MainAdminReports from './main-admin/MainAdminReports'
import ResidentHome from './ResidentHome'
import ResidentLayout from './ResidentLayout'
import ResidentSignIn from './ResidentSignIn'
import ResidentUsageHistory from './ResidentUsageHistory'
import ResidentSetPassword from './ResidentSetPassword'
import ResidentSupport from './ResidentSupport'
import ResidentReports from "./ResidentReports";
import ResidentProfile from './ResidentProfile'
import ResidentMyBills from './ResidentMyBills'
import ResidentBillDetails from './ResidentBillDetails'
import ResidentNotifications from './ResidentNotifications'
import Recommendations from './Recommendations'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx";
import LanguageSelector from './components/LanguageSelector/LanguageSelector'
import ForgotPassword from './ForgotPassword'
import ResetPassword from './ResetPassword'

// =====================================================
// LANDING PAGE
// =====================================================

function LandingPage() {

    const navigate = useNavigate()

    return (

        <div className="app">

            {/* =================================================
                NAVBAR
            ================================================= */}

            <header className="navbar">

                <div className="logo">

                    <div
                        className="logo-mark notranslate"
                        translate="no"
                    >
                        W
                    </div>

                    <div>

                        <span className="logo-name">
                            Water Master
                        </span>

                        <small>
                            Smart Community Water Management
                        </small>

                    </div>

                </div>


                <nav className="nav-links">

                    <a href="#overview">
                        Overview
                    </a>

                    <a href="#features">
                        Features
                    </a>

                    <a href="#how-it-works">
                        How It Works
                    </a>

                </nav>


                <div className="nav-actions">

                    <button
                        className="login-link"
                        onClick={() =>
                            navigate('/signin')
                        }
                    >
                        Sign In
                    </button>


                    <button
                        className="start-btn"
                        onClick={() =>
                            navigate('/register/admin')
                        }
                    >
                        Get Started
                    </button>

                </div>

            </header>


            {/* =================================================
                HERO
            ================================================= */}

            <section
                className="hero"
                id="overview"
            >

                <div className="hero-left">

                    <div className="eyebrow">

                        <span className="pulse-dot"></span>

                        SMART WATER MANAGEMENT

                    </div>


                    <h1>

                        Every drop
                        <br />

                        <span>
                            counts.
                        </span>

                        <br />

                        Every household
                        <br />

                        <strong>
                            matters.
                        </strong>

                    </h1>


                    <p>
                        Water Master helps apartment communities monitor
                        household water usage, manage meter readings, and
                        keep track of water bills — all in one simple platform.
                    </p>


                    <div className="hero-actions">

                        <button
                            className="primary-action"
                            onClick={() =>
                                navigate('/register/admin')
                            }
                        >
                            Get Started <span>→</span>
                        </button>


                        <button
                            className="outline-action"
                            onClick={() =>
                                navigate('/signin')
                            }
                        >
                            Sign In
                        </button>

                    </div>


                    <div className="hero-note">

                        <span>
                            ✓
                        </span>

                        Built for apartment communities

                    </div>

                </div>


                {/* =================================================
                    HERO RIGHT
                ================================================= */}

                <div className="hero-right">

                    <div className="circle circle-one"></div>

                    <div className="circle circle-two"></div>


                    <div className="dashboard-card">

                        <div className="card-top">

                            <div>

                                <span className="card-label">
                                    COMMUNITY OVERVIEW
                                </span>

                                <h3>
                                    Water Monitor
                                </h3>

                            </div>

                            <div className="drop-icon">
                                ⌄
                            </div>

                        </div>


                        <div className="usage-summary">

                            <div>

                                <span>
                                    Total usage
                                </span>

                                <strong>
                                    186.4 KL
                                </strong>

                            </div>


                            <div className="usage-status">

                                <span className="status-dot"></span>

                                This month

                            </div>

                        </div>


                        <div className="usage-chart">

                            <div className="chart-line"></div>


                            <div className="chart-bars">

                                <i className="b1"></i>
                                <i className="b2"></i>
                                <i className="b3"></i>
                                <i className="b4"></i>
                                <i className="b5"></i>
                                <i className="b6"></i>
                                <i className="b7"></i>

                            </div>


                            <div className="chart-days">

                                <span>Mon</span>
                                <span>Tue</span>
                                <span>Wed</span>
                                <span>Thu</span>
                                <span>Fri</span>
                                <span>Sat</span>
                                <span>Sun</span>

                            </div>

                        </div>


                        <div className="mini-stats">

                            <div className="mini-card">

                                <div className="mini-icon">
                                    ⌂
                                </div>

                                <div>

                                    <span>
                                        Households
                                    </span>

                                    <strong>
                                        48
                                    </strong>

                                </div>

                            </div>


                            <div className="mini-card">

                                <div className="mini-icon">
                                    ₹
                                </div>

                                <div>

                                    <span>
                                        Paid Bills
                                    </span>

                                    <strong>
                                        42
                                    </strong>

                                </div>

                            </div>

                        </div>

                    </div>


                    <div className="floating-card">

                        <div className="floating-icon">
                            ✓
                        </div>

                        <div>

                            <strong>
                                Bill payment
                            </strong>

                            <span>
                                42 households paid
                            </span>

                        </div>

                    </div>

                </div>

            </section>


            {/* =================================================
                FEATURES INTRO
            ================================================= */}

            <section
                className="feature-intro"
                id="features"
            >

                <span>
                    ONE PLATFORM
                </span>

                <h2>

                    Water management made
                    <br />

                    <strong>
                        simple and transparent.
                    </strong>

                </h2>

                <p>
                    From individual household usage to community-wide billing,
                    Water Master keeps everything organized.
                </p>

            </section>


            {/* =================================================
                FEATURES
            ================================================= */}

            <section className="features">

                <div className="feature-card">

                    <div className="feature-number">
                        01
                    </div>

                    <div className="feature-icon">
                        💧
                    </div>

                    <h3>
                        Track Water Usage
                    </h3>

                    <p>
                        Monitor how much water each household consumes and
                        understand community-wide usage.
                    </p>

                </div>


                <div className="feature-card featured">

                    <div className="feature-number">
                        02
                    </div>

                    <div className="feature-icon">
                        ▣
                    </div>

                    <h3>
                        Manage Meter Readings
                    </h3>

                    <p>
                        Keep household meter readings organized and easily
                        accessible whenever they are needed.
                    </p>

                </div>


                <div className="feature-card">

                    <div className="feature-number">
                        03
                    </div>

                    <div className="feature-icon">
                        ₹
                    </div>

                    <h3>
                        Monitor Water Bills
                    </h3>

                    <p>
                        View generated bills and payment status so the
                        community admin always knows what is paid or pending.
                    </p>

                </div>

            </section>


            {/* =================================================
                HOW IT WORKS
            ================================================= */}

            <section
                className="how-section"
                id="how-it-works"
            >

                <div>

                    <span className="section-label">
                        HOW IT WORKS
                    </span>

                    <h2>

                        One community.
                        <br />

                        <span>
                            Two simple experiences.
                        </span>

                    </h2>

                </div>


                <div className="user-flow">

                    <div className="flow-card">

                        <div className="flow-icon admin-icon"
                             translate="no">
                            A
                        </div>

                        <h3>
                            Community Admin
                        </h3>

                        <p>
                            Manage residents, monitor household water usage,
                            meter readings and billing information.
                        </p>

                    </div>


                    <div className="flow-card">

                        <div className="flow-icon resident-icon"
                             translate="no">
                            R
                        </div>

                        <h3>
                            Resident
                        </h3>

                        <p>
                            View your own water usage, meter reading and bill
                            information from your personal dashboard.
                        </p>

                    </div>

                </div>

            </section>


            {/* =================================================
                FOOTER
            ================================================= */}

            <footer>

                <div className="footer-logo">

                    <div
                        className="logo-mark notranslate"
                        translate="no"
                    >
                        W
                    </div>

                    <span>
                        Water Master
                    </span>

                </div>

                <p>
                    Smart water management for better communities.
                </p>

                <span className="copyright">
                    © 2026 Water Master
                </span>

            </footer>
            <AIAssistant />

        </div>
    )
}



function AppContent() {

    const location = useLocation()

    const isResidentPage =
        location.pathname === '/resident' ||
        location.pathname.startsWith('/resident/profile') ||
        location.pathname.startsWith('/resident/bills') ||
        location.pathname.startsWith('/resident/notifications') ||
        location.pathname.startsWith('/resident/usage-history') ||
        location.pathname.startsWith('/resident/recommendations') ||
        location.pathname.startsWith('/resident/set-password')
    location.pathname.startsWith('/resident/support')

    const isAdminPage =
        location.pathname === '/admin' ||
        location.pathname.startsWith('/admin/')


    const isLandingPage =
        location.pathname === '/'
    return (
        <>
            <Routes>

                {/* =================================================
                    LANDING
                ================================================= */}

                <Route
                    path="/"
                    element={<LandingPage />}
                />


                {/* =================================================
                    ADMIN AUTHENTICATION
                ================================================= */}

                <Route
                    path="/register/admin"
                    element={<AdminRegister />}
                />

                <Route
                    path="/signin"
                    element={<SignIn />}
                />

                <Route
                    path="/forgot-password"
                    element={<ForgotPassword />}
                />

                <Route
                    path="/reset-password"
                    element={<ResetPassword />}
                />


                {/* =================================================
                    ADMIN
                ================================================= */}

                <Route
                    path="/admin/*"
                    element={<AdminLayout />}
                />


                {/* =================================================
                    RESIDENT
                ================================================= */}

                <Route
                    path="/resident/signin"
                    element={<ResidentSignIn />}
                />

                <Route
                    path="/resident"
                    element={<ResidentLayout />}
                >
                    <Route
                        index
                        element={<ResidentHome />}
                    />

                    <Route
                        path="profile"
                        element={<ResidentProfile />}
                    />

                    <Route
                        path="bills"
                        element={<ResidentMyBills />}
                    />

                    <Route
                        path="bills/:invoiceId"
                        element={<ResidentBillDetails />}
                    />

                    <Route
                        path="recommendations"
                        element={<Recommendations />}
                    />

                    <Route
                        path="notifications"
                        element={<ResidentNotifications />}
                    />

                    <Route
                        path="usage-history"
                        element={<ResidentUsageHistory />}
                    />

                    <Route
                        path="support"
                        element={<ResidentSupport />}
                    />

                    <Route path="reports" element={<ResidentReports />} />

                    <Route
                        path="set-password"
                        element={<ResidentSetPassword />}
                    />
                </Route>


                <Route
                    path="/main-admin/login"
                    element={<MainAdminLogin />}
                />

                <Route
                    path="/main-admin"
                    element={<MainAdminLayout />}
                >
                    <Route
                        index
                        element={<MainAdminDashboard />}
                    />

                    <Route
                        path="users"
                        element={<MainAdminUserManagement />}
                    />


                    <Route
                        path="support"
                        element={<MainAdminSupport />}
                    />

                    <Route
                        path="status"
                        element={<MainAdminPlatformStatus />}
                    />
                    <Route
                        path="reports"
                        element={<MainAdminReports />}
                    />
                </Route>


            </Routes>



            {/* =================================================
                COMMON RESIDENT LANGUAGE SELECTOR
            ================================================= */}


            {isResidentPage && (
                <LanguageSelector pageType="resident" />
            )}

            {isAdminPage && (
                <LanguageSelector pageType="admin" />
            )}

            {isLandingPage && (
                <LanguageSelector pageType="landing" />
            )}
        </>
    )
}
// =====================================================
// APP
// =====================================================

function App() {

    return (

        <BrowserRouter>


            <AppContent />



        </BrowserRouter>
    )
}

export default App