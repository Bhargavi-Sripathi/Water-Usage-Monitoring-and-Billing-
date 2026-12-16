
import { useEffect, useState } from 'react'

function ResidentNotificationBadge() {

    const [unreadCount, setUnreadCount] = useState(0)

    const getUnreadCount = async () => {

        try {

            const resident =
                JSON.parse(
                    localStorage.getItem('resident')
                )

            const userId = resident?.id
            const communityId = resident?.community?.id
            const token = localStorage.getItem('residentToken')

            if (!userId || !communityId || !token) {
                setUnreadCount(0)
                return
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
        'Failed to load notifications'
    )
}

const data = await response.json()

const unread =
    data.filter(
        notification =>
            !notification.read
    ).length

setUnreadCount(unread)

} catch (error) {

    console.error(
        'Notification badge error:',
        error
    )

}
}


useEffect(() => {

    getUnreadCount()

    /*
     * Check again every 30 seconds
     * so newly created notifications
     * appear without refreshing the page.
     */
    const interval = setInterval(
        getUnreadCount,
        30000
    )

    const handleNotificationsUpdated = () => {
        getUnreadCount()
    }

    window.addEventListener(
        'notificationsUpdated',
        handleNotificationsUpdated
    )

    return () => {

        clearInterval(interval)

        window.removeEventListener(
            'notificationsUpdated',
            handleNotificationsUpdated
        )
    }

}, [])


if (unreadCount <= 0) {
    return null
}


return (
    <b className="resident-notification-badge">
        {unreadCount}
    </b>
)
}

export default ResidentNotificationBadge

