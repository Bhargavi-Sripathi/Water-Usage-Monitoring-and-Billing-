import { useEffect, useMemo, useState } from 'react'
import './BulkPurchases.css'

const API_BASE = ''

function BulkPurchases({ embedded = false }) {
    const [admin, setAdmin] = useState(null)
    const [communityId, setCommunityId] = useState(null)
    const [token, setToken] = useState('')
    const [purchases, setPurchases] = useState([])
    const [billingCycles, setBillingCycles] = useState([])

    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')

    const [search, setSearch] = useState('')
    const [cycleFilter, setCycleFilter] = useState('ALL')
    const [typeFilter, setTypeFilter] = useState('ALL')

    const [showModal, setShowModal] = useState(false)
    const [editingPurchase, setEditingPurchase] = useState(null)

    const [form, setForm] = useState({
        billingCycleId: '',
        purchaseType: 'TANKER',
        purchaseDate: '',
        volumeLiters: '',
        unitCost: '',
        supplierName: '',
        referenceNumber: '',
        notes: ''
    })

    // ============================================================
    // LOAD ADMIN
    // ============================================================

    useEffect(() => {
        const storedAdmin = localStorage.getItem('admin')
        const storedToken = localStorage.getItem('adminToken')

        if (!storedAdmin) {
            setError('Admin information not found.')
            setLoading(false)
            return
        }

        if (!storedToken) {
            setError('Admin session not found. Please sign in again.')
            setLoading(false)
            return
        }

        setToken(storedToken)

        try {
            const parsedAdmin = JSON.parse(storedAdmin)

            setAdmin(parsedAdmin)

            const id =
                parsedAdmin?.community?.id ||
                parsedAdmin?.communityId

            if (!id) {
                setError('Community information not found.')
                setLoading(false)
                return
            }

            setCommunityId(id)
        } catch (err) {
            console.error(err)
            setError('Unable to load admin information.')
            setLoading(false)
        }
    }, [])

    // ============================================================
    // LOAD DATA
    // ============================================================

    useEffect(() => {
        if (!communityId || !token) return

        loadData()
    }, [communityId, token])

    const loadData = async () => {
        setLoading(true)
        setError('')

        try {
            const [purchaseResponse, cycleResponse] = await Promise.all([
                fetch(
                    `${API_BASE}/api/bulk-water-purchases?communityId=${communityId}`,
                    {
                        headers: {
                            'Authorization': `Bearer ${token}`
                        }
                    }
                ),
                fetch(
                    `${API_BASE}/api/billing-cycles?communityId=${communityId}`,
                    {
                        headers: {
                            'Authorization': `Bearer ${token}`
                        }
                    }
                )
            ])

            if (!purchaseResponse.ok) {
                throw new Error('Unable to load bulk water purchases.')
            }

            if (!cycleResponse.ok) {
                throw new Error('Unable to load billing cycles.')
            }

            const purchaseData = await purchaseResponse.json()
            const cycleData = await cycleResponse.json()

            setPurchases(Array.isArray(purchaseData) ? purchaseData : [])
            setBillingCycles(Array.isArray(cycleData) ? cycleData : [])
        } catch (err) {
            console.error(err)
            setError(err.message || 'Unable to load bulk purchase data.')
        } finally {
            setLoading(false)
        }
    }

    // ============================================================
    // FORM HELPERS
    // ============================================================

    const handleFormChange = (e) => {
        const { name, value } = e.target

        setForm(prev => ({
            ...prev,
            [name]: value
        }))
    }

    const calculatedTotal = useMemo(() => {
        const volume = Number(form.volumeLiters || 0)
        const unitCost = Number(form.unitCost || 0)

        if (!volume || !unitCost) {
            return 0
        }

        return volume * unitCost
    }, [form.volumeLiters, form.unitCost])

    const formatCurrency = (value) => {
        const amount = Number(value || 0)

        return `₹${amount.toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}`
    }

    const formatNumber = (value) => {
        return Number(value || 0).toLocaleString('en-IN', {
            maximumFractionDigits: 2
        })
    }

    const formatDate = (date) => {
        if (!date) return '-'

        const parts = date.split('-')

        if (parts.length !== 3) {
            return date
        }

        return `${parts[2]}-${parts[1]}-${parts[0]}`
    }

    const getCycleName = (billingCycleId) => {
        if (!billingCycleId) return 'Unassigned'

        const cycle = billingCycles.find(
            item => Number(item.id) === Number(billingCycleId)
        )

        return cycle?.cycleName || 'Unknown Cycle'
    }

    // ============================================================
    // OPEN ADD MODAL
    // ============================================================

    const openAddModal = () => {
        setEditingPurchase(null)

        setForm({
            billingCycleId: '',
            purchaseType: 'TANKER',
            purchaseDate: new Date().toISOString().split('T')[0],
            volumeLiters: '',
            unitCost: '',
            supplierName: '',
            referenceNumber: '',
            notes: ''
        })

        setError('')
        setShowModal(true)
    }

    // ============================================================
    // OPEN EDIT MODAL
    // ============================================================

    const openEditModal = (purchase) => {
        setEditingPurchase(purchase)

        setForm({
            billingCycleId: purchase.billingCycle?.id
                ? String(purchase.billingCycle.id)
                : '',
            purchaseType: purchase.purchaseType || 'TANKER',
            purchaseDate: purchase.purchaseDate || '',
            volumeLiters: purchase.volumeLiters ?? '',
            unitCost: purchase.unitCost ?? '',
            supplierName: purchase.supplierName || '',
            referenceNumber: purchase.referenceNumber || '',
            notes: purchase.notes || ''
        })

        setError('')
        setShowModal(true)
    }

    // ============================================================
    // CLOSE MODAL
    // ============================================================

    const closeModal = () => {
        if (saving) return

        setShowModal(false)
        setEditingPurchase(null)
    }

    // ============================================================
    // SAVE PURCHASE
    // ============================================================

    const handleSubmit = async (e) => {
        e.preventDefault()

        if (!communityId) {
            alert('Community information not found.')
            return
        }

        if (!form.billingCycleId) {
            alert('Please select a billing cycle.')
            return
        }

        if (!form.purchaseDate) {
            alert('Please select a purchase date.')
            return
        }

        if (!form.volumeLiters || Number(form.volumeLiters) <= 0) {
            alert('Volume must be greater than zero.')
            return
        }

        if (
            form.unitCost === '' ||
            Number(form.unitCost) < 0
        ) {
            alert('Please enter a valid unit cost.')
            return
        }

        const payload = {
            communityId: Number(communityId),
            billingCycleId: Number(form.billingCycleId),
            purchaseType: form.purchaseType,
            purchaseDate: form.purchaseDate,
            volumeLiters: Number(form.volumeLiters),
            unitCost: Number(form.unitCost),
            supplierName: form.supplierName.trim(),
            referenceNumber: form.referenceNumber.trim(),
            notes: form.notes.trim()
        }

        setSaving(true)
        setError('')

        try {
            let response

            if (editingPurchase) {
                response = await fetch(
                    `${API_BASE}/api/bulk-water-purchases/${editingPurchase.id}?communityId=${communityId}`,
                    {
                        method: 'PUT',
                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify(payload)
                    }
                )
            } else {
                response = await fetch(
                    `${API_BASE}/api/bulk-water-purchases`,
                    {
                        method: 'POST',
                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify(payload)
                    }
                )
            }

            if (!response.ok) {
                const message = await response.text()

                throw new Error(
                    message ||
                    (
                        editingPurchase
                            ? 'Unable to update purchase.'
                            : 'Unable to create purchase.'
                    )
                )
            }

            await loadData()

            setShowModal(false)
            setEditingPurchase(null)

            alert(
                editingPurchase
                    ? 'Bulk water purchase updated successfully.'
                    : 'Bulk water purchase added successfully.'
            )
        } catch (err) {
            console.error(err)
            setError(err.message || 'Unable to save purchase.')
        } finally {
            setSaving(false)
        }
    }

    // ============================================================
    // DELETE PURCHASE
    // ============================================================

    const deletePurchase = async (purchase) => {
        if (!communityId) {
            alert('Community information not found.')
            return
        }

        const confirmed = window.confirm(
            `Are you sure you want to delete this ${purchase.purchaseType || 'water'} purchase?`
        )

        if (!confirmed) return

        try {
            const response = await fetch(
                `${API_BASE}/api/bulk-water-purchases/${purchase.id}?communityId=${communityId}`,
                {
                    method: 'DELETE',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                const message = await response.text()

                throw new Error(
                    message || 'Unable to delete purchase.'
                )
            }

            await loadData()

            alert('Bulk water purchase deleted successfully.')
        } catch (err) {
            console.error(err)

            alert(
                err.message ||
                'Unable to delete bulk water purchase.'
            )
        }
    }

    // ============================================================
    // FILTER PURCHASES
    // ============================================================

    const filteredPurchases = useMemo(() => {
        const searchValue = search.trim().toLowerCase()

        return purchases.filter(purchase => {
            const matchesCycle =
                cycleFilter === 'ALL' ||
                String(purchase.billingCycle?.id || '') ===
                String(cycleFilter)

            const matchesType =
                typeFilter === 'ALL' ||
                String(purchase.purchaseType || '').toUpperCase() ===
                typeFilter

            const searchableText = [
                purchase.purchaseType,
                purchase.supplierName,
                purchase.referenceNumber,
                purchase.notes,
                purchase.billingCycle?.cycleName
            ]
                .filter(Boolean)
                .join(' ')
                .toLowerCase()

            const matchesSearch =
                !searchValue ||
                searchableText.includes(searchValue)

            return (
                matchesCycle &&
                matchesType &&
                matchesSearch
            )
        })
    }, [
        purchases,
        search,
        cycleFilter,
        typeFilter
    ])

    // ============================================================
    // SUMMARY
    // ============================================================

    const summary = useMemo(() => {
        const totalPurchases = filteredPurchases.length

        const totalVolume = filteredPurchases.reduce(
            (sum, purchase) =>
                sum + Number(purchase.volumeLiters || 0),
            0
        )

        const totalCost = filteredPurchases.reduce(
            (sum, purchase) =>
                sum + Number(purchase.totalCost || 0),
            0
        )

        const averageCost =
            totalVolume > 0
                ? totalCost / totalVolume
                : 0

        return {
            totalPurchases,
            totalVolume,
            totalCost,
            averageCost
        }
    }, [filteredPurchases])

    // ============================================================
    // RENDER
    // ============================================================

    return (
        <div
            className={`bulk-purchases-page ${
                embedded
                    ? 'embedded-bulk-purchases-page'
                    : ''
            }`}
        >
            <main className="bulk-purchases-main">

                <div className="bulk-actions-row">
                    <button
                        className="add-purchase-btn"
                        onClick={openAddModal}
                    >
                        <span>＋</span>
                        Add Purchase
                    </button>
                </div>

                {/* =================================================
                    ERROR
                ================================================= */}

                {error && (
                    <div className="bulk-error-message">
                        {error}
                    </div>
                )}

                {/* =================================================
                    SUMMARY CARDS
                ================================================= */}

                <section className="bulk-summary-grid">

                    <div className="bulk-summary-card">
                        <div className="bulk-summary-icon purchase-icon">
                            ▤
                        </div>

                        <div>
                            <span>Total Purchases</span>

                            <strong>
                                {summary.totalPurchases}
                            </strong>

                            <small>
                                Recorded deliveries
                            </small>
                        </div>
                    </div>

                    <div className="bulk-summary-card">
                        <div className="bulk-summary-icon volume-icon">
                            💧
                        </div>

                        <div>
                            <span>Total Volume</span>

                            <strong>
                                {formatNumber(summary.totalVolume)} L
                            </strong>

                            <small>
                                Water procured
                            </small>
                        </div>
                    </div>

                    <div className="bulk-summary-card">
                        <div className="bulk-summary-icon cost-icon">
                            ₹
                        </div>

                        <div>
                            <span>Total Procurement Cost</span>

                            <strong>
                                {formatCurrency(summary.totalCost)}
                            </strong>

                            <small>
                                Tracked purchase expense
                            </small>
                        </div>
                    </div>

                    <div className="bulk-summary-card">
                        <div className="bulk-summary-icon average-icon">
                            %
                        </div>

                        <div>
                            <span>Average Cost / L</span>

                            <strong>
                                {formatCurrency(summary.averageCost)}
                            </strong>

                            <small>
                                Based on selected records
                            </small>
                        </div>
                    </div>

                </section>

                {/* =================================================
                    FILTERS
                ================================================= */}

                <section className="bulk-filter-card">

                    <div className="bulk-filter-group">
                        <label>
                            Billing Cycle
                        </label>

                        <select
                            value={cycleFilter}
                            onChange={(e) =>
                                setCycleFilter(e.target.value)
                            }
                        >
                            <option value="ALL">
                                All Billing Cycles
                            </option>

                            {billingCycles.map(cycle => (
                                <option
                                    key={cycle.id}
                                    value={cycle.id}
                                >
                                    {cycle.cycleName}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div className="bulk-filter-group">
                        <label>
                            Purchase Type
                        </label>

                        <select
                            value={typeFilter}
                            onChange={(e) =>
                                setTypeFilter(e.target.value)
                            }
                        >
                            <option value="ALL">
                                All Sources
                            </option>

                            <option value="TANKER">
                                Tanker
                            </option>

                            <option value="MUNICIPAL">
                                Municipal
                            </option>

                            <option value="OTHERS">
                                Others

                            </option>
                        </select>

                    </div>

                    <div className="bulk-search-group">
                        <label>
                            Search
                        </label>

                        <div className="bulk-search-box">
                            <span>⌕</span>

                            <input
                                type="text"
                                placeholder="Search supplier, reference..."
                                value={search}
                                onChange={(e) =>
                                    setSearch(e.target.value)
                                }
                            />
                        </div>
                    </div>

                    <button
                        className="clear-filter-btn"
                        onClick={() => {
                            setSearch('')
                            setCycleFilter('ALL')
                            setTypeFilter('ALL')
                        }}
                    >
                        Clear
                    </button>

                </section>

                {/* =================================================
                    PURCHASE TABLE
                ================================================= */}

                <section className="bulk-purchase-card">

                    <div className="bulk-section-heading">
                        <div>
                            <span>
                                PROCUREMENT HISTORY
                            </span>

                            <h2>
                                Bulk Water Purchase Log
                            </h2>

                            <p>
                                Community water purchases linked
                                to billing cycles.
                            </p>
                        </div>

                        <div className="record-count">
                            {filteredPurchases.length} Records
                        </div>
                    </div>

                    {loading ? (
                        <div className="bulk-loading">
                            Loading bulk purchases...
                        </div>
                    ) : filteredPurchases.length === 0 ? (
                        <div className="bulk-empty-state">
                            <div className="bulk-empty-icon">
                                💧
                            </div>

                            <h3>
                                No Bulk Purchases Found
                            </h3>

                            <p>
                                No purchase records match the
                                selected filters.
                            </p>

                            <button
                                className="empty-add-btn"
                                onClick={openAddModal}
                            >
                                ＋ Add First Purchase
                            </button>
                        </div>
                    ) : (
                        <div className="bulk-table-wrapper">

                            <table className="bulk-table">

                                <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Source</th>
                                    <th>Billing Cycle</th>
                                    <th>Supplier</th>
                                    <th>Volume</th>
                                    <th>Unit Cost</th>
                                    <th>Total Cost</th>
                                    <th>Reference</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredPurchases.map(purchase => (
                                    <tr key={purchase.id}>

                                        <td>
                                            <strong>
                                                {formatDate(
                                                    purchase.purchaseDate
                                                )}
                                            </strong>
                                        </td>

                                        <td>
                                            <span
                                                className={`purchase-type-badge ${
                                                    String(purchase.purchaseType || '').toUpperCase() === 'TANKER'
                                                        ? 'tanker-badge'
                                                        : String(purchase.purchaseType || '').toUpperCase() === 'MUNICIPAL'
                                                            ? 'municipal-badge'
                                                            : 'others-badge'
                                                }`}
                                            >
                                              {String(purchase.purchaseType || '').toUpperCase() === 'TANKER'
                                                  ? '🚚 Tanker'
                                                  : String(purchase.purchaseType || '').toUpperCase() === 'MUNICIPAL'
                                                      ? '🏛 Municipal'
                                                      : 'Other'}
                                            </span>
                                        </td>

                                        <td>
                                            <span className="cycle-badge">
                                                {getCycleName(
                                                    purchase.billingCycle?.id
                                                )}
                                            </span>
                                        </td>

                                        <td>
                                            <div className="supplier-cell">
                                                <strong>
                                                    {purchase.supplierName ||
                                                        'Not provided'}
                                                </strong>

                                                {purchase.notes && (
                                                    <small>
                                                        {purchase.notes}
                                                    </small>
                                                )}
                                            </div>
                                        </td>

                                        <td>
                                            <strong className="volume-value">
                                                {formatNumber(
                                                    purchase.volumeLiters
                                                )}{' '}
                                                L
                                            </strong>
                                        </td>

                                        <td>
                                            {formatCurrency(
                                                purchase.unitCost
                                            )}
                                            <small className="per-liter">
                                                / L
                                            </small>
                                        </td>

                                        <td>
                                            <strong className="cost-value">
                                                {formatCurrency(
                                                    purchase.totalCost
                                                )}
                                            </strong>
                                        </td>

                                        <td>
                                            <span className="reference-value">
                                                {purchase.referenceNumber ||
                                                    '—'}
                                            </span>
                                        </td>

                                        <td>
                                            <div className="bulk-actions">

                                                <button
                                                    className="bulk-edit-btn"
                                                    onClick={() =>
                                                        openEditModal(
                                                            purchase
                                                        )
                                                    }
                                                >
                                                    Edit
                                                </button>

                                                <button
                                                    className="bulk-delete-btn"
                                                    onClick={() =>
                                                        deletePurchase(
                                                            purchase
                                                        )
                                                    }
                                                >
                                                    Delete
                                                </button>

                                            </div>
                                        </td>

                                    </tr>
                                ))}
                                </tbody>

                            </table>

                        </div>
                    )}

                </section>

            </main>

            {/* =====================================================
                ADD / EDIT MODAL
            ===================================================== */}

            {showModal && (
                <div
                    className="bulk-modal-overlay"
                    onMouseDown={(e) => {
                        if (
                            e.target === e.currentTarget &&
                            !saving
                        ) {
                            closeModal()
                        }
                    }}
                >
                    <div className="bulk-modal">

                        <div className="bulk-modal-header">
                            <div>
                                <span>
                                    WATER PROCUREMENT
                                </span>

                                <h2>
                                    {editingPurchase
                                        ? 'Edit Bulk Water Purchase'
                                        : 'Record Bulk Water Purchase'}
                                </h2>

                                <p>
                                    Record community water
                                    procurement for billing.
                                </p>
                            </div>

                            <button
                                className="bulk-modal-close"
                                onClick={closeModal}
                                disabled={saving}
                            >
                                ×
                            </button>
                        </div>

                        <form onSubmit={handleSubmit}>

                            <div className="bulk-form-grid">

                                {/* BILLING CYCLE */}

                                <div className="bulk-form-field">
                                    <label>
                                        Billing Cycle *
                                    </label>

                                    <select
                                        name="billingCycleId"
                                        value={form.billingCycleId}
                                        onChange={handleFormChange}
                                        required
                                    >
                                        <option value="">
                                            Select Billing Cycle
                                        </option>

                                        {billingCycles.map(cycle => (
                                            <option
                                                key={cycle.id}
                                                value={cycle.id}
                                            >
                                                {cycle.cycleName}
                                                {cycle.status
                                                    ? ` • ${cycle.status}`
                                                    : ''}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                {/* PURCHASE TYPE */}

                                <div className="bulk-form-field">
                                    <label>
                                        Purchase Type *
                                    </label>

                                    <select
                                        name="purchaseType"
                                        value={form.purchaseType}
                                        onChange={handleFormChange}
                                        required
                                    >
                                        <option value="TANKER">
                                            🚚 Tanker
                                        </option>

                                        <option value="MUNICIPAL">
                                            🏛 Municipal
                                        </option>


                                        <option value="OTHERS">
                                            Other
                                        </option>
                                    </select>
                                </div>

                                {/* DATE */}

                                <div className="bulk-form-field">
                                    <label>
                                        Purchase Date *
                                    </label>

                                    <input
                                        type="date"
                                        name="purchaseDate"
                                        value={form.purchaseDate}
                                        onChange={handleFormChange}
                                        required
                                    />
                                </div>

                                {/* VOLUME */}

                                <div className="bulk-form-field">
                                    <label>
                                        Volume (Liters) *
                                    </label>

                                    <input
                                        type="number"
                                        name="volumeLiters"
                                        value={form.volumeLiters}
                                        onChange={handleFormChange}
                                        min="0.01"
                                        step="0.01"
                                        placeholder="e.g. 10000"
                                        required
                                    />

                                    <small>
                                        Example: 10,000 L
                                    </small>
                                </div>

                                {/* UNIT COST */}

                                <div className="bulk-form-field">
                                    <label>
                                        Unit Cost (₹ / Liter) *
                                    </label>

                                    <input
                                        type="number"
                                        name="unitCost"
                                        value={form.unitCost}
                                        onChange={handleFormChange}
                                        min="0"
                                        step="0.01"
                                        placeholder="e.g. 0.05"
                                        required
                                    />

                                    <small>
                                        Price per liter
                                    </small>
                                </div>

                                {/* TOTAL COST */}

                                <div className="bulk-total-cost-box">
                                    <span>
                                        Total Calculated Cost
                                    </span>

                                    <strong>
                                        {formatCurrency(
                                            calculatedTotal
                                        )}
                                    </strong>
                                </div>

                                {/* SUPPLIER */}

                                <div className="bulk-form-field full-width">
                                    <label>
                                        Supplier Name
                                    </label>

                                    <input
                                        type="text"
                                        name="supplierName"
                                        value={form.supplierName}
                                        onChange={handleFormChange}
                                        placeholder="e.g. ABC Water Suppliers"
                                    />
                                </div>

                                {/* REFERENCE */}

                                <div className="bulk-form-field full-width">
                                    <label>
                                        Reference Number
                                    </label>

                                    <input
                                        type="text"
                                        name="referenceNumber"
                                        value={form.referenceNumber}
                                        onChange={handleFormChange}
                                        placeholder="e.g. TANK-1001"
                                    />
                                </div>

                                {/* NOTES */}

                                <div className="bulk-form-field full-width">
                                    <label>
                                        Notes
                                    </label>

                                    <textarea
                                        name="notes"
                                        value={form.notes}
                                        onChange={handleFormChange}
                                        rows="3"
                                        placeholder="Optional remarks about the purchase..."
                                    />
                                </div>

                            </div>

                            <div className="bulk-modal-footer">

                                <button
                                    type="button"
                                    className="bulk-cancel-btn"
                                    onClick={closeModal}
                                    disabled={saving}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    className="bulk-save-btn"
                                    disabled={saving}
                                >
                                    {saving
                                        ? 'Saving...'
                                        : editingPurchase
                                            ? 'Update Purchase'
                                            : 'Save Purchase'}
                                </button>

                            </div>

                        </form>

                    </div>
                </div>
            )}

        </div>
    )
}

export default BulkPurchases