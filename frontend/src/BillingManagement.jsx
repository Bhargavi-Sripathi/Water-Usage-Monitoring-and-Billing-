import { useEffect, useState } from 'react'
import './BillingManagement.css'


function BillingManagement({ embedded = false }) {

    // =========================================================
    // ADMIN / COMMUNITY DETAILS
    // =========================================================

    const adminData = localStorage.getItem('admin')

    let admin = null

    try {
        admin = adminData
            ? JSON.parse(adminData)
            : null
    } catch {
        admin = null
    }

    const communityId = admin?.community?.id

    const token = localStorage.getItem('adminToken')
    // =========================================================
    // STATE
    // =========================================================

    const [billingCycles, setBillingCycles] = useState([])
    const [invoices, setInvoices] = useState([])
    const [payments, setPayments] = useState([])

    const [costDistributions, setCostDistributions] = useState([])

    const [selectedCycleId, setSelectedCycleId] = useState('')

    const [loading, setLoading] = useState(true)
    const [actionLoading, setActionLoading] = useState(false)

    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const [showCreateCycle, setShowCreateCycle] =
        useState(false)

    const [showInvoice, setShowInvoice] =
        useState(false)

    const [selectedInvoice, setSelectedInvoice] =
        useState(null)
    const [selectedInvoiceItems, setSelectedInvoiceItems] =
        useState([])
    const [tariffPlans, setTariffPlans] = useState([])
    const [baseWaterRate, setBaseWaterRate] =
        useState(5.00)

    const [showWaterRateModal, setShowWaterRateModal] =
        useState(false)

    const [waterRateInput, setWaterRateInput] =
        useState('5.00')

    const [waterRateLoading, setWaterRateLoading] =
        useState(false)
    // =========================================================
    // COST DISTRIBUTION STATE
    // =========================================================

    const [distributionLoading, setDistributionLoading] =
        useState(false)
    const [invoiceItemsMap, setInvoiceItemsMap] =
        useState({})

    // =========================================================
    // CREATE CYCLE FORM
    // =========================================================

    const [cycleForm, setCycleForm] = useState({
        cycleName: '',
        startDate: '',
        endDate: '',
        dueDate: ''
    })


    // =========================================================
    // FETCH BILLING CYCLES
    // =========================================================

    const fetchBillingCycles = async () => {

        if (!communityId) {
            setError('Community information not found.')
            setLoading(false)
            return
        }

        try {

            const response = await fetch(
                `/api/billing-cycles?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to fetch billing cycles.'
                )
            }

            const data = await response.json()

            setBillingCycles(data)

            if (data.length > 0) {

                const sortedCycles = [...data].sort(
                    (a, b) =>
                        new Date(b.startDate) -
                        new Date(a.startDate)
                )

                setSelectedCycleId(
                    sortedCycles[0].id.toString()
                )
            }

        } catch (err) {

            setError(err.message)

        }
    }


    // =========================================================
    // FETCH INVOICES
    // =========================================================

    const fetchInvoices = async () => {

        if (!communityId) return

        try {

            const response = await fetch(
                `/api/invoices?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to fetch invoices.'
                )
            }

            const data = await response.json()

            setInvoices(data)


// Fetch item details for each invoice
            const itemsMap = {}

            await Promise.all(
                data.map(async invoice => {

                    try {

                        const response = await fetch(
                            `/api/invoice-items/invoice/${invoice.id}?communityId=${communityId}`,
                            {
                                headers: {
                                    'Authorization': `Bearer ${token}`
                                }
                            }
                        )

                        if (response.ok) {

                            const items =
                                await response.json()

                            itemsMap[invoice.id] = items

                        }

                    } catch {

                        itemsMap[invoice.id] = []

                    }

                })
            )

            setInvoiceItemsMap(itemsMap)

        } catch (err) {

            setError(err.message)

        }
    }


    // =========================================================
    // FETCH PAYMENTS
    // =========================================================

    const fetchPayments = async () => {

        if (!communityId) return

        try {

            const response = await fetch(
                `/api/payments?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to fetch payments.'
                )
            }

            const data = await response.json()

            setPayments(data)

        } catch (err) {

            setError(err.message)

        }
    }



    // =========================================================
// FETCH BASE WATER RATE
// =========================================================

    const fetchBaseWaterRate = async () => {

        if (!communityId) return

        try {

            const response = await fetch(
                `/api/water-rate/${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to fetch base water rate.'
                )
            }

            const data =
                await response.json()

            const rate =
                Number(
                    data.baseWaterRate || 0
                )

            setBaseWaterRate(rate)
            setWaterRateInput(
                rate.toFixed(2)
            )

        } catch (err) {

            setError(err.message)

        }
    }


    // =========================================================
