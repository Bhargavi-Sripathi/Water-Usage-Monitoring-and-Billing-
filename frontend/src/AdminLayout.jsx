import { useState } from 'react'
import { useLocation } from 'react-router-dom'

import AdminSidebar from './AdminSidebar'

import AdminHome from './AdminHome'
import AdminHeader from './AdminHeader'
import Residents from './Residents'
import AddResident from './AddResident'
import MeterReadings from './MeterReadings'
import BillingManagement from './BillingManagement'
import AdminProfile from './AdminProfile'
import TariffPlans from './TariffPlans'
import BulkPurchases from './BulkPurchases'
import Announcements from './Announcements'
import AdminReports from './AdminReports'
import AdminSupport from './AdminSupport'
import AdminWaterLeakage from './AdminWaterLeakage';
import AdminVerification from './AdminVerification'


import AIAssistant from './components/AIAssistant/AIAssistant'

import './AdminLayout.css'


function AdminLayout() {

    const location = useLocation()

    const [sidebarOpen, setSidebarOpen] = useState(false)


    // =====================================================
    // GET CURRENT ADMIN PAGE FROM URL
    // =====================================================

    const path = location.pathname


    const adminData =
        JSON.parse(
            localStorage.getItem('admin') || '{}'
        )

    const verificationStatus =
        String(
            adminData.verificationStatus || 'APPROVED'
        ).toUpperCase()


    // =====================================================
    // RENDER ADMIN CONTENT
    // =====================================================

    const renderPage = () => {


        if (
            verificationStatus === 'PENDING' ||
            verificationStatus === 'REJECTED'
        ) {

            return (
                <AdminVerification />
            )
        }




        // =================================================
        // DASHBOARD
        // =================================================

        if (path === '/admin') {

            return (
                <AdminHome embedded={true} />
            )
        }


        // =================================================
        // RESIDENTS
        // =================================================

        if (path === '/admin/residents') {

            return (
                <Residents embedded={true} />
            )
        }


        // =================================================
        // ADD RESIDENT
        // =================================================

        if (path === '/admin/residents/add') {

            return (
                <AddResident embedded={true} />
            )
        }


        // =================================================
        // METER READINGS
        // =================================================

        if (path === '/admin/meter-readings') {

            return (
                <MeterReadings embedded={true} />
            )
        }


        // =================================================
        // BILLING MANAGEMENT
        // =================================================

        if (path === '/admin/billing') {

            return (
                <BillingManagement embedded={true} />
            )
        }


        // =================================================
        // BULK PURCHASES
        // =================================================

        if (path === '/admin/bulk-purchases') {

            return (
                <BulkPurchases embedded={true} />
            )
        }


        // =================================================
        // REPORTS
        // =================================================

        if (path === '/admin/reports') {
            return <AdminReports embedded={true} />
        }


        // =================================================
        // WATER LEAKAGE
        // =================================================

        if (path === '/admin/water-leakage') {
            return (
                <AdminWaterLeakage embedded={true} />
            );
        }
        // =================================================
        // SUPPORT
        // =================================================

        if (path === '/admin/support') {

            return (
                <AdminSupport embedded={true} />
            )
        }

        // =================================================
        // TARIFF PLANS
        // =================================================

        if (path === '/admin/tariff-plans') {

            return (
                <TariffPlans embedded={true} />
            )
        }


        // =================================================
        // ANNOUNCEMENTS
        // =================================================

        if (path === '/admin/announcements') {

            return (
                <Announcements embedded={true} />
            )
        }


        // =================================================
        // PROFILE
        // =================================================

        if (path === '/admin/profile') {

            return (
                <AdminProfile embedded={true} />
            )
        }


        // =================================================
        // DEFAULT
        // =================================================

        return (
            <AdminHome embedded={true} />
        )
    }


    // =====================================================
    // UI
    // =====================================================

    return (

        <div
            className={`admin-layout ${
                sidebarOpen ? 'sidebar-open' : 'sidebar-closed'
            }`}
        >


            {/* =================================================
                COMMON SIDEBAR
            ================================================= */}

            {verificationStatus === 'APPROVED' && (
                <AdminSidebar />
            )}


            {/* =================================================
                COMMON HEADER
            ================================================= */}

            <AdminHeader
                sidebarOpen={sidebarOpen}
                onMenuClick={() => setSidebarOpen(prev => !prev)}
            />


            {/* =================================================
                MAIN CONTENT
            ================================================= */}

            <main className="admin-main">

                {renderPage()}

            </main>


            {/* =================================================
                AI ASSISTANT
            ================================================= */}

            {verificationStatus === 'APPROVED' && (
                <AIAssistant />
            )}


            {/* =================================================
                SIDEBAR OVERLAY
            ================================================= */}



        </div>

    )
}


export default AdminLayout