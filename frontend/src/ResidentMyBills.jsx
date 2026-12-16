import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './ResidentMyBills.css'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx";

function ResidentMyBills() {

    const navigate = useNavigate()

    const [billData, setBillData] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const resident = JSON.parse(
        localStorage.getItem('resident')
    )

    const userId = resident?.id
    const token = localStorage.getItem('residentToken')

    const handleLogout = () => {
        localStorage.removeItem('resident')
        localStorage.removeItem('residentEmail')
        navigate('/signin')
    }

    useEffect(() => {

        if (!userId) {
            setError('Resident information not found.')
            setLoading(false)
            return
        }

        const token = localStorage.getItem('residentToken')

        fetch(
            `/api/resident/bills?userId=${userId}`,
            {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            }
        )
            .then(response => {

                if (!response.ok) {
                    throw new Error('Failed to load bills.')
                }

                return response.json()
            })
            .then(data => {
                setBillData(data)
                setLoading(false)
            })
            .catch(error => {
                console.error(error)
                setError('Unable to load your bills.')
                setLoading(false)
            })

    }, [userId])


    const formatCurrency = (amount) => {

        return new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR',
            minimumFractionDigits: 2
        }).format(amount || 0)

    }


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


    if (loading) {

        return (
            <>
                <div className="bills-loading">
                    Loading your bills...
                </div>

                <AIAssistant />
            </>
        )
    }


    if (error) {

        return (
            <>
                <div className="bills-error">
                    {error}
                </div>

                <AIAssistant />
            </>
        )
    }


    const bills = billData?.bills || []


    return (
        <>
            {/* COMMUNITY INFO */}

            <section className="bills-community">

                <div>



                    <h3>
                        View your water bills, payment history
                        and outstanding balance.
                    </h3>

                </div>


                <div className="community-drop">
                    ₹
                </div>

            </section>


            {/* SUMMARY */}

            <section className="bill-summary">

                <div className="bill-summary-card">

                    <div className="bill-summary-icon">
                        ₹
                    </div>

                    <div>

                        <span>
                            Outstanding Balance
                        </span>

                        <strong>
                            {formatCurrency(
                                bills.reduce(
                                    (total, bill) => {
                                        if (
                                            bill.status?.toUpperCase() === 'PAID'
                                        ) {
                                            return total
                                        }

                                        return (
                                            total +
                                            Number(
                                                bill.remainingAmount || 0
                                            )
                                        )
                                    },
                                    0
                                )
                            )}
                        </strong>

                    </div>

                </div>


                <div className="bill-summary-card">

                    <div className="bill-summary-icon">
                        !
                    </div>

                    <div>

                        <span>
                            Pending Bills
                        </span>

                        <strong>
                            {
                                bills.filter(
                                    bill => bill.status?.toUpperCase() !== 'PAID'
                                ).length
                            }
                        </strong>

                    </div>

                </div>


                <div className="bill-summary-card">

                    <div className="bill-summary-icon">
                        ▣
                    </div>

                    <div>

                        <span>
                            Flat Number
                        </span>

                        <strong>
                            {billData?.flatNumber || '-'}
                        </strong>

                    </div>

                </div>

            </section>


            {/* BILL LIST */}

            <section className="bills-section">

                <div className="section-title">

                    <span>
                        BILLING HISTORY
                    </span>

                    <h2>
                        Your bills
                    </h2>

                </div>


                {bills.length === 0 ? (

                    <div className="no-bills">

                        <div className="no-bills-icon">
                            ✓
                        </div>

                        <h3>
                            No bills available
                        </h3>

                        <p>
                            Your generated bills will appear here.
                        </p>

                    </div>

                ) : (

                    <div className="bill-list">

                        <table className="bills-table">

                            <thead>

                            <tr>
                                <th>INVOICE</th>
                                <th>ISSUE DATE</th>
                                <th>DUE DATE</th>
                                <th>VOLUME (KL)</th>
                                <th>TOTAL AMOUNT</th>
                                <th>STATUS</th>
                                <th>ACTIONS</th>
                            </tr>

                            </thead>


                            <tbody>

                            {bills.map((bill) => (

                                <tr key={bill.invoiceId}>

                                    <td>
                                        <strong>
                                            {bill.invoiceNumber ||
                                                `INV-${bill.invoiceId}`}
                                        </strong>
                                    </td>

                                    <td>
                                        <strong>
                                            {formatDate(
                                                bill.generatedAt
                                            )}
                                        </strong>
                                    </td>

                                    <td>
                                        <strong>
                                            {formatDate(
                                                bill.dueDate
                                            )}
                                        </strong>
                                    </td>

                                    <td>
                                        <strong>
                                            {Number(
                                                bill.consumptionKl || 0
                                            ).toFixed(2)} kL
                                        </strong>
                                    </td>

                                    <td>
                                        <strong>
                                            {formatCurrency(
                                                bill.totalAmount
                                            )}
                                        </strong>
                                    </td>

                                    <td>

                                         <span
                                             className={`bill-status ${
                                                 bill.status?.toUpperCase() === 'PAID'
                                                     ? 'paid'
                                                     : 'unpaid'
                                             }`}
                                         >
    {bill.status?.toUpperCase() === 'PAID'
        ? 'PAID'
        : 'UNPAID'}
</span>

                                    </td>

                                    <td>

                                        <div className="bill-table-actions">

                                            <button
                                                className="view-bill-btn"
                                                onClick={() =>
                                                    navigate(
                                                        `/resident/bills/${bill.invoiceId}`
                                                    )
                                                }
                                            >
                                                View
                                            </button>


                                            {bill.status?.toUpperCase() !== 'PAID' && (

                                                <button
                                                    className="bill-pay-btn"
                                                    onClick={() =>
                                                        navigate(
                                                            `/resident/bills/${bill.invoiceId}`
                                                        )
                                                    }
                                                >
                                                    Pay
                                                </button>

                                            )}


                                            <button
                                                className="download-bill-btn"
                                                onClick={() =>
                                                    window.open(
                                                        `/api/resident/bills/${bill.invoiceId}/download?userId=${userId}`,
                                                        '_blank'
                                                    )
                                                }
                                                title="Download Bill"
                                            >
                                                <span>↓</span>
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


            <AIAssistant />

        </>
    )
}

export default ResidentMyBills