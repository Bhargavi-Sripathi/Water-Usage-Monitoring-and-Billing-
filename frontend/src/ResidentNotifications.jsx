import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './ResidentNotifications.css'
import AIAssistant from './components/AIAssistant/AIAssistant.jsx'

function ResidentNotifications() {

    const navigate = useNavigate()

    const [notifications, setNotifications] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [searchTerm, setSearchTerm] = useState('')

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const userId = resident?.id
    const communityId = resident?.community?.id


    /* ================================
       FETCH NOTIFICATIONS
    ================================= */

    const fetchNotifications = async () => {

        if (!userId || !communityId) {
            setError('Resident information not found.')
            setLoading(false)
            return
        }

        try {

            setLoading(true)
            setError('')

            const token =
                localStorage.getItem('residentToken')

            if (!token) {
                throw new Error('Authentication token not found')
            }

            const response = await fetch(
                `/api/notifications/resident/${userId}?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to fetch notifications.'
                )
            }

            const data = await response.json()

            setNotifications(
                Array.isArray(data)
                    ? data
                    : []
            )

        } catch (err) {

            console.error(err)

            setError(
                'Unable to load notifications.'
            )

        } finally {

            setLoading(false)

        }
    }


    useEffect(() => {

        if (!resident) {
            navigate('/signin')
            return
        }

        fetchNotifications()

    }, [userId, communityId, navigate])


    /* ================================
       MARK AS READ
    ================================= */

    const markAsRead = async (notificationId) => {

        try {

            const response = await fetch(
                `/api/notifications/${notificationId}/read?communityId=${communityId}&userId=${userId}`,
                {
                    method: 'PUT',
                    headers: {
                        'Authorization':
                            `Bearer ${localStorage.getItem('residentToken')}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to mark notification as read.'
                )
            }

            setNotifications(prev =>
                prev.map(notification =>
                    notification.id === notificationId
                        ? {
                            ...notification,
                            read: true
                        }
                        : notification
                )
            )

            window.dispatchEvent(
                new Event('notificationsUpdated')
            )

        } catch (err) {

            console.error(err)

        }
    }


    /* ================================
       MARK ALL AS READ
    ================================= */

    const markAllAsRead = async () => {

        const unreadNotifications =
            notifications.filter(
                notification => !notification.read
            )

        if (unreadNotifications.length === 0) {
            return
        }

        try {

            await Promise.all(
                unreadNotifications.map(
                    notification =>
                        fetch(
                            `/api/notifications/${notification.id}/read?communityId=${communityId}&userId=${userId}`,
                            {
                                method: 'PUT',
                                headers: {
                                    'Authorization':
                                        `Bearer ${localStorage.getItem('residentToken')}`
                                }
                            }
                        )
                )
            )

            setNotifications(prev =>
                prev.map(notification => ({
                    ...notification,
                    read: true
                }))
            )

            window.dispatchEvent(
                new Event('notificationsUpdated')
            )

        } catch (err) {

            console.error(err)

        }
    }


    /* ================================
       ICON
    ================================= */

    const getNotificationIcon = (type) => {

        const notificationType =
            type?.toUpperCase() || ''

        if (
            notificationType.includes('LEAKAGE')
        ) {
            return '⚠'
        }

        if (
            notificationType.includes('HIGH_USAGE') ||
            notificationType.includes('THRESHOLD')
        ) {
            return '!'
        }

        if (
            notificationType.includes('BILL') ||
            notificationType.includes('PAYMENT')
        ) {
            return '₹'
        }

        if (
            notificationType.includes('METER')
        ) {
            return '▣'
        }

        if (
            notificationType.includes('ANNOUNCEMENT')
        ) {
            return '📢'
        }

        if (
            notificationType.includes('SUPPORT') ||
            notificationType.includes('CONCERN')
        ) {
            return '?'
        }

        return 'i'
    }


    /* ================================
       SEVERITY
    ================================= */

    const getSeverityClass = (severity) => {

        switch (severity?.toUpperCase()) {

            case 'CRITICAL':
                return 'critical'

            case 'WARNING':
                return 'warning'

            default:
                return 'info'
        }
    }


    /* ================================
       DATE + TIME
    ================================= */

    const formatDateTime = (dateTime) => {

        if (!dateTime) {
            return '-'
        }

        const date = new Date(dateTime)

        if (Number.isNaN(date.getTime())) {
            return dateTime
        }

        const formattedDate =
            date.toLocaleDateString(
                'en-IN',
                {
                    day: '2-digit',
                    month: 'short',
                    year: 'numeric'
                }
            )

        const formattedTime =
            date.toLocaleTimeString(
                'en-IN',
                {
                    hour: '2-digit',
                    minute: '2-digit'
                }
            )

        return `${formattedDate} • ${formattedTime}`
    }


    /* ================================
       SEARCH
    ================================= */

    const filteredNotifications =
        notifications.filter(notification => {

            const search =
                searchTerm.toLowerCase().trim()

            if (!search) {
                return true
            }

            const title =
                notification.title?.toLowerCase() || ''

            const message =
                notification.message?.toLowerCase() || ''

            const type =
                notification.notificationType
                    ?.toLowerCase() || ''

            return (
                title.includes(search) ||
                message.includes(search) ||
                type.includes(search)
            )
        })


    /* ================================
       UNREAD COUNT
    ================================= */

    const unreadCount =
        notifications.filter(
            notification => !notification.read
        ).length


    /* ================================
       LOADING
    ================================= */

    if (loading) {

        return (
            <>
                <div className="resident-notification-loading">
                    Loading notifications...
                </div>

                <AIAssistant />
            </>
        )
    }


    return (
        <>
            {/* ================================
                TOOLBAR
            ================================= */}

            <div className="resident-notification-toolbar">

                <div className="resident-notification-search">

                    <span>⌕</span>

                    <input
                        type="text"
                        placeholder="Search notifications..."
                        value={searchTerm}
                        onChange={(e) =>
                            setSearchTerm(e.target.value)
                        }
                    />

                    {searchTerm && (

                        <button
                            className="notification-search-clear"
                            onClick={() =>
                                setSearchTerm('')
                            }
                        >
                            ×
                        </button>

                    )}

                </div>


                <button
                    className="resident-mark-all-btn"
                    onClick={markAllAsRead}
                    disabled={unreadCount === 0}
                >
                    Mark all as read
                </button>

            </div>


            {/* ================================
                SECTION HEADER
            ================================= */}

            <div className="resident-notification-section-header">

                <div>

                    <span>
                        UPDATES & ALERTS
                    </span>

                    <h2>
                        Your notifications
                    </h2>

                </div>


                {unreadCount > 0 && (

                    <div className="resident-unread-count">
                        {unreadCount} unread
                    </div>

                )}

            </div>


            {/* ================================
                ERROR
            ================================= */}

            {error && (

                <div className="resident-notification-error">
                    {error}
                </div>

            )}


            {/* ================================
                EMPTY
            ================================= */}

            {!error &&
                filteredNotifications.length === 0 && (

                    <div className="resident-notification-empty">

                        <div className="notification-empty-icon">
                            ♢
                        </div>

                        <h3>
                            {notifications.length === 0
                                ? 'No notifications yet'
                                : 'No matching notifications'}
                        </h3>

                        <p>
                            {notifications.length === 0
                                ? 'Your notifications and alerts will appear here.'
                                : 'Try searching with a different keyword.'}
                        </p>

                    </div>

                )}


            {/* ================================
                NOTIFICATION CARDS
            ================================= */}

            {!error &&
                filteredNotifications.length > 0 && (

                    <div className="resident-notification-list">

                        {filteredNotifications.map(
                            notification => (

                                <div
                                    key={notification.id}
                                    className={`resident-notification-card ${
                                        getSeverityClass(
                                            notification.severity
                                        )
                                    } ${
                                        notification.read
                                            ? 'read'
                                            : 'unread'
                                    }`}
                                    onClick={() => {

                                        if (!notification.read) {
                                            markAsRead(
                                                notification.id
                                            )
                                        }

                                    }}
                                >

                                    {/* ICON */}

                                    <div
                                        className={`resident-notification-icon ${
                                            getSeverityClass(
                                                notification.severity
                                            )
                                        }`}
                                    >
                                        {getNotificationIcon(
                                            notification.notificationType
                                        )}
                                    </div>


                                    {/* CONTENT */}

                                    <div className="resident-notification-content">

                                        <div className="resident-notification-top-row">

                                            <h3 className="resident-notification-title">
                                                {notification.title}
                                            </h3>

                                            <div className="resident-notification-date">
                                                {formatDateTime(
                                                    notification.createdAt
                                                )}
                                            </div>

                                        </div>


                                        <p className="resident-notification-message">
                                            {notification.message}
                                        </p>

                                    </div>


                                    {/* UNREAD DOT */}

                                    {!notification.read && (

                                        <span className="resident-notification-unread-dot"></span>

                                    )}

                                </div>

                            )
                        )}

                    </div>

                )}


            <AIAssistant />
        </>
    )
}

export default ResidentNotifications