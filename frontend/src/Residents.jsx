
import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createPortal } from 'react-dom'
import './Residents.css'
import AdminSidebar from './AdminSidebar'

function Residents({ embedded = false }) {

    const navigate = useNavigate()

    const [residents, setResidents] = useState([])
    const [admin, setAdmin] = useState(null)

    const [loading, setLoading] = useState(true)
    const [search, setSearch] = useState('')
    const [sortBy, setSortBy] = useState('name')
    const [ascending, setAscending] = useState(true)

    const [editResident, setEditResident] = useState(null)
    const [editMessage, setEditMessage] = useState('')
    const [editLoading, setEditLoading] = useState(false)


    // =====================================================
    // LOAD LOGGED-IN ADMIN + RESIDENTS
    // =====================================================

    useEffect(() => {

        const adminData = localStorage.getItem('admin')
        const token = localStorage.getItem('adminToken')


        // =================================================
        // CHECK ADMIN SESSION
        // =================================================

        if (!adminData || !token) {

            alert(
                'Admin session not found. Please login again.'
            )

            navigate('/signin')

            return
        }


        try {

            const loggedInAdmin =
                JSON.parse(adminData)


            console.log(
                '===================================='
            )

            console.log(
                'LOGGED-IN ADMIN:',
                loggedInAdmin
            )

            console.log(
                '===================================='
            )


            // =================================================
            // SAVE ADMIN DETAILS
            // =================================================

            setAdmin(loggedInAdmin)


            // =================================================
            // GET ADMIN EMAIL
            // =================================================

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


            console.log(
                'ADMIN EMAIL:',
                adminEmail
            )


            // =================================================
            // FETCH ONLY THIS ADMIN'S RESIDENTS
            // =================================================

            fetch(
                `/api/auth/residents?adminEmail=${encodeURIComponent(adminEmail)}`,
{
    headers: {
        'Authorization': `Bearer ${token}`
    }
}
)
.then((response) => {

    if (!response.ok) {

        return response.text()
            .then((message) => {

                throw new Error(
                    message ||
                    'Failed to fetch residents'
                )

            })

    }

    return response.json()

})
    .then((data) => {

        console.log(
            '===================================='
        )

        console.log(
            'RESIDENTS RETURNED FROM BACKEND:',
            data
        )

        console.log(
            '===================================='
        )


        setResidents(
            Array.isArray(data)
                ? data
                : []
        )

        setLoading(false)

    })
    .catch((error) => {

        console.error(
            'Fetch residents error:',
            error
        )

        setResidents([])

        setLoading(false)

    })

} catch (error) {

    console.error(
        'Admin data parsing error:',
        error
    )


    alert(
        'Invalid admin session. Please login again.'
    )


    localStorage.removeItem('admin')
    localStorage.removeItem('adminToken')

    navigate('/signin')

}

}, [navigate])


// =====================================================
// SEARCH + SORT
// =====================================================

const filteredResidents = useMemo(() => {

    let result =
        residents.filter((resident) => {

            const searchText =
                search
                    .toLowerCase()
                    .trim()


            if (!searchText) {
                return true
            }


            return (

                resident.fullName
                    ?.toLowerCase()
                    .includes(searchText)

                ||

                resident.email
                    ?.toLowerCase()
                    .includes(searchText)

                ||

                resident.flatNumber
                    ?.toLowerCase()
                    .includes(searchText)

                ||

                resident.meterNumber
                    ?.toLowerCase()
                    .includes(searchText)

                ||

                resident.mobile
                    ?.toLowerCase()
                    .includes(searchText)

            )

        })


    // =================================================
    // SORT
    // =================================================

    result.sort((a, b) => {

        let valueA = ''
        let valueB = ''


        if (sortBy === 'name') {

            valueA =
                a.fullName || ''

            valueB =
                b.fullName || ''

        }


        if (sortBy === 'flat') {

            valueA =
                a.flatNumber || ''

            valueB =
                b.flatNumber || ''

        }


        if (sortBy === 'meter') {

            valueA =
                a.meterNumber || ''

            valueB =
                b.meterNumber || ''

        }


        const comparison =
            valueA.localeCompare(
                valueB
            )


        return ascending
            ? comparison
            : -comparison

    })


    return result

}, [
    residents,
    search,
    sortBy,
    ascending
])


// =====================================================
// SUMMARY COUNTS
// =====================================================

const activeResidents =
    residents.filter(
        (resident) =>
            resident.enabled
    ).length


const pendingResidents =
    residents.filter(
        (resident) =>
            !resident.enabled
    ).length


// =====================================================
// GET INITIAL
// =====================================================

const getInitial = (name) => {

    if (!name) {
        return '?'
    }

    return name
        .charAt(0)
        .toUpperCase()

}


// =====================================================
// JOINED DATE
// =====================================================

const getJoinedDate = (resident) => {

    if (resident?.createdAt) {

        try {

            return new Date(
                resident.createdAt
            ).toLocaleDateString('en-GB')

        } catch (error) {

            return '26-08-2026'

        }

    }

    return '26-08-2026'

}


// =====================================================
// OPEN EDIT RESIDENT
// =====================================================

const handleEdit = (resident) => {

    setEditResident({
        id: resident.id,
        fullName: resident.fullName || '',
        email: resident.email || '',
        mobile: resident.mobile || '',
        flatNumber: resident.flatNumber || '',
        meterNumber: resident.meterNumber || ''
    })

    setEditMessage('')

}


// =====================================================
// SAVE EDITED RESIDENT
// =====================================================

const handleEditSave = async (e) => {

    e.preventDefault()

    setEditMessage('')


    if (!editResident) {
        return
    }


    if (!editResident.fullName.trim()) {

        setEditMessage(
            'Full name is required.'
        )

        return
    }


    setEditLoading(true)


    try {

        const token =
            localStorage.getItem('adminToken')

        if (!token) {

            throw new Error(
                'Admin session not found. Please login again.'
            )
        }


        const response =
            await fetch(
                `/api/auth/resident/${editResident.id}`,
                {
                    method: 'PUT',

                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}`
                    },

                    body: JSON.stringify({

                        fullName:
                            editResident.fullName.trim(),

                        email:
                        editResident.email,

                        mobile:
                            editResident.mobile.trim(),

                        flatNumber:
                            editResident.flatNumber.trim(),

                        meterNumber:
                            editResident.meterNumber.trim()

                    })
                }
            )


        const data =
            await response.json()


        if (!response.ok) {

            throw new Error(
                data?.message ||
                'Unable to update resident.'
            )
        }


        // =================================================
        // UPDATE CURRENT TABLE
        // =================================================

        setResidents((currentResidents) =>
            currentResidents.map((resident) =>
                resident.id === editResident.id
                    ? {
                        ...resident,
                        ...data
                    }
                    : resident
            )
        )


        // =================================================
        // SUCCESS MESSAGE
        // =================================================

        setEditMessage(
            'Resident details updated successfully!'
        )


        // =================================================
        // CLOSE MODAL
        // =================================================

        setTimeout(() => {

            setEditResident(null)
            setEditMessage('')

        }, 1200)


    } catch (error) {

        console.error(
            'Update resident error:',
            error
        )


        setEditMessage(
            error.message ||
            'Something went wrong.'
        )

    } finally {

        setEditLoading(false)

    }

}


// =====================================================
// REMOVE RESIDENT
// =====================================================

const handleRemove = async (resident) => {

    const confirmed =
        window.confirm(
            `Are you sure you want to remove ${resident.fullName}?`
        )

    if (!confirmed) {
        return
    }


    try {

        const token =
            localStorage.getItem('adminToken')

        if (!token) {

            throw new Error(
                'Admin session not found. Please login again.'
            )
        }


        const response =
            await fetch(
                `/api/auth/resident/${resident.id}`,
                {
                    method: 'DELETE',

                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )


        const data =
            await response.json()


        if (!response.ok) {

            throw new Error(
                data?.message ||
                'Unable to remove resident'
            )
        }


        // =================================================
        // REMOVE FROM CURRENT UI
        // =================================================

        setResidents((currentResidents) =>
            currentResidents.filter(
                (item) =>
                    item.id !== resident.id
            )
        )


        alert(
            data?.message ||
            'Resident removed successfully'
        )


    } catch (error) {

        console.error(
            'Remove resident error:',
            error
        )


        alert(
            error.message ||
            'Unable to remove resident'
        )
    }
}


// =====================================================
// RESIDENTS CONTENT
// =====================================================

const residentsContent = (

    <>

        {/* =================================================
                TOP ACTIONS
            ================================================= */}

        <section className="directory-toolbar">

            <div className="household-count">

                {
                    residents.length
                }

                {' '}

                {residents.length === 1
                    ? 'household'
                    : 'households'}

            </div>


            <button
                className="add-resident-btn"
                onClick={() =>
                    navigate(
                        '/admin/residents/add'
                    )
                }
            >

                    <span>
                        +
                    </span>

                Add Resident

            </button>

        </section>


        {/* =================================================
                SEARCH + SORT
            ================================================= */}

        <section className="filter-row">

            <div className="search-box">

                    <span>
                        ⌕
                    </span>


                <input
                    type="text"
                    placeholder="Filter by name, house, email, or meter no."
                    value={search}
                    onChange={(e) =>
                        setSearch(
                            e.target.value
                        )
                    }
                />

            </div>


            <div className="sort-section">

                    <span>
                        Sort by
                    </span>


                <select
                    value={sortBy}
                    onChange={(e) =>
                        setSortBy(
                            e.target.value
                        )
                    }
                >

                    <option value="name">
                        Name
                    </option>

                    <option value="flat">
                        House / Unit
                    </option>

                    <option value="meter">
                        Meter No.
                    </option>

                </select>


                <button
                    className="sort-direction"
                    onClick={() =>
                        setAscending(
                            !ascending
                        )
                    }
                >

                    {
                        ascending
                            ? '↑ Asc'
                            : '↓ Desc'
                    }

                </button>

            </div>

        </section>


        {/* =================================================
                RESIDENT TABLE
            ================================================= */}

        <section className="residents-table-card">

            {loading ? (

                <div className="loading-state">
                    Loading residents...
                </div>

            ) : filteredResidents.length === 0 ? (

                <div className="empty-state">

                    <div className="empty-icon">
                        ♙
                    </div>

                    <h3>
                        No residents found
                    </h3>

                    <p>
                        {search
                            ? 'Try changing your search.'
                            : 'Add a new resident to your community.'}
                    </p>


                    {!search && (

                        <button
                            onClick={() =>
                                navigate(
                                    '/admin/residents/add'
                                )
                            }
                        >
                            Add Resident →
                        </button>

                    )}

                </div>

            ) : (

                <div className="table-wrapper">

                    <table>

                        <thead>

                        <tr>

                            <th>NAME</th>
                            <th>HOUSE / UNIT</th>
                            <th>EMAIL</th>
                            <th>PHONE</th>
                            <th>METER NO.</th>
                            <th>JOINED</th>
                            <th>STATUS</th>
                            <th>ACTION</th>

                        </tr>

                        </thead>


                        <tbody>

                        {filteredResidents.map(
                            (resident) => (

                                <tr
                                    key={
                                        resident.id
                                    }
                                >

                                    <td>

                                        <div className="resident-name">

                                            <div className="resident-avatar">

                                                {
                                                    getInitial(
                                                        resident.fullName
                                                    )
                                                }

                                            </div>

                                            <div>

                                                <strong>
                                                    {
                                                        resident.fullName ||
                                                        '-'
                                                    }
                                                </strong>

                                                <span>
                                                        {
                                                            resident.email ||
                                                            '-'
                                                        }
                                                    </span>

                                            </div>

                                        </div>

                                    </td>


                                    <td>
                                        {
                                            resident.flatNumber ||
                                            '-'
                                        }
                                    </td>


                                    <td>
                                        {
                                            resident.email ||
                                            '-'
                                        }
                                    </td>


                                    <td>
                                        {
                                            resident.mobile ||
                                            '-'
                                        }
                                    </td>


                                    <td>
                                        {
                                            resident.meterNumber ||
                                            '-'
                                        }
                                    </td>


                                    <td>
                                        {
                                            getJoinedDate(
                                                resident
                                            )
                                        }
                                    </td>


                                    <td>

                                            <span
                                                className={
                                                    resident.enabled
                                                        ? 'status active'
                                                        : 'status pending'
                                                }
                                            >

                                                <span>
                                                </span>

                                                {
                                                    resident.enabled
                                                        ? 'Active'
                                                        : 'Pending'
                                                }

                                            </span>

                                    </td>


                                    <td>

                                        <div className="action-buttons">

                                            <button
                                                className="edit-btn"
                                                onClick={() =>
                                                    handleEdit(
                                                        resident
                                                    )
                                                }
                                            >
                                                Edit
                                            </button>


                                            <button
                                                className="remove-btn"
                                                onClick={() =>
                                                    handleRemove(
                                                        resident
                                                    )
                                                }
                                            >
                                                Remove
                                            </button>

                                        </div>

                                    </td>

                                </tr>

                            )
                        )}

                        </tbody>

                    </table>

                </div>

            )}

        </section>


        {/* =================================================
                EDIT RESIDENT MODAL
            ================================================= */}

        {editResident && createPortal(

            <div className="edit-resident-modal-overlay">

                <div className="edit-resident-modal">

                    <div className="edit-resident-modal-header">

                        <div>

                            <p>
                                HOUSEHOLD MANAGEMENT
                            </p>

                            <h2>
                                Edit Resident
                            </h2>

                        </div>


                        <button
                            type="button"
                            className="edit-resident-modal-close"
                            onClick={() => {

                                if (editLoading) return

                                setEditResident(null)
                                setEditMessage('')

                            }}
                            disabled={editLoading}
                        >
                            ×
                        </button>

                    </div>


                    <form onSubmit={handleEditSave}>

                        <div className="edit-resident-input-group">

                            <label>
                                Full Name
                            </label>

                            <input
                                type="text"
                                value={
                                    editResident.fullName
                                }
                                onChange={(e) =>
                                    setEditResident({
                                        ...editResident,
                                        fullName:
                                        e.target.value
                                    })
                                }
                                placeholder="Enter full name"
                            />

                        </div>


                        <div className="edit-resident-input-group">

                            <label>
                                Email Address
                            </label>

                            <input
                                type="email"
                                value={
                                    editResident.email
                                }
                                disabled
                            />

                        </div>


                        <div className="edit-resident-input-group">

                            <label>
                                Phone Number
                            </label>

                            <input
                                type="text"
                                value={
                                    editResident.mobile
                                }
                                onChange={(e) =>
                                    setEditResident({
                                        ...editResident,
                                        mobile:
                                        e.target.value
                                    })
                                }
                                placeholder="Enter phone number"
                            />

                        </div>


                        <div className="edit-resident-input-group">

                            <label>
                                Flat / Unit Number
                            </label>

                            <input
                                type="text"
                                value={
                                    editResident.flatNumber
                                }
                                onChange={(e) =>
                                    setEditResident({
                                        ...editResident,
                                        flatNumber:
                                        e.target.value
                                    })
                                }
                                placeholder="Enter flat / unit number"
                            />

                        </div>


                        <div className="edit-resident-input-group">

                            <label>
                                Meter Number
                            </label>

                            <input
                                type="text"
                                value={
                                    editResident.meterNumber
                                }
                                onChange={(e) =>
                                    setEditResident({
                                        ...editResident,
                                        meterNumber:
                                        e.target.value
                                    })
                                }
                                placeholder="Enter meter number"
                            />

                        </div>


                        {editMessage && (

                            <p
                                className={
                                    editMessage.includes(
                                        'successfully'
                                    )
                                        ? 'edit-resident-success'
                                        : 'edit-resident-error'
                                }
                            >
                                {editMessage}
                            </p>

                        )}


                        <div className="edit-resident-modal-actions">

                            <button
                                type="button"
                                className="edit-resident-cancel-btn"
                                onClick={() => {

                                    if (editLoading) return

                                    setEditResident(null)
                                    setEditMessage('')

                                }}
                                disabled={editLoading}
                            >
                                Cancel
                            </button>


                            <button
                                type="submit"
                                className="edit-resident-save-btn"
                                disabled={editLoading}
                            >

                                {
                                    editLoading
                                        ? 'Saving...'
                                        : 'Save Changes'
                                }

                            </button>

                        </div>

                    </form>

                </div>

            </div>,

            document.body

        )}


        {/* =================================================
                SUMMARY
            ================================================= */}

        <section className="resident-summary">

            <div className="summary-card">

                    <span>
                        Total Households
                    </span>

                <strong>
                    {residents.length}
                </strong>

            </div>


            <div className="summary-card">

                    <span>
                        Active Residents
                    </span>

                <strong>
                    {activeResidents}
                </strong>

            </div>


            <div className="summary-card">

                    <span>
                        Pending Invitations
                    </span>

                <strong>
                    {pendingResidents}
                </strong>

            </div>

        </section>

    </>

)


// =====================================================
// EMBEDDED MODE
// =====================================================

if (embedded) {

    return (

        <div className="residents-embedded">

            {residentsContent}

        </div>

    )

}


// =====================================================
// STANDALONE MODE
// =====================================================

return (

    <div className="residents-page">

        <AdminSidebar />

        <main className="residents-main">

            {residentsContent}

        </main>

    </div>

)

}

export default Residents

