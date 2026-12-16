import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import './ResidentBillDetails.css'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx";

function ResidentBillDetails() {

    const navigate = useNavigate()
    const { invoiceId } = useParams()

    const [resident, setResident] = useState(null)
    const [bill, setBill] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')


    useEffect(() => {

        const storedResident =
            JSON.parse(localStorage.getItem('resident'))

        setResident(storedResident)

        if (!storedResident?.id) {
            setError('Resident information not found.')
            setLoading(false)
            return
        }

        fetch(
            `/api/resident/bills/${invoiceId}?userId=${storedResident.id}`,
            {
                headers: {
                    Authorization: `Bearer ${localStorage.getItem('residentToken')}`
                }
            }
        )
            .then(response => {

                if (!response.ok) {
                    throw new Error('Failed to load bill details')
                }

                return response.json()
            })
            .then(data => {

                console.log(
                    'BILL DETAILS FROM BACKEND:',
                    JSON.stringify(data, null, 2)
                )

                setBill(data)
                setLoading(false)
            })
            .catch(error => {

                console.error(error)
                setError('Unable to load bill details.')
                setLoading(false)
            })

    }, [invoiceId])


    const handlePayNow = async () => {

        try {

            if (!resident?.id) {
                alert('Resident information not found.')
                return
            }

            if (!bill?.invoiceId) {
                alert('Invoice information not found.')
                return
            }

            if (bill.status?.toUpperCase() === 'PAID') {
                alert('This bill is already fully paid.')
                return
            }

            /* LOAD RAZORPAY CHECKOUT */

            if (!window.Razorpay) {

                await new Promise((resolve, reject) => {

                    const script =
                        document.createElement('script')

                    script.src =
                        'https://checkout.razorpay.com/v1/checkout.js'

                    script.onload = resolve

                    script.onerror = () =>
                        reject(
                            new Error(
                                'Failed to load Razorpay Checkout'
                            )
                        )

                    document.body.appendChild(script)

                })
            }


            /* CREATE RAZORPAY ORDER */

            const response = await fetch(
                `/api/razorpay/order?userId=${resident.id}&invoiceId=${bill.invoiceId}`,
                {
                    method: 'POST'
                }
            )


            if (!response.ok) {

                const errorText =
                    await response.text()

                throw new Error(
                    errorText ||
                    'Failed to create Razorpay order'
                )
            }


            const order =
                await response.json()


            /* RAZORPAY CHECKOUT */

            const options = {

                key: order.keyId,

                amount: order.amount,

                currency: order.currency,

                name: 'Water Master',

                description:
                    `Water Bill - ${order.invoiceNumber}`,

                order_id: order.orderId,

                prefill: {
                    name: order.residentName,
                    email: order.residentEmail
                },

                theme: {
                    color: '#0ea5e9'
                },


                /* PAYMENT SUCCESS */

                handler: async function (paymentResponse) {

                    try {

                        console.log(
                            'Razorpay Payment Response:',
                            paymentResponse
                        )


                        const verifyResponse =
                            await fetch(
                                '/api/razorpay/verify',
                                {
                                    method: 'POST',

                                    headers: {
                                        'Content-Type':
                                            'application/json'
                                    },

                                    body: JSON.stringify({

                                        userId:
                                        resident.id,

                                        invoiceId:
                                        bill.invoiceId,

                                        razorpayOrderId:
                                        paymentResponse
                                            .razorpay_order_id,

                                        razorpayPaymentId:
                                        paymentResponse
                                            .razorpay_payment_id,

                                        razorpaySignature:
                                        paymentResponse
                                            .razorpay_signature

                                    })
                                }
                            )


                        const verifyData =
                            await verifyResponse.json()


                        if (!verifyResponse.ok) {

                            throw new Error(
                                verifyData.message ||
                                'Payment verification failed'
                            )
                        }


                        console.log(
                            'Payment Verification:',
                            verifyData
                        )


                        alert(
                            'Payment successful! Your bill has been paid.'
                        )


                        window.location.reload()

                    }
                    catch (error) {

                        console.error(
                            'Payment verification error:',
                            error
                        )

                        alert(
                            error.message ||
                            'Payment verification failed. Please contact support.'
                        )

                    }

                },


                /* CHECKOUT CLOSED */

                modal: {

                    ondismiss: function () {

                        console.log(
                            'Razorpay Checkout closed by resident'
                        )

                    }

                }

            }


            const razorpay =
                new window.Razorpay(options)


            /* PAYMENT FAILED */

            razorpay.on(
                'payment.failed',
                function (response) {

                    console.error(
                        'Razorpay Payment Failed:',
                        response.error
                    )

                    alert(
                        response.error?.description ||
                        'Payment failed. Please try again.'
                    )

                }
            )


            razorpay.open()

        }
        catch (error) {

            console.error(
                'Payment Error:',
                error
            )

            alert(
                error.message ||
                'Unable to start payment. Please try again.'
            )

        }

    }


    /* =====================================================
       LOADING
       ===================================================== */

    if (loading) {

        return (
            <>
                <div className="bill-details-loading">
                    <p>
                        Loading bill details...
                    </p>
                </div>

                <AIAssistant />
            </>
        )

    }


    /* =====================================================
       ERROR
       ===================================================== */

    if (error || !bill) {

        return (
            <>
                <div className="bill-details-loading">

                    <div className="bill-error-box">

                        <h2>
                            Unable to Load Bill
                        </h2>

                        <p>
                            {error}
                        </p>

                        <button
                            onClick={() =>
                                navigate('/resident/bills')
                            }
                            className="back-bills-btn"
                        >
                            ← Back to My Bills
                        </button>

                    </div>

                </div>

                <AIAssistant />
            </>
        )

    }


    /* =====================================================
       BILL DETAILS
       ===================================================== */

    const lateFeeItem = bill.items?.find(
        item =>
            item.itemType?.toUpperCase() === 'LATE_FEE'
    )

    const lateFeeAmount = Number(
        lateFeeItem?.amount || 0
    )


    const tariffTierItems =
        bill.items?.filter(
            item =>
                item.itemType?.toUpperCase() ===
                'TARIFF'
        ) || []


    return (
        <>
            {/* BACK BUTTON */}

            <button
                className="back-bills-btn"
                onClick={() =>
                    navigate('/resident/bills')
                }
            >
                ← Back to My Bills
            </button>


            {/* BILL HEADER */}

            <section className="bill-detail-header">

                <div>

                    <span className="bill-detail-label">
                        INVOICE NUMBER
                    </span>

                    <h2>
                        {bill.invoiceNumber}
                    </h2>

                    <p>
                        {bill.billingCycle}
                    </p>

                </div>

                <div
                    className={`bill-status-large ${
                        bill.status?.toUpperCase() === 'PAID'
                            ? 'paid'
                            : 'unpaid'
                    }`}
                >
                    {bill.status?.toUpperCase() === 'PAID'
                        ? 'PAID'
                        : 'UNPAID'}
                </div>


            </section>


            {/* BASIC INFORMATION */}

            <section className="bill-info-grid">

                <div className="bill-info-card">

                    <span>
                        Flat Number
                    </span>

                    <strong>
                        {bill.flatNumber || '—'}
                    </strong>

                </div>


                <div className="bill-info-card">

                    <span>
                        Meter Number
                    </span>

                    <strong>
                        {bill.meterNumber || '—'}
                    </strong>

                </div>


                <div className="bill-info-card">

                    <span>
                        Consumption
                    </span>

                    <strong>
                        {bill.consumptionKl} KL
                    </strong>

                </div>


                <div className="bill-info-card">

                    <span>
                        Due Date
                    </span>

                    <strong>
                        {bill.dueDate || '—'}
                    </strong>

                </div>

            </section>



            {/* BILL SUMMARY */}

            <section className="bill-section">

                <div className="bill-section-title">

                    <h2>
                        Bill Summary
                    </h2>

                </div>


                <div className="bill-summary-box">




                    {/* BASE WATER PRICE */}

                    <div className="bill-summary-row">

            <span>
                Base Water Price
            </span>

                        <strong>
                            {Number(
                                bill.consumptionKl || 0
                            ).toFixed(2)} KL × ₹
                            {Number(
                                bill.baseWaterRate || 0
                            ).toFixed(2)}/KL = ₹
                            {Number(
                                bill.baseWaterPrice || 0
                            ).toFixed(2)}
                        </strong>

                    </div>


                    {/* Tariff Breakdown */}

                    <div className="bill-summary-row tariff-breakdown-summary">

                        <div style={{ width: '100%' }}>

        <span className="bill-summary-label">
            Tariff Breakdown
        </span>

                            <div className="tariff-breakdown-table">

                                {tariffTierItems.length === 0 ? (

                                    <span className="bill-summary-value">
                    No tariff details available
                </span>

                                ) : (

                                    <>

                                        <div className="tariff-breakdown-header">
                                            <span>Tier</span>
                                            <span>Usage</span>
                                            <span>Rate</span>
                                            <span>Amount</span>
                                        </div>

                                        {tariffTierItems.map((item, index) => (

                                            <div
                                                key={`tariff-summary-${index}`}
                                                className="tariff-breakdown-row"
                                            >

                            <span>
                                {item.description ||
                                    `Tier ${index + 1}`}
                            </span>

                                                <span>
                                {Number(
                                    item.quantity || 0
                                ).toLocaleString('en-IN', {
                                    minimumFractionDigits: 2,
                                    maximumFractionDigits: 2
                                })}{' '}
                                                    kL
                            </span>

                                                <span>
                                ₹
                                                    {Number(
                                                        item.rate || 0
                                                    ).toLocaleString('en-IN', {
                                                        minimumFractionDigits: 2,
                                                        maximumFractionDigits: 2
                                                    })}/kL
                            </span>

                                                <strong>
                                                    ₹
                                                    {Number(
                                                        item.amount || 0
                                                    ).toLocaleString('en-IN', {
                                                        minimumFractionDigits: 2,
                                                        maximumFractionDigits: 2
                                                    })}
                                                </strong>

                                            </div>

                                        ))}

                                    </>

                                )}

                            </div>

                        </div>

                    </div>


                    {/* WATER CONSUMPTION CHARGE */}

                    <div className="bill-summary-row">

            <span>
                Water Consumption Charge
            </span>

                        <strong>
                            ₹{(
                            Number(bill.baseWaterPrice || 0) +
                            Number(bill.waterCharge || 0)
                        ).toFixed(2)}
                        </strong>

                    </div>


                    {/* COMMUNITY WATER COST */}

                    <div className="bill-summary-row">

            <span>
                Community Water Cost Allocation
            </span>

                        <strong>
                            ₹{Number(
                            bill.sharedAreaCharge || 0
                        ).toFixed(2)}
                        </strong>

                    </div>


                    {/* PAYMENT DELAY / LATE FEE */}

                    <div className="bill-summary-row">

            <span>
                Payment Delay Fee
            </span>

                        <strong>
                            ₹{(
                            bill.status?.toUpperCase() === 'PAID'
                                ? 0
                                : lateFeeAmount
                        ).toFixed(2)}
                        </strong>

                    </div>


                    {/* DIVIDER */}

                    <div className="bill-summary-divider">
                    </div>


                    {/* TOTAL */}

                    <div className="bill-summary-row bill-total-row">

            <span>
                Total Amount
            </span>

                        <strong>
                            ₹{Number(
                            bill.totalAmount || 0
                        ).toFixed(2)}
                        </strong>

                    </div>


                    {/* PAID */}

                    <div className="bill-summary-row paid-row">

            <span>
                Amount Paid
            </span>

                        <strong>
                            ₹{(
                            bill.status?.toUpperCase() === 'PAID'
                                ? Number(bill.totalAmount || 0)
                                : Number(bill.paidAmount || 0)
                        ).toFixed(2)}
                        </strong>

                    </div>


                    {/* REMAINING */}

                    <div className="bill-summary-row remaining-row">

            <span>
                Remaining Amount
            </span>

                        <strong>
                            ₹{(
                            bill.status?.toUpperCase() === 'PAID'
                                ? 0
                                : Number(bill.remainingAmount || 0)
                        ).toFixed(2)}
                        </strong>

                    </div>

                </div>

            </section>






            {/* PAYMENT HISTORY */}

            <section className="bill-section">

                <div className="bill-section-title">

                    <div>

                        <h2>
                            Payment History
                        </h2>

                        <p>
                            Payments made against this bill
                        </p>

                    </div>

                </div>


                {bill.payments?.length > 0 ? (

                    <div className="bill-table-wrapper">

                        <table className="bill-table">

                            <thead>

                            <tr>

                                <th>
                                    Date
                                </th>

                                <th>
                                    Payment Method
                                </th>

                                <th>
                                    Reference
                                </th>

                                <th>
                                    Amount
                                </th>

                            </tr>

                            </thead>


                            <tbody>

                            {bill.payments.map(
                                (payment, index) => (

                                    <tr key={index}>

                                        <td>
                                            {payment.paymentDate
                                                ? new Date(
                                                    payment.paymentDate
                                                ).toLocaleDateString()
                                                : '—'}
                                        </td>


                                        <td>
                                            {payment.paymentMethod}
                                        </td>


                                        <td>
                                            {payment.referenceNumber ||
                                                '—'}
                                        </td>


                                        <td>
                                            <strong>
                                                ₹{Number(
                                                payment.amount || 0
                                            ).toFixed(2)}
                                            </strong>
                                        </td>

                                    </tr>

                                )
                            )}

                            </tbody>

                        </table>

                    </div>

                ) : (

                    <div className="no-payments">

                        <span>
                            ₹
                        </span>

                        <p>
                            No payments have been made for this bill yet.
                        </p>

                    </div>

                )}

            </section>


            {/* PAYMENT ACTION */}
            {bill.status?.toUpperCase() !== 'PAID' && (

                <section className="bill-payment-action">

                    <div>

                        <span>
                            Amount Due
                        </span>

                        <strong>
                            ₹{(
                            bill.status?.toUpperCase() === 'PAID'
                                ? 0
                                : Number(bill.remainingAmount || 0)
                        ).toFixed(2)}
                        </strong>

                    </div>


                    <button
                        className="bill-pay-btn"
                        onClick={handlePayNow}
                    >
                        Pay Now
                    </button>

                </section>

            )}


            <AIAssistant />
        </>
    )
}

export default ResidentBillDetails