// UPDATE BASE WATER RATE
// =========================================================

    const handleUpdateBaseWaterRate = async (e) => {

        e.preventDefault()

        if (!communityId) {
            setError('Community information not found.')
            return
        }

        const rate =
            Number(waterRateInput)

        if (
            !Number.isFinite(rate) ||
            rate <= 0
        ) {
            setError(
                'Base water rate must be greater than zero.'
            )
            return
        }

        try {

            setWaterRateLoading(true)
            setError('')
            setSuccess('')

            const response = await fetch(
                `/api/water-rate/${communityId}`,
                {
                    method: 'PUT',

                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        baseWaterRate: rate
                    })
                }
            )

            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Failed to update base water rate.'
                )
            }

            const data =
                await response.json()

            const updatedRate =
                Number(
                    data.baseWaterRate
                )

            setBaseWaterRate(updatedRate)

            setWaterRateInput(
                updatedRate.toFixed(2)
            )

            setShowWaterRateModal(false)

            setSuccess(
                `Base water rate updated to ₹${updatedRate.toFixed(2)}/kL.`
            )

        } catch (err) {

            setError(err.message)

        } finally {

            setWaterRateLoading(false)
        }
    }

    // =========================================================
    // FETCH COST DISTRIBUTION
    // =========================================================

    const fetchCostDistribution = async (
        cycleId = selectedCycleId
    ) => {

        if (!communityId || !cycleId) {
            setCostDistributions([])
            return
        }

        try {

            const response = await fetch(
                `/api/cost-distributions?communityId=${communityId}&billingCycleId=${cycleId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {

                /*
                    If distribution has not yet been generated,
                    backend may return an error.
                    In that case simply show empty state.
                */

                setCostDistributions([])
                return
            }

            const data = await response.json()

            setCostDistributions(data)

        } catch {

            setCostDistributions([])

        }
    }


    // =========================================================
    // INITIAL LOAD
    // =========================================================

    useEffect(() => {

        const loadData = async () => {

            setLoading(true)

            await Promise.all([
                fetchBillingCycles(),
                fetchInvoices(),
                fetchPayments(),
                fetchBaseWaterRate()
            ])

            setLoading(false)
        }

        loadData()

    }, [communityId])


    // =========================================================
    // FETCH DISTRIBUTION WHEN CYCLE CHANGES
    // =========================================================

    useEffect(() => {

        if (selectedCycleId) {
            fetchCostDistribution(
                selectedCycleId
            )
        }

    }, [selectedCycleId])


    // =========================================================
    // CREATE BILLING CYCLE
    // =========================================================

    const handleCreateCycle = async (e) => {

        e.preventDefault()

        if (!communityId) {
            setError('Community information not found.')
            return
        }

        if (
            !cycleForm.cycleName ||
            !cycleForm.startDate ||
            !cycleForm.endDate ||
            !cycleForm.dueDate
        ) {
            setError(
                'Please fill all billing cycle fields.'
            )
            return
        }

        try {

            setActionLoading(true)
            setError('')
            setSuccess('')

            const response = await fetch(
                '/api/billing-cycles',
                {
                    method: 'POST',

                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        communityId: communityId,
                        cycleName: cycleForm.cycleName,
                        startDate: cycleForm.startDate,
                        endDate: cycleForm.endDate,
                        dueDate: cycleForm.dueDate
                    })
                }
            )

            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Failed to create billing cycle.'
                )
            }

            setCycleForm({
                cycleName: '',
                startDate: '',
                endDate: '',
                dueDate: ''
            })

            setShowCreateCycle(false)

            await fetchBillingCycles()

            setSuccess(
                'Billing cycle created successfully.'
            )

        } catch (err) {

            setError(err.message)

        } finally {

            setActionLoading(false)
        }
    }


    // =========================================================
    // FINALIZE BILLING CYCLE
    // =========================================================

    const handleFinalizeCycle = async () => {

        if (!communityId || !selectedCycleId) {
            setError(
                'Please select a billing cycle first.'
            )
            return
        }

        if (!window.confirm(
            'Are you sure you want to finalize this billing cycle?'
        )) {
            return
        }

        try {

            setActionLoading(true)
            setError('')
            setSuccess('')

            const response = await fetch(
                `/api/billing-cycles/${selectedCycleId}/finalize?communityId=${communityId}`,
                {
                    method: 'PUT',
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
                    'Failed to finalize billing cycle.'
                )
            }

            await fetchBillingCycles()

            setSuccess(
                'Billing cycle finalized successfully.'
            )

        } catch (err) {

            setError(err.message)

        } finally {

            setActionLoading(false)
        }
    }


    // =========================================================
    // ARCHIVE BILLING CYCLE
    // =========================================================

    const handleArchiveCycle = async () => {

        if (!communityId || !selectedCycleId) {
            setError(
                'Please select a billing cycle first.'
            )
            return
        }

        if (!window.confirm(
            'Are you sure you want to archive this billing cycle?'
        )) {
            return
        }

        try {

            setActionLoading(true)
            setError('')
            setSuccess('')

            const response = await fetch(
                `/api/billing-cycles/${selectedCycleId}/archive?communityId=${communityId}`,
                {
                    method: 'PUT',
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
                    'Failed to archive billing cycle.'
                )
            }

            await fetchBillingCycles()

            setSuccess(
                'Billing cycle archived successfully.'
            )

        } catch (err) {

            setError(err.message)

        } finally {

            setActionLoading(false)
        }
    }


    // =========================================================
    // GENERATE INVOICES
    // =========================================================

    const handleGenerateInvoices = async () => {

        if (!communityId || !selectedCycleId) {
            setError(
                'Please select a billing cycle first.'
            )
            return
        }

        try {

            setActionLoading(true)
            setError('')
            setSuccess('')

            const response = await fetch(
                '/api/invoices/generate',
                {
                    method: 'POST',

                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        communityId: communityId,
                        billingCycleId:
                            Number(selectedCycleId)
                    })
                }
            )

            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Failed to generate invoices.'
                )
            }

            const generatedInvoices =
                await response.json()

            await fetchInvoices()

            setSuccess(
                `${generatedInvoices.length} invoice(s) generated successfully.`
            )

        } catch (err) {

            setError(err.message)

        } finally {

            setActionLoading(false)
        }
    }


    // =========================================================
    // VIEW INVOICE
    // =========================================================

    const handleViewInvoice = async (invoiceId) => {

        try {

            setError('')

            // =====================================================
            // FETCH INVOICE
            // =====================================================

            const invoiceResponse = await fetch(
                `/api/invoices/${invoiceId}?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!invoiceResponse.ok) {
                throw new Error(
                    'Failed to fetch invoice details.'
                )
            }

            const invoiceData =
                await invoiceResponse.json()


            // =====================================================
            // FETCH EXISTING INVOICE ITEMS
            // =====================================================

            const itemsResponse = await fetch(
                `/api/invoice-items/invoice/${invoiceId}?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            let itemsData = []

            if (itemsResponse.ok) {

                itemsData =
                    await itemsResponse.json()

            }


            // =====================================================
            // FETCH TARIFF PLANS
            // =====================================================

            const tariffResponse = await fetch(
                `/api/tariff-plans?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            let tariffData = []

            if (tariffResponse.ok) {

                tariffData =
                    await tariffResponse.json()

            }


            setTariffPlans(tariffData || [])

            setSelectedInvoice(invoiceData)

            setSelectedInvoiceItems(
                itemsData || []
            )

            setShowInvoice(true)

        } catch (err) {

            setError(err.message)

        }
    }

// =========================================================
// DOWNLOAD INVOICE PDF
// =========================================================

    const handleDownloadInvoicePdf = async () => {

        if (!selectedInvoice?.id) {
            setError('Invoice information not found.')
            return
        }

        try {
            setError('')

            const response = await fetch(
                `/api/invoices/${selectedInvoice.id}/pdf?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                const message = await response.text()

                throw new Error(
                    message ||
                    'Failed to download invoice PDF.'
                )
            }

            const blob = await response.blob()

            const url = window.URL.createObjectURL(blob)

            const link = document.createElement('a')

            link.href = url

            const status =
                String(
                    selectedInvoice.status || ''
                ).toUpperCase() === 'PAID'
                    ? 'PAID'
                    : 'UNPAID'

            link.download =
                `${selectedInvoice.invoiceNumber}_${status}.pdf`

            document.body.appendChild(link)

            link.click()

            document.body.removeChild(link)

            window.URL.revokeObjectURL(url)

        } catch (err) {

            console.error(
                'Invoice PDF Download Error:',
                err
            )

            setError(
                err.message ||
                'Unable to download invoice PDF.'
            )
        }
    }

    // =========================================================
    // GENERATE COST DISTRIBUTION
    // =========================================================

    const handleGenerateDistribution = async () => {

        if (!communityId || !selectedCycleId) {

            setError(
                'Please select a billing cycle first.'
            )

            return
        }


        try {

            setDistributionLoading(true)

            setError('')
            setSuccess('')


            const response = await fetch(
                '/api/cost-distributions/generate',
                {
                    method: 'POST',

                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type':
                            'application/json'
                    },

                    body: JSON.stringify({

                        communityId:
                            Number(communityId),

                        billingCycleId:
                            Number(selectedCycleId)

                    })
                }
            )


            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Failed to generate cost distribution.'
                )
            }


            const data =
                await response.json()


            setCostDistributions(data)


            setSuccess(
                'Cost distribution generated successfully.'
            )


        } catch (err) {

            setError(err.message)

        } finally {

            setDistributionLoading(false)
        }
    }


    // =========================================================
    // FORMAT CURRENCY
    // =========================================================

    const formatCurrency = (amount) => {

        const value = Number(amount || 0)

        return `₹${value.toLocaleString('en-IN', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}`
    }


    // =========================================================
    // FORMAT DATE
    // =========================================================

    const formatDate = (date) => {

        if (!date) return '-'

        return new Date(date).toLocaleDateString(
            'en-IN',
            {
                day: '2-digit',
                month: 'short',
                year: 'numeric'
            }
        )
    }


    // =========================================================
    // SELECTED CYCLE
    // =========================================================

    const selectedCycle =
        billingCycles.find(
            cycle =>
                cycle.id.toString() ===
                selectedCycleId
        )


    // =========================================================
    // COST DISTRIBUTION TOTALS
    // =========================================================

    const totalDistributedCost =
        costDistributions.reduce(
            (sum, distribution) =>
                sum +
                Number(
                    distribution.allocatedCost || 0
                ),
            0
        )


    const totalDistributedConsumption =
        costDistributions.reduce(
            (sum, distribution) =>
                sum +
                Number(
                    distribution.consumptionKl || 0
                ),
            0
        )


    const meteredHouseholds =
        costDistributions.filter(
            distribution =>
                distribution.distributionMethod ===
                'METERED'
        ).length


    const areaBasedHouseholds =
        costDistributions.filter(
            distribution =>
                distribution.distributionMethod ===
                'AREA_BASED'
        ).length


    // =========================================================
    // FILTER INVOICES BY SELECTED CYCLE
    // =========================================================

    const selectedInvoices =
        selectedCycleId
            ? invoices.filter(
                invoice =>
                    invoice.billingCycle?.id?.toString() ===
                    selectedCycleId
            )
            : invoices


    // =========================================================
    // BILLING SUMMARY
    // =========================================================

    const totalBilled =
        selectedInvoices.reduce(
            (sum, invoice) =>
                sum +
                Number(invoice.totalAmount || 0),
            0
        )


    const totalPaid =
        selectedInvoices.reduce(
            (sum, invoice) => {

                if (
                    invoice?.status?.toUpperCase() === 'PAID'
                ) {
                    return sum +
                        Number(invoice.totalAmount || 0)
                }

                return sum
            },
            0
        )


    const outstanding =
        Math.max(
            totalBilled - totalPaid,
            0
        )


    const totalInvoices =
        selectedInvoices.length


    // =========================================================
    // PAYMENT STATUS
    // =========================================================

    const getInvoicePaidAmount = (invoice) => {
        if (invoice?.status?.toUpperCase() === 'PAID') {
            return Number(invoice.totalAmount || 0)
        }

        return payments
            .filter(payment => payment.invoice?.id === invoice?.id)
            .reduce(
                (sum, payment) =>
                    sum + Number(payment.amount || 0),
                0
            )
    }


    const getInvoiceRemaining = (invoice) => {

        if (
            invoice?.status?.toUpperCase() === 'PAID'
        ) {
            return 0
        }

        return Number(invoice?.totalAmount || 0)
    }


    // =========================================================
    // PAYMENT DELAY / OVERDUE
    // =========================================================

    const getPaymentDelayDays = (invoice) => {

        const remaining =
            getInvoiceRemaining(invoice)

        if (
            remaining <= 0 ||
            !invoice.dueDate
        ) {
            return 0
        }

        const today = new Date()

        today.setHours(
            0,
            0,
            0,
            0
        )

        const dueDate =
            new Date(`${invoice.dueDate}T00:00:00`)

        dueDate.setHours(
            0,
            0,
            0,
            0
        )

        const difference =
            today.getTime() -
            dueDate.getTime()

        if (difference <= 0) {
            return 0
        }

        return Math.floor(
            difference /
            (1000 * 60 * 60 * 24)
        )
    }


    const overdueInvoices =
        selectedInvoices.filter(
            invoice =>
                getPaymentDelayDays(invoice) > 0 &&
                getInvoiceRemaining(invoice) > 0
        )


    const overdueAmount =
        overdueInvoices.reduce(
            (sum, invoice) =>
                sum +
                getInvoiceRemaining(invoice),
            0
        )


    // =========================================================
    // LOADING
    // =========================================================

    if (loading) {

        return (
            <div
                className={`billing-page ${
                    embedded
                        ? 'embedded-billing-page'
                        : ''
                }`}
            >

                <div className="billing-loading">

                    <div className="billing-spinner">
                    </div>

                    <p>
                        Loading billing information...
                    </p>

                </div>

            </div>
        )
    }


    // =========================================================
    // MAIN PAGE
    // =========================================================

    return (

        <div
            className={`billing-page ${
                embedded
                    ? 'embedded-billing-page'
                    : ''
            }`}
        >

            <div className="billing-actions-row">

                <button
                    className="create-cycle-btn"
                    onClick={() =>
                        setShowCreateCycle(true)
                    }
                >
                    + Create Billing Cycle
                </button>


                <button
                    className="base-water-rate-btn"
                    onClick={() => {
                        setWaterRateInput(
                            baseWaterRate.toFixed(2)
                        )
                        setShowWaterRateModal(true)
                    }}
                >
                    Base Water Rate: ₹{baseWaterRate.toFixed(2)}/kL
                </button>

            </div>


            {/* =================================================
                SUCCESS / ERROR
            ================================================= */}

            {success && (

                <div className="billing-message success-message">
                    ✓ {success}
                </div>

            )}

            {error && (

                <div className="billing-message error-message">
                    ⚠ {error}
                </div>

            )}


            {/* =================================================
                BILLING STATISTICS
            ================================================= */}

            <div className="billing-stats">

                <div className="billing-stat-card">

                    <div className="billing-stat-icon">
                        ₹
                    </div>

                    <span>
                        Total Billed
                    </span>

                    <strong>
                        {formatCurrency(totalBilled)}
                    </strong>

                </div>


                <div className="billing-stat-card">

                    <div className="billing-stat-icon">
                        ✓
                    </div>

                    <span>
                        Total Paid
                    </span>

                    <strong>
                        {formatCurrency(totalPaid)}
                    </strong>

                </div>


                <div className="billing-stat-card">

                    <div className="billing-stat-icon">
                        ⏳
                    </div>

                    <span>
                        Outstanding
                    </span>

                    <strong>
                        {formatCurrency(outstanding)}
                    </strong>

                </div>


                <div className="billing-stat-card">

                    <div className="billing-stat-icon">
                        #
                    </div>

                    <span>
                        Total Invoices
                    </span>

                    <strong>
                        {totalInvoices}
                    </strong>

                </div>

            </div>


            {/* =================================================
                CURRENT BILLING CYCLE
            ================================================= */}

            <section className="billing-section">

                <div className="billing-section-heading">

                    <div>

                        <span>
                            CURRENT CYCLE
                        </span>

                        <h3>
                            Billing Cycle
                        </h3>

                    </div>

                </div>


                {selectedCycle ? (

                    <div className="current-cycle-card">

                        <div className="cycle-info-item">

                            <span>
                                Cycle Name
                            </span>

                            <strong>
                                {selectedCycle.cycleName}
                            </strong>

                        </div>


                        <div className="cycle-info-item">

                            <span>
                                Start Date
                            </span>

                            <strong>
                                {formatDate(
                                    selectedCycle.startDate
                                )}
                            </strong>

                        </div>


                        <div className="cycle-info-item">

                            <span>
                                End Date
                            </span>

                            <strong>
                                {formatDate(
                                    selectedCycle.endDate
                                )}
                            </strong>

                        </div>


                        <div className="cycle-info-item">

                            <span>
                                Due Date
                            </span>

                            <strong>
                                {formatDate(
                                    selectedCycle.dueDate
                                )}
                            </strong>

                        </div>


                        <div className="cycle-info-item">

                            <span>
                                Status
                            </span>

                            <strong
                                className={`cycle-status ${
                                    selectedCycle.status
                                        ?.toLowerCase()
                                }`}
                            >
                                {selectedCycle.status}
                            </strong>

                        </div>

                    </div>

                ) : (

                    <div className="empty-billing-state">

                        <h3>
                            No Billing Cycle
                        </h3>

                        <p>
                            Create a billing cycle to
                            start billing.
                        </p>

                    </div>

                )}


                {billingCycles.length > 0 && (

                    <div className="cycle-selector-row">

                        <label>
                            Select Billing Cycle
                        </label>

                        <select
                            value={selectedCycleId}
                            onChange={e =>
                                setSelectedCycleId(
                                    e.target.value
                                )
                            }
                        >

                            {billingCycles.map(
                                cycle => (

                                    <option
                                        key={cycle.id}
                                        value={cycle.id}
                                    >
                                        {cycle.cycleName}
                                    </option>

                                )
                            )}

                        </select>


                        <button
                            className="generate-invoice-btn"
                            onClick={
                                handleGenerateInvoices
                            }
                            disabled={
                                actionLoading ||
                                !selectedCycleId
                            }
                        >
                            {actionLoading
                                ? 'Generating...'
                                : 'Generate Invoices'}
                        </button>


                        {selectedCycle?.status === 'OPEN' && (

                            <button
                                className="cycle-action-btn finalize-btn"
                                onClick={
                                    handleFinalizeCycle
                                }
                                disabled={
                                    actionLoading
                                }
                            >
                                Finalize
                            </button>

                        )}


                        {selectedCycle?.status === 'FINALIZED' && (

                            <button
                                className="cycle-action-btn archive-btn"
                                onClick={
                                    handleArchiveCycle
                                }
                                disabled={
                                    actionLoading
                                }
                            >
                                Archive
                            </button>

                        )}

                    </div>

                )}

            </section>


            {/* =================================================
                COST DISTRIBUTION
            ================================================= */}

            <section className="billing-section">

                <div className="billing-section-heading cost-distribution-heading">

                    <div>

                        <span>
                            COST ALLOCATION
                        </span>

                        <h3>
                            Cost Distribution
                        </h3>

                        <p>
                            Distribute bulk water purchase costs
                            across community households.
                        </p>

                    </div>


                    <button
                        className="generate-distribution-btn"
                        onClick={
                            handleGenerateDistribution
                        }
                        disabled={
                            distributionLoading ||
                            !selectedCycleId
                        }
                    >
                        {distributionLoading
                            ? 'Generating...'
                            : 'Generate Distribution'}
                    </button>

                </div>


                <div className="distribution-summary-grid">

                    <div className="distribution-summary-card">

                        <span>
                            Total Distributed
                        </span>

                        <strong>
                            {formatCurrency(
                                totalDistributedCost
                            )}
                        </strong>

                    </div>


                    <div className="distribution-summary-card">

                        <span>
                            Metered Households
                        </span>

                        <strong>
                            {meteredHouseholds}
                        </strong>

                    </div>


                    <div className="distribution-summary-card">

                        <span>
                            Area-Based Households
                        </span>

                        <strong>
                            {areaBasedHouseholds}
                        </strong>

                    </div>


                    <div className="distribution-summary-card">

                        <span>
                            Total Consumption
                        </span>

                        <strong>
                            {totalDistributedConsumption.toLocaleString(
                                'en-IN',
                                {
                                    maximumFractionDigits: 2
                                }
                            )}{' '}
                            kL
                        </strong>

                    </div>

                </div>


                {costDistributions.length === 0 ? (

                    <div className="empty-billing-state">

                        <h3>
                            No Cost Distribution
                        </h3>

                        <p>
                            Add bulk water purchases and generate
                            the cost distribution for this cycle.
                        </p>

                    </div>

                ) : (

                    <div className="billing-table-wrapper">

                        <table className="billing-table distribution-table">

                            <thead>

                            <tr>

                                <th>
                                    Resident
                                </th>

                                <th>
                                    Flat
                                </th>

                                <th>
                                    Consumption
                                </th>

                                <th>
                                    Method
                                </th>

                                <th>
                                    Area
                                </th>

                                <th>
                                    Allocated Cost
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {costDistributions.map(
                                distribution => {

                                    const resident =
                                        distribution.user

                                    return (

                                        <tr
                                            key={
                                                distribution.id
                                            }
                                        >

                                            <td>

                                                <strong>
                                                    {
                                                        resident?.fullName ||
                                                        'Resident'
                                                    }
                                                </strong>

                                            </td>


                                            <td>
                                                {
                                                    resident?.flatNumber ||
                                                    '-'
                                                }
                                            </td>


                                            <td>
                                                {
                                                    Number(
                                                        distribution.consumptionKl ||
                                                        0
                                                    ).toLocaleString(
                                                        'en-IN',
                                                        {
                                                            maximumFractionDigits: 2
                                                        }
                                                    )
                                                }{' '}
                                                kL
                                            </td>


                                            <td>

                                                <span
                                                    className={`distribution-method ${
                                                        distribution.distributionMethod
                                                            ?.toLowerCase()
                                                    }`}
                                                >
                                                    {
                                                        distribution.distributionMethod
                                                    }
                                                </span>

                                            </td>


                                            <td>
                                                {distribution.areaSqft
                                                    ? `${Number(
                                                        distribution.areaSqft
                                                    ).toLocaleString(
                                                        'en-IN'
                                                    )} sq.ft`
                                                    : '-'}
                                            </td>


                                            <td>

                                                <strong className="allocated-cost">
                                                    {formatCurrency(
                                                        distribution.allocatedCost
                                                    )}
                                                </strong>

                                            </td>

                                        </tr>

                                    )
                                }
                            )}

                            </tbody>

                        </table>

                    </div>

                )}

            </section>


            {/* =================================================
                INVOICES
            ================================================= */}

            <section className="billing-section">

                <div className="billing-section-heading">

                    <div>

                        <span>
                            INVOICES
                        </span>

                        <h3>
                            {selectedCycle
                                ? `${selectedCycle.cycleName} Invoices`
                                : 'Invoices'}
                        </h3>

                    </div>

                </div>


                {selectedInvoices.length === 0 ? (

                    <div className="empty-billing-state">

                        <h3>
                            No Invoices
                        </h3>

                        <p>
                            Generate bills for the selected
                            billing cycle to see invoices here.
                        </p>

                    </div>

                ) : (

                    <div className="billing-table-wrapper">

                        <table className="billing-table invoice-table">

                            <thead>

                            <tr>

                                <th>
                                    Invoice
                                </th>

                                <th>
                                    Resident
                                </th>

                                <th>
                                    Flat
                                </th>

                                <th>
                                    Consumption
                                </th>

                                <th>
                                    Water Charge
                                </th>

                                <th>
                                    Community Water Cost
                                </th>

                                <th>
                                    Late Fee
                                </th>

                                <th>
                                    Total
                                </th>

                                <th>
                                    Status
                                </th>

                                <th>
                                    Action
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {selectedInvoices.map(
                                invoice => {

                                    const paid =
                                        getInvoicePaidAmount(invoice)
                                    const remaining =
                                        getInvoiceRemaining(
                                            invoice
                                        )

                                    const residentName =
                                        invoice.user
                                            ?.fullName ||
                                        'Resident'

                                    return (

                                        <tr
                                            key={invoice.id}
                                        >

                                            <td>

                                                <strong>
                                                    {
                                                        invoice.invoiceNumber
                                                    }
                                                </strong>

                                            </td>


                                            <td>
                                                {residentName}
                                            </td>


                                            <td>
                                                {
                                                    invoice.flatNumber ||
                                                    invoice.user
                                                        ?.flatNumber ||
                                                    '-'
                                                }
                                            </td>


                                            <td>
                                                {
                                                    invoice.consumptionKl
                                                }
                                                {' '}kL
                                            </td>


                                            <td>
                                                {formatCurrency(
                                                    invoice.waterCharge
                                                )}
                                            </td>


                                            <td>
                                                {formatCurrency(
                                                    invoice.sharedAreaCharge
                                                )}
                                            </td>

                                            <td>

                                                {formatCurrency(
                                                    invoice.status?.toUpperCase() === 'PAID'
                                                        ? 0
                                                        : (
                                                            invoiceItemsMap[invoice.id]
                                                                ?.find(
                                                                    item =>
                                                                        item.itemType === 'LATE_FEE'
                                                                )
                                                                ?.amount || 0
                                                        )
                                                )}

                                            </td>

                                            <td>

                                                <strong>
                                                    {formatCurrency(
                                                        invoice.totalAmount
                                                    )}
                                                </strong>

                                            </td>

                                            <td>
<span
    className={`table-status ${
        invoice.status?.toUpperCase() === 'PAID'
            ? 'paid'
            : 'unpaid'
    }`}
>
    {invoice.status?.toUpperCase() === 'PAID'
        ? 'PAID'
        : 'UNPAID'}
</span>

                                            </td>


                                            <td>

                                                <button
                                                    className="view-invoice-btn"
                                                    onClick={() =>
                                                        handleViewInvoice(
                                                            invoice.id
                                                        )
                                                    }
                                                >
                                                    View
                                                </button>

                                            </td>

                                        </tr>

                                    )
                                }
                            )}

                            </tbody>

                        </table>

                    </div>

                )}

            </section>


            {/* =================================================
                PAYMENT DELAY / OVERDUE PAYMENTS
            ================================================= */}

            <section className="billing-section payment-delay-section">

                <div className="billing-section-heading payment-delay-heading">

                    <div>

                        <span>
                            PAYMENT DELAY
                        </span>

                        <h3>
                            Overdue Payments
                        </h3>

                        <p>
                            Track unpaid invoices that have crossed their due date.
                        </p>

                    </div>

                </div>


                <div className="payment-delay-summary">

                    <div className="delay-summary-card">

                        <div className="delay-summary-icon">
                            !
                        </div>

                        <div>

                            <span>
                                Overdue Bills
                            </span>

                            <strong>
                                {overdueInvoices.length}
                            </strong>

                        </div>

                    </div>


                    <div className="delay-summary-card">

                        <div className="delay-summary-icon">
                            ₹
                        </div>

                        <div>

                            <span>
                                Overdue Amount
                            </span>

                            <strong>
                                {formatCurrency(
                                    overdueAmount
                                )}
                            </strong>

                        </div>

                    </div>

                </div>


                {overdueInvoices.length === 0 ? (

                    <div className="payment-delay-empty">

                        <div className="payment-delay-empty-icon">
                            ✓
                        </div>

                        <h3>
                            No Payment Delays
                        </h3>

                        <p>
                            There are no overdue payments
                            for the selected billing cycle.
                        </p>

                    </div>

                ) : (

                    <div className="billing-table-wrapper payment-delay-table-wrapper">

                        <table className="billing-table payment-delay-table">

                            <thead>

                            <tr>

                                <th>
                                    Resident
                                </th>

                                <th>
                                    Flat
                                </th>

                                <th>
                                    Invoice
                                </th>

                                <th>
                                    Due Date
                                </th>

                                <th>
                                    Total
                                </th>

                                <th>
                                    Remaining
                                </th>

                                <th>
                                    Delay
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {overdueInvoices.map(
                                invoice => {

                                    const paid =
                                        getInvoicePaidAmount(invoice)

                                    const remaining =
                                        getInvoiceRemaining(
                                            invoice
                                        )

                                    const delayDays =
                                        getPaymentDelayDays(
                                            invoice
                                        )

                                    const residentName =
                                        invoice.user
                                            ?.fullName ||
                                        'Resident'

                                    return (

                                        <tr
                                            key={invoice.id}
                                        >

                                            <td>
                                                <strong>
                                                    {residentName}
                                                </strong>
                                            </td>


                                            <td>
                                                {
                                                    invoice.flatNumber ||
                                                    invoice.user
                                                        ?.flatNumber ||
                                                    '-'
                                                }
                                            </td>


                                            <td>
                                                {
                                                    invoice.invoiceNumber
                                                }
                                            </td>


                                            <td>
                                                {formatDate(
                                                    invoice.dueDate
                                                )}
                                            </td>


                                            <td>
                                                {formatCurrency(
                                                    invoice.totalAmount
                                                )}
                                            </td>


                                            <td>

                                                <strong>
                                                    {formatCurrency(
                                                        remaining
                                                    )}
                                                </strong>

                                                {paid > 0 && (

                                                    <small className="delay-paid-amount">
                                                        Paid{' '}
                                                        {formatCurrency(
                                                            paid
                                                        )}
                                                    </small>

                                                )}

                                            </td>


                                            <td>

                                                <span className="delay-badge">

                                                    {delayDays}{' '}

                                                    {delayDays === 1
                                                        ? 'Day'
                                                        : 'Days'}

                                                </span>

                                            </td>

                                        </tr>

                                    )
                                }
                            )}

                            </tbody>

                        </table>

                    </div>

                )}

            </section>


            {/* =================================================
                CREATE BILLING CYCLE MODAL
            ================================================= */}

            {showCreateCycle && (

                <div className="billing-modal-overlay">

                    <div className="billing-modal">

                        <div className="billing-modal-header">

                            <div>

                                <span>
                                    BILLING CYCLE
                                </span>

                                <h3>
                                    Create Billing Cycle
                                </h3>

                            </div>


                            <button
                                className="billing-modal-close"
                                onClick={() =>
                                    setShowCreateCycle(false)
                                }
                            >
                                ×
                            </button>

                        </div>


                        <form
                            onSubmit={
                                handleCreateCycle
                            }
                        >

                            <label>
                                Cycle Name
                            </label>

                            <input
                                type="text"
                                value={
                                    cycleForm.cycleName
                                }
                                onChange={e =>
                                    setCycleForm({
                                        ...cycleForm,
                                        cycleName:
                                        e.target.value
                                    })
                                }
                                placeholder="e.g. September 2026"
                            />

                            <div className="billing-cycle-date-row">

                                <div className="billing-cycle-date-field">

                                    <label>
                                        Start Date
                                    </label>

                                    <input
                                        type="date"
                                        value={
                                            cycleForm.startDate
                                        }
                                        onChange={e =>
                                            setCycleForm({
                                                ...cycleForm,
                                                startDate:
                                                e.target.value
                                            })
                                        }
                                    />

                                </div>


                                <div className="billing-cycle-date-field">

                                    <label>
                                        End Date
                                    </label>

                                    <input
                                        type="date"
                                        value={
                                            cycleForm.endDate
                                        }
                                        onChange={e =>
                                            setCycleForm({
                                                ...cycleForm,
                                                endDate:
                                                e.target.value
                                            })
                                        }
                                    />

                                </div>

                            </div>



                            <div className="billing-due-date">

                                <label>
                                    Due Date
                                </label>

                                <input
                                    type="date"
                                    value={
                                        cycleForm.dueDate
                                    }
                                    onChange={e =>
                                        setCycleForm({
                                            ...cycleForm,
                                            dueDate:
                                            e.target.value
                                        })
                                    }
                                />

                            </div>


                            <div className="billing-modal-actions">

                                <button
                                    type="button"
                                    className="billing-cancel-btn"
                                    onClick={() =>
                                        setShowCreateCycle(false)
                                    }
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="billing-save-btn"
                                    disabled={
                                        actionLoading
                                    }
                                >
                                    {actionLoading
                                        ? 'Creating...'
                                        : 'Create Cycle'}
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}

            {/* =================================================
    BASE WATER RATE MODAL
================================================= */}

            {showWaterRateModal && (

                <div className="billing-modal-overlay">

                    <div className="billing-modal">

                        <div className="billing-modal-header">

                            <div>

                    <span>
                        WATER RATE
                    </span>

                                <h3>
                                    Base Water Rate
                                </h3>

                            </div>


                            <button
                                className="billing-modal-close"
                                onClick={() =>
                                    setShowWaterRateModal(false)
                                }
                            >
                                ×
                            </button>

                        </div>


                        <form
                            onSubmit={
                                handleUpdateBaseWaterRate
                            }
                        >

                            <label>
                                Rate per kL
                            </label>

                            <input
                                type="number"
                                min="0.01"
                                step="0.01"
                                value={waterRateInput}
                                onChange={e =>
                                    setWaterRateInput(
                                        e.target.value
                                    )
                                }
                                placeholder="Enter rate per kL"
                            />


                            <p style={{
                                marginTop: '8px',
                                fontSize: '13px',
                                color: '#666'
                            }}>
                                This rate is used to calculate the
                                base water price from monthly consumption.
                            </p>


                            <div className="billing-modal-actions">

                                <button
                                    type="button"
                                    className="billing-cancel-btn"
                                    onClick={() =>
                                        setShowWaterRateModal(false)
                                    }
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="billing-save-btn"
                                    disabled={
                                        waterRateLoading
                                    }
                                >
                                    {waterRateLoading
                                        ? 'Saving...'
                                        : 'Save Rate'}
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}


            {/* =================================================
                VIEW INVOICE MODAL
            ================================================= */}

            {showInvoice &&
                selectedInvoice && (

                    <div className="billing-modal-overlay">

                        <div className="billing-modal invoice-detail-modal">

                            <div className="billing-modal-header">

                                <div>

        <span>
            INVOICE DETAILS
        </span>

                                    <h3>
                                        {
                                            selectedInvoice.invoiceNumber
                                        }
                                    </h3>

                                </div>


                                <div className="invoice-modal-actions">

                                    <button
                                        type="button"
                                        className="invoice-pdf-download-btn"
                                        onClick={
                                            handleDownloadInvoicePdf
                                        }
                                        title={
                                            String(
                                                selectedInvoice.status || ''
                                            ).toUpperCase() === 'PAID'
                                                ? 'Download Paid PDF'
                                                : 'Download Unpaid PDF'
                                        }
                                    >
                                        ↓
                                        <span>
                Download {
                                            String(
                                                selectedInvoice.status ||
                                                ''
                                            ).toUpperCase() === 'PAID'
                                                ? 'Paid'
                                                : 'Unpaid'
                                        } PDF
            </span>
                                    </button>


                                    <button
                                        type="button"
                                        className="billing-modal-close"
                                        onClick={() =>
                                            setShowInvoice(false)
                                        }
                                    >
                                        ×
                                    </button>

                                </div>

                            </div>


                            <div className="invoice-detail-info">

                                <div>

                                    <span>
                                        Resident
                                    </span>

                                    <strong>
                                        {
                                            selectedInvoice.user
                                                ?.fullName ||
                                            'Resident'
                                        }
                                    </strong>

                                </div>


                                <div>

                                    <span>
                                        Flat
                                    </span>

                                    <strong>
                                        {
                                            selectedInvoice.flatNumber ||
                                            selectedInvoice.user
                                                ?.flatNumber ||
                                            '-'
                                        }
                                    </strong>

                                </div>


                                <div>

                                    <span>
                                        Consumption
                                    </span>

                                    <strong>
                                        {
                                            selectedInvoice.consumptionKl
                                        } kL
                                    </strong>

                                </div>


                                <div>

                                    <span>
                                        Due Date
                                    </span>

                                    <strong>
                                        {formatDate(
                                            selectedInvoice.dueDate
                                        )}
                                    </strong>

                                </div>

                            </div>
                            {(() => {

                                const lateFeeItem =
                                    selectedInvoiceItems.find(
                                        item =>
                                            item.itemType === 'LATE_FEE'
                                    )

                                const lateFee =
                                    Number(lateFeeItem?.amount || 0)

                                // =====================================================
                                // CALCULATE TARIFF BREAKDOWN FOR EXISTING INVOICE
                                // =====================================================

                                const activePlan =
                                    tariffPlans.find(
                                        plan => plan.active === true
                                    ) || tariffPlans[0]

                                const tariffTierItems = []

                                if (
                                    activePlan?.tiers &&
                                    selectedInvoice?.consumptionKl != null
                                ) {

                                    const consumption =
                                        Number(
                                            selectedInvoice.consumptionKl
                                        )

                                    activePlan.tiers
                                        .sort(
                                            (a, b) =>
                                                Number(a.tierNumber || 0) -
                                                Number(b.tierNumber || 0)
                                        )
                                        .forEach(tier => {

                                            const from =
                                                Number(tier.fromKl || 0)

                                            const to =
                                                tier.toKl == null
                                                    ? null
                                                    : Number(tier.toKl)

                                            const rate =
                                                Number(tier.ratePerKl || 0)

                                            let applicableVolume = 0

                                            if (to === null) {

                                                if (consumption > from) {

                                                    applicableVolume =
                                                        consumption - from

                                                }

                                            } else {

                                                const upperLimit =
                                                    Math.min(
                                                        consumption,
                                                        to
                                                    )

                                                if (upperLimit > from) {

                                                    applicableVolume =
                                                        upperLimit - from

                                                }

                                            }

                                            if (applicableVolume > 0) {

                                                const amount =
                                                    applicableVolume * rate

                                                const range =
                                                    to === null
                                                        ? `${from} + kL`
                                                        : `${from} - ${to} kL`

                                                tariffTierItems.push({
                                                    tierNumber:
                                                    tier.tierNumber,
                                                    description:
                                                        `Tariff Plan: ${activePlan.planName} | Tier ${tier.tierNumber} (${range})`,
                                                    quantity:
                                                    applicableVolume,
                                                    rate:
                                                    rate,
                                                    amount:
                                                    amount
                                                })

                                            }

                                        })
                                }


                                return (
                                    <div className="invoice-breakdown">

                                        {/* BASE WATER PRICE */}

                                        <div>

            <span>
                Base Water Price
            </span>

                                            <strong>
                                                {Number(
                                                    selectedInvoice.consumptionKl || 0
                                                ).toLocaleString('en-IN', {
                                                    minimumFractionDigits: 2,
                                                    maximumFractionDigits: 2
                                                })}{' '}
                                                kL × {formatCurrency(
                                                selectedInvoice.baseWaterRate
                                            )}/kL = {formatCurrency(
                                                selectedInvoice.baseWaterPrice
                                            )}
                                            </strong>

                                        </div>


                                        {/* TARIFF BREAKDOWN */}

                                        {tariffTierItems.length > 0 && (

                                            <div className="tariff-breakdown-section">

                                                <div className="tariff-breakdown-title">

                    <span>
                        Tariff Breakdown
                    </span>

                                                </div>


                                                <div className="tariff-breakdown-table">

                                                    <div className="tariff-breakdown-header">

                        <span>
                            Tier
                        </span>

                                                        <span>
                            Usage
                        </span>

                                                        <span>
                            Rate
                        </span>

                                                        <span>
                            Amount
                        </span>

                                                    </div>


                                                    {tariffTierItems.map(
                                                        (item, index) => (

                                                            <div
                                                                className="tariff-tier-row"
                                                                key={index}
                                                            >

                                <span>
                                    Tier {item.tierNumber}
                                </span>


                                                                <span>
                                    {Number(
                                        item.quantity
                                    ).toLocaleString(
                                        'en-IN',
                                        {
                                            minimumFractionDigits: 2,
                                            maximumFractionDigits: 2
                                        }
                                    )}{' '}
                                                                    kL
                                </span>


                                                                <span>
                                    {formatCurrency(
                                        item.rate
                                    )}/kL
                                </span>


                                                                <strong>
                                                                    {formatCurrency(
                                                                        item.amount
                                                                    )}
                                                                </strong>

                                                            </div>

                                                        )
                                                    )}

                                                </div>

                                            </div>

                                        )}


                                        {/* BASE WATER PRICE + TARIFF */}

                                        <div>

            <span>
                Water Consumption Charge
            </span>

                                            <strong>
                                                {formatCurrency(
                                                    Number(
                                                        selectedInvoice.baseWaterPrice || 0
                                                    ) +
                                                    Number(
                                                        selectedInvoice.waterCharge || 0
                                                    )
                                                )}
                                            </strong>

                                        </div>


                                        {/* COMMUNITY WATER COST */}

                                        <div>

            <span>
                Community Water Cost Allocation
            </span>

                                            <strong>
                                                {formatCurrency(
                                                    selectedInvoice.sharedAreaCharge
                                                )}
                                            </strong>

                                        </div>


                                        {/* PAYMENT DELAY / LATE FEE */}

                                        <div>

            <span>
                Payment Delay / Late Fee
            </span>

                                            <strong>
                                                {formatCurrency(lateFee)}
                                            </strong>

                                        </div>


                                        {/* TOTAL */}

                                        <div className="invoice-total-row">

            <span>
                Total Amount
            </span>

                                            <strong>
                                                {formatCurrency(
                                                    selectedInvoice.totalAmount
                                                )}
                                            </strong>

                                        </div>

                                    </div>
                                )

                            })()}




                            <div className="invoice-payment-summary">

                                <div>

                                    <span>
                                        Paid
                                    </span>

                                    <strong>
                                        {formatCurrency(
                                            getInvoicePaidAmount(selectedInvoice)
                                        )}
                                    </strong>

                                </div>


                                <div>

                                    <span>
                                        Remaining
                                    </span>

                                    <strong>
                                        {formatCurrency(
                                            getInvoiceRemaining(
                                                selectedInvoice
                                            )
                                        )}
                                    </strong>

                                </div>

                            </div>


                            <button
                                className="close-detail-btn"
                                onClick={() =>
                                    setShowInvoice(false)
                                }
                            >
                                Close
                            </button>

                        </div>

                    </div>

                )}

        </div>
    )
}


export default BillingManagement