import { useNavigate } from 'react-router-dom'

function AdminVerification() {

    const navigate = useNavigate()

    const adminData =
        JSON.parse(
            localStorage.getItem('admin') || '{}'
        )

    const verificationStatus =
        String(
            adminData.verificationStatus || ''
        ).toUpperCase()

    const rejectionReason =
        adminData.rejectionReason || ''

    const isRejected =
        verificationStatus === 'REJECTED'

    return (
        <div className="admin-verification-page">

            <div
                className={
                    `admin-verification-card ${
                        isRejected
                            ? 'verification-rejected'
                            : 'verification-pending'
                    }`
                }
            >

                {/* STATUS ICON */}

                <div
                    className={
                        `admin-verification-icon ${
                            isRejected
                                ? 'rejected-icon'
                                : 'pending-icon'
                        }`
                    }
                >
                    {isRejected ? '!' : '⏳'}
                </div>


                {/* REJECTED */}

                {isRejected ? (

                    <div className="verification-content">

                        <div className="verification-label rejected-label">
                            REGISTRATION VERIFICATION
                        </div>

                        <h1>
                            Verification Rejected
                        </h1>

                        <p className="verification-description">
                            Your Community Admin registration
                            application has been rejected by the
                            Main Admin.
                        </p>


                        {/* REJECTION REASON */}

                        <div className="verification-reason">

                            <div className="reason-title">
                                Reason / Instruction
                            </div>

                            <p>
                                {rejectionReason}
                            </p>

                        </div>


                        {/* RESUBMIT */}

                        <button
                            type="button"
                            className="verification-resubmit-btn"
                            onClick={() =>
                                navigate('/register/admin')
                            }
                        >
                            Resubmit Application
                        </button>

                    </div>

                ) : (

                    /* PENDING */

                    <div className="verification-content">

                        <div className="verification-label pending-label">
                            REGISTRATION VERIFICATION
                        </div>

                        <h1>
                            Verification Pending
                        </h1>

                        <p className="verification-description">
                            Your Community Admin registration
                            application has been submitted
                            successfully.
                        </p>

                        <p className="verification-description">
                            Your documents are currently being
                            reviewed by the Main Admin.
                        </p>


                        <div className="verification-status-box">

                            <span>
                                Application Status
                            </span>

                            <strong>
                                PENDING
                            </strong>

                        </div>


                        <p className="verification-note">
                            You will get full access to the
                            Community Admin portal after your
                            application is approved.
                        </p>

                    </div>

                )}

            </div>

        </div>
    )
}

export default AdminVerification