
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './MeterReadings.css'
import AdminSidebar from './AdminSidebar'

function MeterReadings({ embedded = false }) {

    const navigate = useNavigate()

    // =====================================================
    // RESIDENTS AND READINGS
    // =====================================================

    const [residents, setResidents] = useState([])
    const [readings, setReadings] = useState([])

    // =====================================================
    // METER READING FORM
    // =====================================================

    const [meterNumber, setMeterNumber] = useState('')
    const [currentReading, setCurrentReading] = useState('')

    const [readingDate, setReadingDate] = useState(
        new Date().toISOString().split('T')[0]
    )

    const [loading, setLoading] = useState(false)

    // =====================================================
    // METER SEARCH
    // =====================================================

    const [meterSearch, setMeterSearch] = useState('')
    const [showMeterDropdown, setShowMeterDropdown] = useState(false)

    // =====================================================
    // ALERT SETTINGS
    // =====================================================

    const [showAlertSettings, setShowAlertSettings] = useState(false)

    const [usageThresholdKl, setUsageThresholdKl] =
        useState('100.00')

    const [thresholdAlertEnabled, setThresholdAlertEnabled] =
        useState(true)

    const [emailAlertEnabled, setEmailAlertEnabled] =
        useState(true)

    const [alertSettingsLoading, setAlertSettingsLoading] =
        useState(false)

    const [alertSettingsSaving, setAlertSettingsSaving] =
        useState(false)

    // =====================================================
    // LOAD RESIDENTS AND METER READINGS
    // =====================================================

    useEffect(() => {

        const adminData =
            localStorage.getItem('admin')

        const token =
            localStorage.getItem('adminToken')

        if (!adminData || !token) {

            alert(
                'Admin session not found. Please login again.'
            )

            navigate('/signin')

            return
        }

        let loggedInAdmin

        try {

            loggedInAdmin =
                JSON.parse(adminData)

        } catch (error) {

            console.error(
                'Admin data parsing error:',
                error
            )

            localStorage.removeItem('admin')
            localStorage.removeItem('adminToken')

            navigate('/signin')

            return
        }

        const adminEmail =
            loggedInAdmin?.email

        if (!adminEmail) {

            alert(
                'Admin email not found. Please login again.'
            )

            localStorage.removeItem('admin')
            localStorage.removeItem('adminToken')

            navigate('/signin')

            return
        }

        // =================================================
        // COMMUNITY ID
        // =================================================

        const communityId =
            loggedInAdmin?.community?.id

        if (!communityId) {

            alert(
                'Community information not found. Please login again.'
            )

            localStorage.removeItem('admin')
            localStorage.removeItem('adminToken')

            navigate('/signin')

            return
        }

        console.log(
            'Logged-in Admin:',
            loggedInAdmin
        )

        console.log(
            'Community ID:',
            communityId
        )

        // =================================================
        // AUTHORIZATION HEADER
        // =================================================

        const authHeaders = {
            'Authorization': `Bearer ${token}`
        }

        // =================================================
        // LOAD RESIDENTS
        // =================================================

        fetch(
            `/api/auth/residents?adminEmail=${encodeURIComponent(adminEmail)}`,
{
    headers: authHeaders
}
)
.then(response => {

    if (!response.ok) {

        return response.text()
            .then(message => {

                throw new Error(
                    message ||
                    'Failed to fetch residents'
                )

            })

    }

    return response.json()

})
    .then(data => {

        console.log(
            'Residents:',
            data
        )

        setResidents(
            Array.isArray(data)
                ? data
                : []
        )

    })
    .catch(error => {

        console.error(
            'Residents fetch error:',
            error
        )

        setResidents([])

    })

// =================================================
// LOAD COMMUNITY METER READINGS
// =================================================

fetch(
    `/api/meter-readings?communityId=${communityId}`,
    {
        headers: authHeaders
    }
)
    .then(response => {

        if (!response.ok) {

            return response.text()
                .then(message => {

                    throw new Error(
                        message ||
                        'Failed to fetch meter readings'
                    )

                })

        }

        return response.json()

    })
    .then(data => {

        console.log(
            'Community meter readings:',
            data
        )

        setReadings(
            Array.isArray(data)
                ? data
                : []
        )

    })
    .catch(error => {

        console.error(
            'Readings fetch error:',
            error
        )

        setReadings([])

    })

}, [navigate])

// =====================================================
// SELECTED RESIDENT
// =====================================================

const selectedResident =
    residents.find(
        resident =>
            resident.meterNumber === meterNumber
    )

// =====================================================
// SEARCH FILTER
// =====================================================

const filteredResidents =
    residents.filter(resident => {

        const search =
            meterSearch
                .toLowerCase()
                .trim()

        if (!search) {
            return true
        }

        const meter =
            resident.meterNumber
                ?.toLowerCase() || ''

        const flat =
            resident.flatNumber
                ?.toLowerCase() || ''

        const name =
            resident.fullName
                ?.toLowerCase() || ''

        return (
            meter.includes(search) ||
            flat.includes(search) ||
            name.includes(search)
        )

    })

// =====================================================
// LOAD ALERT SETTINGS
// =====================================================

const loadAlertSettings = async () => {

    let adminData

    try {

        adminData =
            JSON.parse(
                localStorage.getItem('admin')
            )

    } catch (error) {

        console.error(
            'Admin data parsing error:',
            error
        )

        alert(
            'Admin session is invalid. Please login again.'
        )

        navigate('/signin')

        return
    }

    const communityId =
        adminData?.community?.id

    const token =
        localStorage.getItem('adminToken')

    if (!communityId || !token) {

        alert(
            'Admin session not found. Please login again.'
        )

        navigate('/signin')

        return
    }

    setAlertSettingsLoading(true)

    try {

        const response =
            await fetch(
                `/api/alert-settings?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

        if (!response.ok) {

            const message =
                await response.text()

            throw new Error(
                message ||
                'Failed to load alert settings'
            )

        }

        const data =
            await response.json()

        setUsageThresholdKl(
            data.usageThresholdKl != null
                ? Number(
                    data.usageThresholdKl
                ).toFixed(2)
                : '100.00'
        )

        setThresholdAlertEnabled(
            data.thresholdAlertEnabled !== false
        )

        setEmailAlertEnabled(
            data.emailAlertEnabled !== false
        )

    } catch (error) {

        console.error(
            'Alert settings fetch error:',
            error
        )

        alert(
            error.message ||
            'Failed to load alert settings'
        )

    } finally {

        setAlertSettingsLoading(false)

    }
}

// =====================================================
// OPEN ALERT SETTINGS
// =====================================================

const openAlertSettings = async () => {

    setShowAlertSettings(true)

    await loadAlertSettings()

}

// =====================================================
// SAVE ALERT SETTINGS
// =====================================================

const saveAlertSettings = async () => {

    let adminData

    try {

        adminData =
            JSON.parse(
                localStorage.getItem('admin')
            )

    } catch (error) {

        console.error(
            'Admin data parsing error:',
            error
        )

        alert(
            'Admin session is invalid. Please login again.'
        )

        navigate('/signin')

        return
    }

    const communityId =
        adminData?.community?.id

    const token =
        localStorage.getItem('adminToken')

    if (!communityId || !token) {

        alert(
            'Admin session not found. Please login again.'
        )

        navigate('/signin')

        return
    }

    // =================================================
    // VALIDATE THRESHOLD
    // =================================================

    const threshold =
        Number(usageThresholdKl)

    if (
        usageThresholdKl === '' ||
        Number.isNaN(threshold) ||
        threshold <= 0
    ) {

        alert(
            'Usage threshold must be greater than zero.'
        )

        return
    }

    setAlertSettingsSaving(true)

    try {

        const response =
            await fetch(
                '/api/alert-settings',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type':
                            'application/json',
                        'Authorization': `Bearer ${token}`
                    },

                    body: JSON.stringify({

                        communityId:
                        communityId,

                        usageThresholdKl:
                        threshold,

                        // Leakage detection is no longer
                        // managed from this page.
                        leakageDetectionEnabled:
                            true,

                        thresholdAlertEnabled:
                        thresholdAlertEnabled,

                        emailAlertEnabled:
                        emailAlertEnabled

                    })
                }
            )

        const responseText =
            await response.text()

        if (!response.ok) {

            console.error(
                'Alert settings save error:',
                responseText
            )

            throw new Error(
                responseText ||
                'Failed to save alert settings'
            )

        }

        const savedSettings =
            JSON.parse(responseText)

        setUsageThresholdKl(
            savedSettings.usageThresholdKl != null
                ? Number(
                    savedSettings.usageThresholdKl
                ).toFixed(2)
                : threshold.toFixed(2)
        )

        setThresholdAlertEnabled(
            savedSettings.thresholdAlertEnabled !== false
        )

        setEmailAlertEnabled(
            savedSettings.emailAlertEnabled !== false
        )

        setShowAlertSettings(false)

        alert(
            'Alert settings saved successfully!'
        )

    } catch (error) {

        console.error(
            'Alert settings save error:',
            error
        )

        alert(
            error.message ||
            'Failed to save alert settings'
        )

    } finally {

        setAlertSettingsSaving(false)

    }
}

// =====================================================
// SELECT METER
// =====================================================

const handleMeterSelect = (resident) => {

    setMeterNumber(
        resident.meterNumber
    )

    setMeterSearch(
        `${resident.meterNumber} - ${resident.fullName} - ${resident.flatNumber}`
    )

    setShowMeterDropdown(false)

    setCurrentReading('')

}




    const deleteReading = async (readingId) => {
        const token = localStorage.getItem('adminToken')

        if (!token) {
            alert('Authentication required')
            return
        }

        const confirmed = window.confirm(
            'Are you sure you want to delete this meter reading?'
        )

        if (!confirmed) {
            return
        }

        try {
            const response = await fetch(
                `http://localhost:8080/api/meter-readings/${readingId}`,
                {
                    method: 'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            const message = await response.text()

            if (!response.ok) {
                alert(message)
                return
            }

            setReadings(prev =>
                prev.filter(reading => reading.id !== readingId)
            )

            alert(message)

        } catch (error) {
            console.error('Error deleting meter reading:', error)
            alert('Unable to delete meter reading')
        }
    }

// =====================================================
// SUBMIT READING
// =====================================================

const submitReading = async () => {

    // -------------------------------------------------
    // BASIC VALIDATION
    // -------------------------------------------------

    if (
        !meterNumber ||
        currentReading === '' ||
        !readingDate
    ) {

        alert(
            'Please fill all fields'
        )

        return
    }

    // -------------------------------------------------
    // VALIDATE RESIDENT
    // -------------------------------------------------

    if (!selectedResident) {

        alert(
            'Please select a valid meter/resident'
        )

        return
    }



    // -------------------------------------------------
    // GET ADMIN COMMUNITY
    // -------------------------------------------------

    let adminData

    try {

        adminData =
            JSON.parse(
                localStorage.getItem('admin')
            )

    } catch (error) {

        console.error(
            'Admin data parsing error:',
            error
        )

        alert(
            'Admin session is invalid. Please login again.'
        )

        navigate('/signin')

        return
    }

    const communityId =
        adminData?.community?.id

    const token =
        localStorage.getItem('adminToken')

    if (!communityId || !token) {

        alert(
            'Admin session not found. Please login again.'
        )

        navigate('/signin')

        return
    }

    setLoading(true)

    try {

        const response =
            await fetch(
                '/api/meter-readings',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type':
                            'application/json',
                        'Authorization': `Bearer ${token}`
                    },

                    body: JSON.stringify({

                        residentId:
                        selectedResident.id,

                        communityId:
                        communityId,

                        currentReading:
                            Number(currentReading),

                        readingDate:
                        readingDate

                    })
                }
            )

        const responseText =
            await response.text()

        // -------------------------------------------------
        // BACKEND ERROR
        // -------------------------------------------------

        if (!response.ok) {

            console.error(
                'Backend meter reading error:',
                responseText
            )

            throw new Error(
                responseText ||
                'Failed to save meter reading'
            )

        }

        // -------------------------------------------------
        // PARSE RESPONSE
        // -------------------------------------------------

        const savedReading =
            JSON.parse(responseText)

        console.log(
            'Saved meter reading:',
            savedReading
        )

        // -------------------------------------------------
        // ADD NEW READING
        // -------------------------------------------------

        setReadings(
            prev => [
                savedReading,
                ...prev
            ]
        )

        // -------------------------------------------------
        // CLEAR CURRENT READING
        // -------------------------------------------------

        setCurrentReading('')

        alert(
            'Meter reading saved successfully!'
        )

    } catch (error) {

        console.error(
            'Meter reading save error:',
            error
        )

        alert(
            error.message ||
            'Failed to save meter reading'
        )

    } finally {

        setLoading(false)

    }

}

// =====================================================
// JSX
// =====================================================

return (

    <div
        className={`meter-page ${
            embedded
                ? 'embedded-meter-page'
                : ''
        }`}
    >

        {!embedded && <AdminSidebar />}

        <main className="meter-main">

            <div className="meter-actions-row">

                <button
                    className="alert-settings-btn"
                    onClick={openAlertSettings}
                    type="button"
                >
                    <span>⚙</span>
                    Alert Settings
                </button>

            </div>

            {/* =================================================
                    ALERT SETTINGS MODAL
                ================================================= */}

            {showAlertSettings && (

                <div
                    className="alert-settings-overlay"
                    onMouseDown={(e) => {

                        if (
                            e.target ===
                            e.currentTarget &&
                            !alertSettingsSaving
                        ) {

                            setShowAlertSettings(
                                false
                            )

                        }

                    }}
                >

                    <div
                        className="alert-settings-modal"
                        onMouseDown={(e) =>
                            e.stopPropagation()
                        }
                    >

                        <div className="alert-settings-header">

                            <div>

                                    <span>
                                        COMMUNITY ALERTS
                                    </span>

                                <h2>
                                    Alert Settings
                                </h2>

                            </div>

                            <button
                                type="button"
                                className="alert-settings-close"
                                onClick={() => {

                                    if (
                                        !alertSettingsSaving
                                    ) {

                                        setShowAlertSettings(
                                            false
                                        )

                                    }

                                }}
                            >
                                ×
                            </button>

                        </div>

                        {alertSettingsLoading ? (

                            <div className="alert-settings-loading">

                                Loading alert settings...

                            </div>

                        ) : (

                            <div className="alert-settings-content">

                                <div className="alert-settings-section">

                                    <div className="alert-section-title">

                                        <div className="alert-section-icon">
                                            💧
                                        </div>

                                        <div>

                                            <h3>
                                                High Water Usage
                                            </h3>

                                            <p>
                                                Configure the usage threshold for high water usage alerts.
                                            </p>

                                        </div>

                                    </div>


                                    <div className="alert-setting-row">

                                        <div>

                                            <strong>
                                                Usage Threshold
                                            </strong>

                                            <span>
                                                    Residents exceeding this value will receive an alert.
                                                </span>

                                        </div>

                                        <div className="threshold-input-wrapper">

                                            <input
                                                type="number"
                                                min="0.01"
                                                step="0.01"
                                                value={
                                                    usageThresholdKl
                                                }
                                                onChange={(e) =>
                                                    setUsageThresholdKl(
                                                        e.target.value
                                                    )
                                                }
                                            />

                                            <span>
                                                    kL
                                                </span>

                                        </div>

                                    </div>


                                    <div className="alert-setting-row">

                                        <div>

                                            <strong>
                                                High Usage Alerts
                                            </strong>

                                            <span>
                                                    Create in-app alerts when usage exceeds the threshold.
                                                </span>

                                        </div>

                                        <label className="alert-toggle">

                                            <input
                                                type="checkbox"
                                                checked={
                                                    thresholdAlertEnabled
                                                }
                                                onChange={(e) =>
                                                    setThresholdAlertEnabled(
                                                        e.target.checked
                                                    )
                                                }
                                            />

                                            <span className="alert-toggle-slider"></span>

                                        </label>

                                    </div>


                                    <div className="alert-setting-row">

                                        <div>

                                            <strong>
                                                Email Alerts
                                            </strong>

                                            <span>
                                                    Send email alerts along with in-app notifications.
                                                </span>

                                        </div>

                                        <label className="alert-toggle">

                                            <input
                                                type="checkbox"
                                                checked={
                                                    emailAlertEnabled
                                                }
                                                onChange={(e) =>
                                                    setEmailAlertEnabled(
                                                        e.target.checked
                                                    )
                                                }
                                            />

                                            <span className="alert-toggle-slider"></span>

                                        </label>

                                    </div>

                                </div>

                            </div>

                        )}

                        <div className="alert-settings-footer">

                            <button
                                type="button"
                                className="alert-cancel-btn"
                                onClick={() =>
                                    setShowAlertSettings(
                                        false
                                    )
                                }
                                disabled={
                                    alertSettingsSaving
                                }
                            >
                                Cancel
                            </button>

                            <button
                                type="button"
                                className="alert-save-btn"
                                onClick={
                                    saveAlertSettings
                                }
                                disabled={
                                    alertSettingsLoading ||
                                    alertSettingsSaving
                                }
                            >

                                {
                                    alertSettingsSaving
                                        ? 'Saving...'
                                        : 'Save Settings'
                                }

                            </button>

                        </div>

                    </div>

                </div>

            )}


            {/* =================================================
                    READING FORM
                ================================================= */}

            <section className="reading-form-card">

                <div className="form-heading">

                    <div>

                            <span>
                                MONTHLY WATER MONITORING
                            </span>

                        <h2>
                            Record Monthly Household Reading
                        </h2>
                        <p>
                            Enter the actual water consumption for this month in kL.
                            The entered value will be recorded as the monthly usage.
                        </p>

                    </div>

                </div>


                <div className="form-grid">

                    <div className="form-group full">

                        <label>
                            1. Select Meter Number
                        </label>

                        <div
                            className="meter-search-wrapper"
                            style={{
                                position:
                                    'relative'
                            }}
                        >

                            <input
                                type="text"
                                placeholder="Search meter, flat number or resident name..."
                                value={
                                    meterSearch
                                }
                                onFocus={() =>
                                    setShowMeterDropdown(
                                        true
                                    )
                                }
                                onChange={(e) => {

                                    const value =
                                        e.target.value

                                    setMeterSearch(
                                        value
                                    )

                                    setShowMeterDropdown(
                                        true
                                    )

                                    const selectedText =
                                        `${selectedResident?.meterNumber || ''} - ${selectedResident?.fullName || ''} - ${selectedResident?.flatNumber || ''}`

                                    if (
                                        value !==
                                        selectedText
                                    ) {

                                        setMeterNumber(
                                            ''
                                        )

                                        setCurrentReading(
                                            ''
                                        )

                                    }

                                }}

                            />

                            {showMeterDropdown && (

                                <div
                                    className="meter-search-dropdown"
                                    style={{
                                        position:
                                            'absolute',
                                        top:
                                            '100%',
                                        left: 0,
                                        right: 0,
                                        background:
                                            '#ffffff',
                                        border:
                                            '1px solid #ddd',
                                        borderRadius:
                                            '8px',
                                        marginTop:
                                            '5px',
                                        maxHeight:
                                            '220px',
                                        overflowY:
                                            'auto',
                                        zIndex:
                                            1000,
                                        boxShadow:
                                            '0 8px 20px rgba(0,0,0,0.12)'
                                    }}
                                >

                                    {filteredResidents.length === 0 ? (

                                        <div
                                            style={{
                                                padding:
                                                    '14px',
                                                color:
                                                    '#777'
                                            }}
                                        >

                                            No matching
                                            residents found.

                                        </div>

                                    ) : (

                                        filteredResidents.map(
                                            resident => (

                                                <div
                                                    key={
                                                        resident.id
                                                    }
                                                    onMouseDown={() =>
                                                        handleMeterSelect(
                                                            resident
                                                        )
                                                    }
                                                    style={{
                                                        padding:
                                                            '12px 14px',
                                                        cursor:
                                                            'pointer',
                                                        borderBottom:
                                                            '1px solid #eee'
                                                    }}
                                                >

                                                    <strong>
                                                        {
                                                            resident.meterNumber
                                                        }
                                                    </strong>

                                                    <span>
                                                            {' '}
                                                        -{' '}
                                                        {
                                                            resident.fullName
                                                        }
                                                        </span>

                                                    <small
                                                        style={{
                                                            display:
                                                                'block',
                                                            marginTop:
                                                                '3px',
                                                            color:
                                                                '#777'
                                                        }}
                                                    >

                                                        Flat:{' '}

                                                        {
                                                            resident.flatNumber
                                                        }

                                                    </small>

                                                </div>
                                            )
                                        )

                                    )}

                                </div>

                            )}

                        </div>


                        {selectedResident && (

                            <small
                                style={{
                                    display:
                                        'block',
                                    marginTop:
                                        '8px'
                                }}
                            >

                                Selected:{' '}

                                <strong>
                                    {
                                        selectedResident.meterNumber
                                    }
                                </strong>

                                {' | '}

                                {
                                    selectedResident.fullName
                                }

                                {' | '}

                                {
                                    selectedResident.flatNumber
                                }

                            </small>

                        )}

                    </div>


                    <div className="form-group">

                        <label>
                            2. Monthly Water Usage (in kL)
                        </label>

                        <input
                            type="number"
                            step="0.01"
                            min="0"
                            placeholder="e.g. 41.00"
                            value={
                                currentReading
                            }
                            onChange={(e) =>
                                setCurrentReading(
                                    e.target.value
                                )
                            }
                        />



                    </div>


                    <div className="form-group">

                        <label>
                            3. Reading Date
                        </label>

                        <input
                            type="date"
                            value={
                                readingDate
                            }
                            onChange={(e) =>
                                setReadingDate(
                                    e.target.value
                                )
                            }
                        />

                    </div>

                </div>


                {meterNumber &&
                    currentReading !== '' && (

                        <div className="usage-preview">

                            <div>

                <span>
                    Resident
                </span>

                                <strong>
                                    {
                                        selectedResident
                                            ?.fullName ||
                                        '-'
                                    }
                                </strong>

                            </div>


                            <div>

                <span>
                    Flat
                </span>

                                <strong>
                                    {
                                        selectedResident
                                            ?.flatNumber ||
                                        '-'
                                    }
                                </strong>

                            </div>


                            <div>

                <span>
                    Meter
                </span>

                                <strong>
                                    {
                                        selectedResident
                                            ?.meterNumber ||
                                        '-'
                                    }
                                </strong>

                            </div>


                            <div>

                <span>
                    Reading Date
                </span>

                                <strong>
                                    {readingDate}
                                </strong>

                            </div>


                            <div className="usage-highlight">

                <span>
                    Monthly Usage
                </span>

                                <strong>
                                    +
                                    {Number(currentReading).toFixed(2)}
                                    {' '}
                                    kL
                                </strong>

                            </div>

                        </div>

                    )}


                <button
                    className="submit-reading-btn"
                    onClick={
                        submitReading
                    }
                    disabled={
                        loading
                    }
                >

                    {
                        loading
                            ? 'Saving Reading...'
                            : '4. Submit Monthly Reading'
                    }

                </button>

            </section>


            {/* =================================================
                    RECENT READINGS
                ================================================= */}

            <section className="recent-readings">

                <div className="section-heading">

                    <div>

                        <span>READING HISTORY</span>

                        <h2>
                            Recent Monthly Water Usage
                        </h2>

                    </div>

                    <span className="reading-count">

                            {
                                readings.length
                            }

                        {' '}

                        Records

                        </span>

                </div>


                <div className="table-container">

                    <table>

                        <thead>
                        <tr>
                            <th>DATE</th>
                            <th>FLAT NO</th>
                            <th>METER NO</th>
                            <th>RESIDENT</th>
                            <th>MONTHLY USAGE (KL)</th>
                            <th>ACTION</th>
                        </tr>
                        </thead>


                        <tbody>

                        {readings.length === 0 ? (

                            <tr>

                                <td
                                    colSpan="6"
                                    className="no-data"
                                >

                                    No meter readings
                                    available yet.

                                </td>

                            </tr>

                        ) : (

                            readings.map(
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

                                        <td
                                            className="flat-link"
                                        >

                                            {
                                                reading.flatNumber ||
                                                reading.resident?.flatNumber ||
                                                '-'
                                            }

                                        </td>

                                        <td>

                                            {
                                                reading.meterNumber ||
                                                reading.resident?.meterNumber ||
                                                '-'
                                            }

                                        </td>

                                        <td>

                                            {
                                                reading
                                                    .resident
                                                    ?.fullName ||
                                                '-'
                                            }

                                        </td>



                                        <td
                                            className="usage-value"
                                        >

                                            +

                                            {
                                                Number(
                                                    reading.monthlyUsage ||
                                                    0
                                                ).toFixed(2)
                                            }

                                            {' '}
                                            kL

                                        </td>

                                        <td className="reading-action">
                                            <button
                                                type="button"
                                                className="delete-reading-btn"
                                                onClick={() => deleteReading(reading.id)}
                                                title="Delete reading"
                                            >
                                                🗑️
                                            </button>
                                        </td>

                                    </tr>

                                )
                            )

                        )}

                        </tbody>

                    </table>

                </div>

            </section>

        </main>

    </div>

)

}

export default MeterReadings

