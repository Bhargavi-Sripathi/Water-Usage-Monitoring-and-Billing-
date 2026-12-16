import { useEffect, useMemo, useState } from 'react'
import './TariffPlans.css'

function TariffPlans({ embedded = false }) {

    const [plans, setPlans] = useState([])
    const [activePlan, setActivePlan] = useState(null)

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const [consumption, setConsumption] = useState(15)
    const [paymentDelay, setPaymentDelay] = useState(0)

    /* =====================================================
       PAYMENT DELAY CHARGE SLABS
    ===================================================== */

    const [paymentDelaySlabs, setPaymentDelaySlabs] = useState([])

    const [showPaymentDelayModal, setShowPaymentDelayModal] =
        useState(false)

    const [editingPaymentDelaySlabs, setEditingPaymentDelaySlabs] =
        useState([])


    const [showPlanModal, setShowPlanModal] = useState(false)
    const [showTierModal, setShowTierModal] = useState(false)

    const [editingPlan, setEditingPlan] = useState(null)
    const [editingTier, setEditingTier] = useState(null)

    const [planForm, setPlanForm] = useState({
        planName: '',
        description: '',
        active: true
    })

    const [tierForm, setTierForm] = useState({
        tierNumber: 1,
        fromKl: '',
        toKl: '',
        ratePerKl: ''
    })

    const admin = JSON.parse(
        localStorage.getItem('admin') || 'null'
    )

    const communityId =
        admin?.community?.id ||
        admin?.communityId ||
        localStorage.getItem('communityId')
    const token = localStorage.getItem('adminToken')
// =====================================================
// LOAD PAYMENT DELAY SLABS
// =====================================================

    const loadPaymentDelaySlabs = async () => {

        if (!communityId) {
            return
        }

        try {

            const response = await fetch(
                `/api/payment-delay-slabs?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    },
                }
            )
            if (!response.ok) {
                throw new Error(
                    'Failed to load payment delay slabs'
                )
            }

            const data = await response.json()

            const formattedSlabs =
                (data || []).map(slab => ({
                    days: Number(slab.delayDays),
                    surcharge: Number(slab.surcharge)
                }))

            setPaymentDelaySlabs(
                formattedSlabs
            )

        } catch (err) {

            console.error(
                'Unable to load payment delay slabs',
                err
            )

        }
    }


    useEffect(() => {

        loadPaymentDelaySlabs()

    }, [communityId])


    // =====================================================
    // LOAD TARIFF PLANS
    // =====================================================

    const loadPlans = async () => {

        if (!communityId) {
            setError('Community information not found.')
            setLoading(false)
            return
        }

        try {

            setLoading(true)
            setError('')

            const response = await fetch(
                `/api/tariff-plans?communityId=${communityId}`,
                {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error(
                    'Failed to load tariff plans'
                )
            }

            const data = await response.json()

            setPlans(data || [])

            const active =
                (data || []).find(
                    plan => plan.active === true
                ) || null

            setActivePlan(active)

        } catch (err) {

            console.error(err)

            setError(
                'Unable to load tariff plans.'
            )

        } finally {

            setLoading(false)

        }
    }


    useEffect(() => {
        loadPlans()
    }, [communityId])


    // =====================================================
    // CURRENT TIERS
    // =====================================================

    const tiers = useMemo(() => {

        if (!activePlan?.tiers) {
            return []
        }

        return [...activePlan.tiers].sort(
            (a, b) =>
                a.tierNumber - b.tierNumber
        )

    }, [activePlan])


    // =====================================================
    // CALCULATE PAYMENT DELAY SURCHARGE
    // =====================================================

    const calculatePaymentDelaySurcharge = () => {

        const delay =
            Number(paymentDelay)

        if (delay <= 0) {
            return 0
        }

        const sortedSlabs =
            [...paymentDelaySlabs]
                .map(slab => ({
                    days: Number(slab.days),
                    surcharge: Number(slab.surcharge)
                }))
                .sort(
                    (a, b) =>
                        a.days - b.days
                )
        const applicableSlab =
            sortedSlabs
                .filter(
                    slab =>
                        slab.days > 0 &&
                        slab.days <= delay
                )
                .pop()

        if (applicableSlab) {

            return applicableSlab.surcharge

        }

        return 0

    }


    // =====================================================
    // CALCULATE TARIFF PREVIEW
    // =====================================================

    const calculatePreview = () => {

        let remaining = Number(consumption)

        let total = 0

        const breakdown = []

        tiers.forEach((tier) => {

            if (remaining <= 0) {
                return
            }

            const from =
                Number(tier.fromKl)

            const to =
                tier.toKl === null ||
                tier.toKl === undefined
                    ? Infinity
                    : Number(tier.toKl)

            const tierCapacity =
                to === Infinity
                    ? Infinity
                    : to - from

            const used =
                tierCapacity === Infinity
                    ? remaining
                    : Math.min(
                        remaining,
                        tierCapacity
                    )

            if (used > 0) {

                const amount =
                    used *
                    Number(tier.ratePerKl)

                breakdown.push({
                    tierNumber:
                    tier.tierNumber,

                    usage:
                    used,

                    rate:
                        Number(
                            tier.ratePerKl
                        ),

                    amount
                })

                total += amount

                remaining -= used
            }

        })


        // =================================================
        // LATE PAYMENT SIMULATION
        // =================================================

        const latePaymentSurcharge =
            calculatePaymentDelaySurcharge()

        const estimatedTotal =
            total +
            latePaymentSurcharge


        return {
            breakdown,
            total,
            latePaymentSurcharge,
            estimatedTotal
        }
    }


    const preview =
        calculatePreview()


    // =====================================================
    // PAYMENT DELAY SETTINGS
    // =====================================================

    const openPaymentDelaySettings = () => {

        setEditingPaymentDelaySlabs(
            paymentDelaySlabs.map(
                slab => ({
                    days: slab.days,
                    surcharge: slab.surcharge
                })
            )
        )

        setShowPaymentDelayModal(true)
    }


    const updatePaymentDelaySlab =
        (index, field, value) => {

            setEditingPaymentDelaySlabs(
                prev =>
                    prev.map(
                        (slab, slabIndex) =>
                            slabIndex === index
                                ? {
                                    ...slab,
                                    [field]:
                                    value
                                }
                                : slab
                    )
            )
        }


    const addPaymentDelaySlab = () => {

        if (
            editingPaymentDelaySlabs.length === 0
        ) {

            setEditingPaymentDelaySlabs([
                {
                    days: 0,
                    surcharge: 0
                }
            ])

            return
        }

        const sortedSlabs =
            [...editingPaymentDelaySlabs]
                .sort(
                    (a, b) =>
                        Number(a.days) -
                        Number(b.days)
                )

        const lastSlab =
            sortedSlabs[
            sortedSlabs.length - 1
                ]

        const nextDays =
            Number(lastSlab.days) + 15

        const nextSurcharge =
            Number(lastSlab.surcharge) + 50

        setEditingPaymentDelaySlabs(
            prev => [
                ...prev,
                {
                    days: nextDays,
                    surcharge: nextSurcharge
                }
            ]
        )
    }


    const removePaymentDelaySlab =
        (index) => {

            if (
                editingPaymentDelaySlabs.length <= 1
            ) {

                return
            }

            const slab =
                editingPaymentDelaySlabs[index]

            if (
                Number(slab.days) === 0
            ) {

                alert(
                    'The 0-day slab is required.'
                )

                return
            }

            setEditingPaymentDelaySlabs(
                prev =>
                    prev.filter(
                        (_, slabIndex) =>
                            slabIndex !== index
                    )
            )
        }


    const savePaymentDelaySettings = async () => {

        if (
            editingPaymentDelaySlabs.length === 0
        ) {

            alert(
                'At least one payment delay slab is required.'
            )

            return
        }


        const cleanedSlabs =
            editingPaymentDelaySlabs.map(
                slab => ({
                    days:
                        Number(slab.days),

                    surcharge:
                        Number(slab.surcharge)
                })
            )


        const hasInvalidValues =
            cleanedSlabs.some(
                slab =>
                    !Number.isFinite(slab.days) ||
                    !Number.isFinite(slab.surcharge) ||
                    slab.days < 0 ||
                    slab.surcharge < 0
            )


        if (hasInvalidValues) {

            alert(
                'Please enter valid payment delay days and surcharge values.'
            )

            return
        }


        const zeroDaySlabs =
            cleanedSlabs.filter(
                slab =>
                    slab.days === 0
            )


        if (
            zeroDaySlabs.length !== 1
        ) {

            alert(
                'Please keep exactly one 0-day slab.'
            )

            return
        }


        if (
            zeroDaySlabs[0].surcharge !== 0
        ) {

            alert(
                'The surcharge for 0 days must be ₹0.'
            )

            return
        }


        const dayValues =
            cleanedSlabs.map(
                slab => slab.days
            )

        const hasDuplicateDays =
            new Set(dayValues).size !==
            dayValues.length


        if (hasDuplicateDays) {

            alert(
                'Each payment delay day value must be unique.'
            )

            return
        }


        cleanedSlabs.sort(
            (a, b) =>
                a.days - b.days
        )
        if (!communityId) {

            alert(
                'Community information not found.'
            )

            return
        }


        const payload =
            cleanedSlabs.map(
                slab => ({
                    communityId:
                        Number(communityId),

                    delayDays:
                    slab.days,

                    surcharge:
                    slab.surcharge
                })
            )


        try {

            const response =
                await fetch(
                    `/api/payment-delay-slabs?communityId=${communityId}`,
                    {
                        method: 'POST',



                            headers: {
                                'Authorization': `Bearer ${token}`,
                                'Content-Type': 'application/json'
                            },

                        body:
                            JSON.stringify(
                                payload
                            )
                    }
                )


            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Unable to save payment delay charges.'
                )
            }


            const data =
                await response.json()


            const formattedSlabs =
                (data || []).map(
                    slab => ({
                        days:
                            Number(
                                slab.delayDays
                            ),

                        surcharge:
                            Number(
                                slab.surcharge
                            )
                    })
                )


            setPaymentDelaySlabs(
                formattedSlabs
            )


            setShowPaymentDelayModal(
                false
            )


        } catch (err) {

            console.error(
                'Unable to save payment delay charges',
                err
            )

            alert(
                err.message ||
                'Unable to save payment delay charges.'
            )
        }
    }




    // =====================================================
    // PLAN FORM
    // =====================================================

    const openCreatePlan = () => {

        setEditingPlan(null)

        setPlanForm({
            planName: '',
            description: '',
            active: true
        })

        setShowPlanModal(true)
    }


    const openEditPlan = (plan) => {

        setEditingPlan(plan)

        setPlanForm({
            planName:
                plan.planName || '',

            description:
                plan.description || '',

            active:
                plan.active ?? true
        })

        setShowPlanModal(true)
    }


    // =====================================================
    // SAVE PLAN
    // =====================================================

    const savePlan = async (e) => {

        e.preventDefault()

        if (!planForm.planName.trim()) {

            alert(
                'Plan name is required.'
            )

            return
        }

        const payload = {

            communityId:
                Number(communityId),

            planName:
            planForm.planName,

            description:
            planForm.description,

            active:
            planForm.active,

            tiers:
                editingPlan
                    ? (
                        editingPlan.tiers || []
                    ).map(tier => ({

                        tierNumber:
                        tier.tierNumber,

                        fromKl:
                        tier.fromKl,

                        toKl:
                        tier.toKl,

                        ratePerKl:
                        tier.ratePerKl

                    }))

                    : [
                        {
                            tierNumber: 1,
                            fromKl: 0,
                            toKl: 10,
                            ratePerKl: 20
                        }
                    ]
        }


        try {

            const url =
                editingPlan
                    ? `/api/tariff-plans/${editingPlan.id}?communityId=${communityId}`
                    : `/api/tariff-plans`

            const response =
                await fetch(
                    url,
                    {
                        method:
                            editingPlan
                                ? 'PUT'
                                : 'POST',

                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type':
                                'application/json'
                        },

                        body:
                            JSON.stringify(
                                payload
                            )
                    }
                )


            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Unable to save tariff plan'
                )
            }


            setShowPlanModal(false)

            await loadPlans()

        } catch (err) {

            console.error(err)

            alert(
                err.message ||
                'Unable to save tariff plan.'
            )
        }
    }


    // =====================================================
    // TIER MODAL
    // =====================================================

    const openAddTier = () => {

        if (!activePlan) {

            alert(
                'Create a tariff plan first.'
            )

            return
        }

        const nextNumber =
            tiers.length + 1

        const previousTier =
            tiers[tiers.length - 1]

        setEditingTier(null)

        setTierForm({

            tierNumber:
            nextNumber,

            fromKl:
                previousTier?.toKl ?? '',

            toKl:
                '',

            ratePerKl:
                ''
        })

        setShowTierModal(true)
    }


    const openEditTier = (tier) => {

        setEditingTier(tier)

        setTierForm({

            tierNumber:
            tier.tierNumber,

            fromKl:
            tier.fromKl,

            toKl:
                tier.toKl ?? '',

            ratePerKl:
            tier.ratePerKl
        })

        setShowTierModal(true)
    }


    // =====================================================
    // SAVE TIER
    // =====================================================

    const saveTier = async (e) => {

        e.preventDefault()

        if (!activePlan) {
            return
        }

        const updatedTiers =
            [...tiers]

        const newTier = {

            tierNumber:
                Number(
                    tierForm.tierNumber
                ),

            fromKl:
                Number(
                    tierForm.fromKl
                ),

            toKl:
                tierForm.toKl === ''
                    ? null
                    : Number(
                        tierForm.toKl
                    ),

            ratePerKl:
                Number(
                    tierForm.ratePerKl
                )
        }


        if (
            newTier.fromKl < 0 ||
            newTier.ratePerKl < 0
        ) {

            alert(
                'Please enter valid tier values.'
            )

            return
        }


        if (
            newTier.toKl !== null &&
            newTier.toKl <=
            newTier.fromKl
        ) {

            alert(
                'To kL must be greater than From kL.'
            )

            return
        }


        if (editingTier) {

            const index =
                updatedTiers.findIndex(
                    tier =>
                        tier.id ===
                        editingTier.id
                )

            if (index !== -1) {

                updatedTiers[index] =
                    newTier
            }

        } else {

            updatedTiers.push(
                newTier
            )
        }


        updatedTiers.sort(
            (a, b) =>
                a.tierNumber -
                b.tierNumber
        )


        const payload = {

            communityId:
                Number(communityId),

            planName:
            activePlan.planName,

            description:
            activePlan.description,

            active:
            activePlan.active,

            tiers:
                updatedTiers.map(
                    (tier, index) => ({

                        tierNumber:
                            index + 1,

                        fromKl:
                        tier.fromKl,

                        toKl:
                        tier.toKl,

                        ratePerKl:
                        tier.ratePerKl

                    })
                )
        }


        try {

            const response =
                await fetch(
                    `/api/tariff-plans/${activePlan.id}?communityId=${communityId}`,
                    {
                        method: 'PUT',


                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type':
                                'application/json'
                        },

                        body:
                            JSON.stringify(
                                payload
                            )
                    }
                )


            if (!response.ok) {

                const message =
                    await response.text()

                throw new Error(
                    message ||
                    'Unable to save tariff tier'
                )
            }


            setShowTierModal(false)

            await loadPlans()

        } catch (err) {

            console.error(err)

            alert(
                err.message ||
                'Unable to save tariff tier.'
            )
        }
    }


    // =====================================================
    // DELETE TIER
    // =====================================================

    const deleteTier = async (tier) => {

        if (!activePlan) {
            return
        }


        if (tiers.length <= 1) {

            alert(
                'At least one tariff tier is required.'
            )

            return
        }


        const confirmed =
            window.confirm(
                `Delete Tier ${tier.tierNumber}?`
            )


        if (!confirmed) {
            return
        }


        const remainingTiers =
            tiers
                .filter(
                    item =>
                        item.id !==
                        tier.id
                )
                .map(
                    (item, index) => ({

                        tierNumber:
                            index + 1,

                        fromKl:
                        item.fromKl,

                        toKl:
                        item.toKl,

                        ratePerKl:
                        item.ratePerKl

                    })
                )


        const payload = {

            communityId:
                Number(communityId),

            planName:
            activePlan.planName,

            description:
            activePlan.description,

            active:
            activePlan.active,

            tiers:
            remainingTiers
        }


        try {

            const response =
                await fetch(
                    `/api/tariff-plans/${activePlan.id}?communityId=${communityId}`,
                    {
                        method:
                            'PUT',

                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type':
                                'application/json'
                        },

                        body:
                            JSON.stringify(
                                payload
                            )
                    }
                )


            if (!response.ok) {

                throw new Error(
                    'Unable to delete tariff tier'
                )
            }


            await loadPlans()

        } catch (err) {

            console.error(err)

            alert(
                'Unable to delete tariff tier.'
            )
        }
    }


    // =====================================================
    // ACTIVATE / DEACTIVATE
    // =====================================================

    const togglePlanStatus =
        async (plan) => {

            try {

                const action =
                    plan.active
                        ? 'deactivate'
                        : 'activate'


                const response =
                    await fetch(
                        `/api/tariff-plans/${plan.id}/${action}?communityId=${communityId}`,
                        {
                            method: 'PUT',
                            headers: {
                                'Authorization': `Bearer ${token}`
                            }
                        }
                    )


                if (!response.ok) {

                    throw new Error(
                        'Unable to update plan status'
                    )
                }


                await loadPlans()

            } catch (err) {

                console.error(err)

                alert(
                    'Unable to update tariff plan status.'
                )
            }
        }


    // =====================================================
    // DELETE PLAN
    // =====================================================

    const deletePlan = async (plan) => {

        if (!communityId) {

            alert(
                'Community information not found.'
            )

            return
        }


        const confirmed =
            window.confirm(
                `Are you sure you want to delete "${plan.planName}"?`
            )


        if (!confirmed) {
            return
        }


        try {

            const response =
                await fetch(
                    `/api/tariff-plans/${plan.id}?communityId=${communityId}`,
                    {
                        method: 'DELETE',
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
                    'Unable to delete tariff plan'
                )
            }


            await loadPlans()

            alert(
                'Tariff plan deleted successfully.'
            )

        } catch (err) {

            console.error(err)

            alert(
                err.message ||
                'Unable to delete tariff plan.'
            )
        }
    }


    // =====================================================
    // FORMAT RANGE
    // =====================================================

    const formatRange =
        (tier) => {

            const from =
                tier.fromKl


            if (
                tier.toKl === null ||
                tier.toKl === undefined
            ) {

                return `${from} – ${from}+`
            }


            return `${from} – ${tier.toKl}`
        }


    // =====================================================
    // RENDER
    // =====================================================

    return (

        <div
            className={`tariff-page ${
                embedded
                    ? 'embedded-tariff-page'
                    : ''
            }`}
        >
            <div className="create-plan-wrapper">
                <button
                    type="button"
                    className="create-plan-btn"
                    onClick={openCreatePlan}
                >
                    <span>+</span>
                    Create New Tariff Plan
                </button>
            </div>

            {error && (

                <div className="tariff-error">
                    {error}
                </div>

            )}


            {loading ? (

                <div className="tariff-loading">
                    Loading tariff plans...
                </div>

            ) : (

                <>

                    {/* =================================================
                        TOP TWO COLUMN AREA
                    ================================================= */}

                    <section className="tariff-top-grid">


                        {/* =================================================
                            LEFT COLUMN
                        ================================================= */}

                        <div className="tariff-left-column">


                            {/* =================================================
                                ACTIVE PLAN
                            ================================================= */}

                            <div className="active-plan-card">

                                <div className="active-plan-top">

                                    <div className="water-drop">
                                        💧
                                    </div>


                                    <div className="active-plan-info">

                                        <span className="active-badge">
                                            ACTIVE PLAN
                                        </span>


                                        <h2>
                                            {activePlan?.planName ||
                                                'No Active Tariff Plan'}
                                        </h2>


                                        <p>
                                            {activePlan?.description ||
                                                'Create a tariff plan for your community.'}
                                        </p>

                                    </div>


                                    {activePlan && (

                                        <button
                                            className="edit-plan-btn"
                                            onClick={() =>
                                                openEditPlan(
                                                    activePlan
                                                )
                                            }
                                        >
                                            ✎ Edit Plan
                                        </button>

                                    )}

                                </div>


                                <div className="active-plan-divider" />


                                <div className="active-plan-stats">

                                    <div className="plan-stat">

                                        <strong>
                                            {tiers.length}
                                        </strong>

                                        <span>
                                            Pricing Tiers
                                        </span>

                                    </div>


                                    <div className="plan-stat">

                                        <strong>
                                            Community
                                        </strong>

                                        <span>
                                            Water Pricing
                                        </span>

                                    </div>


                                    <div className="plan-stat">

                                        <strong>
                                            {activePlan?.active
                                                ? 'Active'
                                                : 'Inactive'}
                                        </strong>

                                        <span>
                                            Plan Status
                                        </span>

                                    </div>

                                </div>

                            </div>


                            {/* =================================================
                                TARIFF TIERS
                            ================================================= */}

                            <div className="tariff-tiers-card">

                                <div className="section-heading">

                                    <div className="section-heading-icon">
                                        ▤
                                    </div>


                                    <div>

                                        <h2>
                                            Tariff Tiers
                                        </h2>

                                        <p>
                                            Configure the consumption slabs and rates for your tariff plan.
                                        </p>

                                    </div>

                                </div>


                                {activePlan ? (

                                    <>

                                        <div className="tier-table">

                                            <div className="tier-table-header">

                                                <div>
                                                    Tier
                                                </div>

                                                <div>
                                                    Consumption Range (kL)
                                                </div>

                                                <div>
                                                    Rate (₹/kL)
                                                </div>

                                                <div>
                                                    Actions
                                                </div>

                                            </div>


                                            {tiers.map(
                                                (tier, index) => (

                                                    <div
                                                        className="tier-table-row"
                                                        key={
                                                            tier.id ||
                                                            `${tier.tierNumber}-${index}`
                                                        }
                                                    >

                                                        <div className="tier-number">
                                                            Tier {tier.tierNumber}
                                                        </div>


                                                        <div>
                                                            {formatRange(
                                                                tier,
                                                                index
                                                            )}
                                                        </div>


                                                        <div>
                                                            ₹
                                                            {Number(
                                                                tier.ratePerKl
                                                            ).toFixed(2)}
                                                        </div>


                                                        <div className="tier-actions">

                                                            <button
                                                                className="tier-edit-btn"
                                                                onClick={() =>
                                                                    openEditTier(
                                                                        tier
                                                                    )
                                                                }
                                                            >
                                                                ✎
                                                            </button>


                                                            <button
                                                                className="tier-delete-btn"
                                                                onClick={() =>
                                                                    deleteTier(
                                                                        tier
                                                                    )
                                                                }
                                                            >
                                                                🗑
                                                            </button>

                                                        </div>

                                                    </div>

                                                )
                                            )}

                                        </div>


                                        <div className="add-tier-wrapper">

                                            <button
                                                className="add-tier-btn"
                                                onClick={
                                                    openAddTier
                                                }
                                            >
                                                + Add Tier
                                            </button>

                                        </div>

                                    </>

                                ) : (

                                    <div className="empty-tier-state">
                                        Create a tariff plan to configure tiers.
                                    </div>

                                )}

                            </div>

                        </div>


                        {/* =================================================
                            RIGHT COLUMN
                        ================================================= */}

                        <div className="tariff-preview-card">


                            {/* =================================================
                                PREVIEW HEADING
                            ================================================= */}

                            <div className="preview-heading">

                                <div className="preview-icon">
                                    ▣
                                </div>


                                <div>

                                    <h2>
                                        Tariff Calculation Preview
                                    </h2>

                                    <p>
                                        See how your tariff plan calculates for different consumption levels.
                                    </p>

                                </div>

                            </div>


                            {/* =================================================
                                SIMULATION CONTROLS
                                ONE BELOW ANOTHER
                            ================================================= */}

                            <div className="simulation-controls">


                                {/* =================================================
                                    SIMULATED CONSUMPTION
                                ================================================= */}

                                <div className="simulation-control">

                                    <div className="simulation-title">

                                        <strong>
                                            Simulated Consumption
                                        </strong>


                                        <strong className="simulation-value">
                                            {(
                                                Number(consumption) *
                                                1000
                                            ).toLocaleString()} L
                                        </strong>

                                    </div>


                                    <input
                                        type="range"
                                        min="0"
                                        max="100"
                                        value={
                                            consumption
                                        }
                                        onChange={(e) =>
                                            setConsumption(
                                                Number(
                                                    e.target.value
                                                )
                                            )
                                        }
                                        className="consumption-slider"
                                    />


                                    <div className="slider-labels">

                                        <span>
                                            0 L
                                        </span>

                                        <span>
                                            10,000 L
                                        </span>

                                        <span>
                                            20,000 L
                                        </span>

                                        <span>
                                            100,000 L
                                        </span>

                                    </div>

                                </div>


                                {/* =================================================
                                    SIMULATED PAYMENT DELAY
                                ================================================= */}

                                <div className="simulation-control">

                                    <div className="simulation-title">

                                        <div className="payment-delay-title">

                                            <strong>
                                                Simulated Payment Delay
                                            </strong>

                                            <button
                                                type="button"
                                                className="configure-delay-btn"
                                                onClick={
                                                    openPaymentDelaySettings
                                                }
                                            >
                                                ⚙ Configure Charges
                                            </button>

                                        </div>


                                        <strong className="simulation-value">

                                            {paymentDelay === 0
                                                ? '0 Days (On-Time)'
                                                : `${paymentDelay} Day${paymentDelay > 1 ? 's' : ''} Overdue`
                                            }

                                        </strong>

                                    </div>


                                    <input
                                        type="range"
                                        min="0"
                                        max="60"
                                        value={
                                            paymentDelay
                                        }
                                        onChange={(e) =>
                                            setPaymentDelay(
                                                Number(
                                                    e.target.value
                                                )
                                            )
                                        }
                                        className="payment-delay-slider"
                                    />


                                    <div className="slider-labels">

                                        <span>
                                            0 Days
                                        </span>

                                        <span>
                                            15 Days
                                        </span>

                                        <span>
                                            30 Days
                                        </span>

                                        <span>
                                            60 Days
                                        </span>

                                    </div>

                                </div>

                            </div>


                            {/* =================================================
                                TIER CALCULATION
                            ================================================= */}

                            <div className="preview-calculation">

                                {preview.breakdown.length === 0 ? (

                                    <div className="no-preview">
                                        No tariff calculation available.
                                    </div>

                                ) : (

                                    preview.breakdown.map(
                                        (item, index) => (

                                            <div
                                                className="preview-total-row"
                                                key={
                                                    item.tierNumber
                                                }
                                            >

                                                <span>

                                                    {index === 0
                                                        ? `Tier ${item.tierNumber} Base Portion`
                                                        : `Tier ${item.tierNumber} Excess Portion`
                                                    }

                                                </span>


                                                <strong>
                                                    ₹
                                                    {item.amount.toFixed(
                                                        2
                                                    )}
                                                </strong>

                                            </div>

                                        )
                                    )

                                )}


                                {/* =================================================
                                    LATE PAYMENT SURCHARGE
                                ================================================= */}

                                <div className="preview-total-row late-fee-row">

                                    <span>
                                        Late Payment Surcharge
                                    </span>


                                    <strong>
                                        ₹
                                        {preview.latePaymentSurcharge.toFixed(
                                            2
                                        )}
                                    </strong>

                                </div>


                                {/* =================================================
                                    ESTIMATED TOTAL
                                ================================================= */}

                                <div className="preview-total">

                                    <span>
                                        Estimated Total Bill
                                    </span>


                                    <strong>
                                        ₹
                                        {preview.estimatedTotal.toFixed(
                                            2
                                        )}
                                    </strong>

                                </div>

                            </div>


                            {/* =================================================
                                CONSUMPTION BREAKDOWN
                            ================================================= */}

                            <div className="consumption-breakdown">

                                <div className="breakdown-heading">

                                    <div className="breakdown-icon">
                                        ◉
                                    </div>


                                    <div>

                                        <h3>
                                            Consumption Breakdown
                                        </h3>

                                        <p>
                                            Estimated charge distribution across tariff tiers.
                                        </p>

                                    </div>

                                </div>


                                <div className="breakdown-bars">

                                    {preview.breakdown.map(
                                        (item) => (

                                            <div
                                                className="breakdown-item"
                                                key={
                                                    item.tierNumber
                                                }
                                            >

                                                <div className="breakdown-label">

                                                    <span>
                                                        Tier {item.tierNumber}
                                                    </span>


                                                    <strong>
                                                        {item.usage} kL
                                                    </strong>

                                                </div>


                                                <div className="breakdown-track">

                                                    <div
                                                        className="breakdown-fill"
                                                        style={{
                                                            width:
                                                                `${Math.min(
                                                                    100,
                                                                    (
                                                                        item.usage /
                                                                        Math.max(
                                                                            consumption,
                                                                            1
                                                                        )
                                                                    ) *
                                                                    100
                                                                )}%`
                                                        }}
                                                    />

                                                </div>

                                            </div>

                                        )
                                    )}

                                </div>

                            </div>

                        </div>

                    </section>


                    {/* =================================================
    HISTORY
================================================= */}

                    <section className="tariff-history-card">

                        <div className="history-header">

                            <div className="history-title">

                                <div className="history-icon">
                                    ◷
                                </div>

                                <div>

                                    <h2>
                                        Tariff Plans History
                                    </h2>

                                    <p>
                                        View all tariff plans configured for your community.
                                    </p>

                                </div>

                            </div>

                            <input
                                type="text"
                                placeholder="⌕  Search plans..."
                                className="plan-search"
                                onChange={(e) => {

                                    const value =
                                        e.target.value.toLowerCase()

                                    setPlans(prev => [...prev])

                                    window.tariffSearchValue = value

                                }}
                            />

                        </div>


                        <div className="history-table">

                            <table className="tariff-history-table">

                                <thead>

                                <tr>

                                    <th>
                                        PLAN NAME
                                    </th>

                                    <th>
                                        STATUS
                                    </th>

                                    <th>
                                        TIERS
                                    </th>

                                    <th>
                                        CREATED
                                    </th>

                                    <th>
                                        ACTIONS
                                    </th>

                                </tr>

                                </thead>


                                <tbody>

                                {plans.map(plan => (

                                    <tr key={plan.id}>

                                        <td className="history-plan-name">

                                            {plan.planName}

                                        </td>


                                        <td>

                            <span
                                className={`status-badge ${
                                    plan.active
                                        ? 'active'
                                        : 'inactive'
                                }`}
                            >
                                {plan.active
                                    ? 'Active'
                                    : 'Inactive'}
                            </span>

                                        </td>


                                        <td>

                                            {plan.tiers?.length || 0}

                                        </td>


                                        <td>

                                            {plan.createdAt
                                                ? new Date(
                                                    plan.createdAt
                                                ).toLocaleDateString(
                                                    'en-IN',
                                                    {
                                                        day: '2-digit',
                                                        month: 'short',
                                                        year: 'numeric'
                                                    }
                                                )
                                                : '-'}

                                        </td>


                                        <td>

                                            <div className="history-actions">

                                                <button
                                                    type="button"
                                                    className="view-plan-btn"
                                                    onClick={() =>
                                                        openEditPlan(plan)
                                                    }
                                                >
                                                    View
                                                </button>


                                                <button
                                                    type="button"
                                                    className="status-action-btn"
                                                    onClick={() =>
                                                        togglePlanStatus(plan)
                                                    }
                                                >
                                                    {plan.active
                                                        ? 'Deactivate'
                                                        : 'Activate'}
                                                </button>


                                                <button
                                                    type="button"
                                                    className="delete-plan-btn"
                                                    onClick={() =>
                                                        deletePlan(plan)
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


                            {plans.length === 0 && (

                                <div className="empty-history">
                                    No tariff plans found.
                                </div>

                            )}

                        </div>


                        <div className="history-footer">

                            Showing {plans.length} of {plans.length} plans

                        </div>

                    </section>


            {/* =====================================================
                CREATE / EDIT PLAN MODAL
            ===================================================== */}

            {showPlanModal && (

                <div
                    className="tariff-modal-overlay"
                    onClick={() =>
                        setShowPlanModal(false)
                    }
                >

                    <div
                        className="tariff-modal"
                        onClick={(e) =>
                            e.stopPropagation()
                        }
                    >

                        <div className="modal-header">

                            <div>

                                <h2>
                                    {editingPlan
                                        ? 'Edit Tariff Plan'
                                        : 'Create New Tariff Plan'}
                                </h2>

                                <p>
                                    Configure your community water pricing plan.
                                </p>

                            </div>


                            <button
                                className="modal-close"
                                onClick={() =>
                                    setShowPlanModal(
                                        false
                                    )
                                }
                            >
                                ×
                            </button>

                        </div>


                        <form
                            onSubmit={
                                savePlan
                            }
                        >

                            <label>
                                Plan Name
                            </label>


                            <input
                                type="text"
                                value={
                                    planForm.planName
                                }
                                onChange={(e) =>
                                    setPlanForm({
                                        ...planForm,
                                        planName:
                                        e.target.value
                                    })
                                }
                                placeholder="Standard Water Tariff"
                            />


                            <label>
                                Description
                            </label>


                            <textarea
                                value={
                                    planForm.description
                                }
                                onChange={(e) =>
                                    setPlanForm({
                                        ...planForm,
                                        description:
                                        e.target.value
                                    })
                                }
                                placeholder="Describe this tariff plan"
                            />


                            <label className="checkbox-row">

                                <input
                                    type="checkbox"
                                    checked={
                                        planForm.active
                                    }
                                    onChange={(e) =>
                                        setPlanForm({
                                            ...planForm,
                                            active:
                                            e.target.checked
                                        })
                                    }
                                />

                                Active Plan

                            </label>


                            <div className="modal-actions">

                                <button
                                    type="button"
                                    className="cancel-btn"
                                    onClick={() =>
                                        setShowPlanModal(
                                            false
                                        )
                                    }
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="save-btn"
                                >
                                    Save Plan
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}


            {/* =====================================================
                TIER MODAL
            ===================================================== */}

            {showTierModal && (

                <div
                    className="tariff-modal-overlay"
                    onClick={() =>
                        setShowTierModal(
                            false
                        )
                    }
                >

                    <div
                        className="tariff-modal tier-modal"
                        onClick={(e) =>
                            e.stopPropagation()
                        }
                    >

                        <div className="modal-header">

                            <div>

                                <h2>
                                    {editingTier
                                        ? 'Edit Tariff Tier'
                                        : 'Add Tariff Tier'}
                                </h2>

                                <p>
                                    Define the consumption range and rate.
                                </p>

                            </div>


                            <button
                                className="modal-close"
                                onClick={() =>
                                    setShowTierModal(
                                        false
                                    )
                                }
                            >
                                ×
                            </button>

                        </div>


                        <form
                            onSubmit={
                                saveTier
                            }
                        >

                            <label>
                                Tier Number
                            </label>


                            <input
                                type="number"
                                min="1"
                                value={
                                    tierForm.tierNumber
                                }
                                onChange={(e) =>
                                    setTierForm({
                                        ...tierForm,
                                        tierNumber:
                                        e.target.value
                                    })
                                }
                            />


                            <div className="tier-form-grid">

                                <div>

                                    <label>
                                        From (kL)
                                    </label>


                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value={
                                            tierForm.fromKl
                                        }
                                        onChange={(e) =>
                                            setTierForm({
                                                ...tierForm,
                                                fromKl:
                                                e.target.value
                                            })
                                        }
                                        required
                                    />

                                </div>


                                <div>

                                    <label>
                                        To (kL)
                                    </label>


                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value={
                                            tierForm.toKl
                                        }
                                        onChange={(e) =>
                                            setTierForm({
                                                ...tierForm,
                                                toKl:
                                                e.target.value
                                            })
                                        }
                                        placeholder="Leave empty for open-ended"
                                    />

                                </div>

                            </div>


                            <label>
                                Rate (₹/kL)
                            </label>


                            <input
                                type="number"
                                min="0"
                                step="0.01"
                                value={
                                    tierForm.ratePerKl
                                }
                                onChange={(e) =>
                                    setTierForm({
                                        ...tierForm,
                                        ratePerKl:
                                        e.target.value
                                    })
                                }
                                required
                            />


                            <div className="modal-actions">

                                <button
                                    type="button"
                                    className="cancel-btn"
                                    onClick={() =>
                                        setShowTierModal(
                                            false
                                        )
                                    }
                                >
                                    Cancel
                                </button>


                                <button
                                    type="submit"
                                    className="save-btn"
                                >
                                    Save Tier
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}
                    {/* =====================================================
                PAYMENT DELAY CHARGES MODAL
            ===================================================== */}

                    {showPaymentDelayModal && (

                        <div
                            className="tariff-modal-overlay"
                            onClick={() =>
                                setShowPaymentDelayModal(false)
                            }
                        >

                            <div
                                className="tariff-modal payment-delay-modal"
                                onClick={(e) =>
                                    e.stopPropagation()
                                }
                            >

                                <div className="modal-header">

                                    <div>

                                        <h2>
                                            Payment Delay Charges
                                        </h2>

                                        <p>
                                            Configure surcharge amounts based on payment delay days.
                                        </p>

                                    </div>


                                    <button
                                        type="button"
                                        className="modal-close"
                                        onClick={() =>
                                            setShowPaymentDelayModal(false)
                                        }
                                    >
                                        ×
                                    </button>

                                </div>


                                <div className="delay-charge-table">

                                    <div className="delay-charge-header">

                                        <div>
                                            Days
                                        </div>

                                        <div>
                                            Surcharge
                                        </div>

                                        <div>
                                            Action
                                        </div>

                                    </div>


                                    {editingPaymentDelaySlabs.map(
                                        (slab, index) => (

                                            <div
                                                className="delay-charge-row"
                                                key={index}
                                            >

                                                <div>

                                                    <input
                                                        type="number"
                                                        min="0"
                                                        step="1"
                                                        value={slab.days}
                                                        disabled={index === 0}
                                                        onChange={(e) =>
                                                            updatePaymentDelaySlab(
                                                                index,
                                                                'days',
                                                                e.target.value
                                                            )
                                                        }
                                                    />

                                                </div>


                                                <div className="surcharge-input-wrapper">

                                            <span>
                                                ₹
                                            </span>

                                                    <input
                                                        type="number"
                                                        min="0"
                                                        step="0.01"
                                                        value={slab.surcharge}
                                                        disabled={index === 0}
                                                        onChange={(e) =>
                                                            updatePaymentDelaySlab(
                                                                index,
                                                                'surcharge',
                                                                e.target.value
                                                            )
                                                        }
                                                    />

                                                </div>


                                                <div>

                                                    {index === 0 ? (

                                                        <span className="required-slab-label">
                                                    Required
                                                </span>

                                                    ) : (

                                                        <button
                                                            type="button"
                                                            className="remove-delay-slab-btn"
                                                            onClick={() =>
                                                                removePaymentDelaySlab(index)
                                                            }
                                                        >
                                                            ×
                                                        </button>

                                                    )}

                                                </div>

                                            </div>

                                        )
                                    )}

                                </div>


                                <button
                                    type="button"
                                    className="add-delay-slab-btn"
                                    onClick={addPaymentDelaySlab}
                                >
                                    + Add Slab
                                </button>


                                <div className="delay-charge-note">

                            <span>
                                ℹ
                            </span>

                                    <p>
                                        The surcharge is applied according to the configured payment-delay slab.
                                    </p>

                                </div>


                                <div className="modal-actions">

                                    <button
                                        type="button"
                                        className="cancel-btn"
                                        onClick={() =>
                                            setShowPaymentDelayModal(false)
                                        }
                                    >
                                        Cancel
                                    </button>


                                    <button
                                        type="button"
                                        className="save-btn"
                                        onClick={savePaymentDelaySettings}
                                    >
                                        Save Charges
                                    </button>

                                </div>

                            </div>

                        </div>

                    )}

                </>

            )}

        </div>
    )
}

export default TariffPlans

