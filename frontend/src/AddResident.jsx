import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './AddResident.css'

function AddResident({ embedded = false }) {

    const navigate = useNavigate()

    const [formData, setFormData] = useState({
        fullName: '',
        email: '',
        mobile: '',
        flatNumber: '',
        meterNumber: ''
    })

    const [loading, setLoading] = useState(false)


    // ==========================================
    // HANDLE INPUT CHANGES
    // ==========================================

    const handleChange = (e) => {

        const { name, value } = e.target

        setFormData(prev => ({
            ...prev,
            [name]: value
        }))
    }


    // ==========================================
    // HANDLE FORM SUBMIT
    // ==========================================

    const handleSubmit = async (e) => {

        e.preventDefault()

        if (loading) {
            return
        }

        setLoading(true)

        try {

            // ==========================================
            // GET LOGGED-IN ADMIN
            // ==========================================

            const adminData =
                localStorage.getItem('admin')


            console.log(
                'Admin data:',
                adminData
            )


            if (!adminData) {

                alert(
                    'Admin session not found. Please login again.'
                )

                navigate('/signin')

                return
            }


            // ==========================================
            // PARSE ADMIN DATA
            // ==========================================

            let admin

            try {

                admin = JSON.parse(adminData)

            } catch (error) {

                console.error(
                    'Invalid admin data:',
                    error
                )

                alert(
                    'Invalid admin session. Please login again.'
                )

                localStorage.removeItem('admin')

                navigate('/signin')

                return
            }


            console.log(
                'Logged-in Admin:',
                admin
            )


            // ==========================================
            // GET COMMUNITY ID
            // ==========================================

            const communityId =
                admin?.community?.id


            console.log(
                'Community ID:',
                communityId
            )


            if (!communityId) {

                alert(
                    'Community information not found. Please login again.'
                )

                return
            }


            // ==========================================
            // VALIDATE FORM
            // ==========================================

            if (
                !formData.fullName.trim() ||
                !formData.email.trim() ||
                !formData.mobile.trim() ||
                !formData.flatNumber.trim() ||
                !formData.meterNumber.trim()
            ) {

                alert(
                    'Please fill all fields.'
                )

                return
            }


            // ==========================================
            // VALIDATE MOBILE
            // ==========================================

            if (!/^[0-9]{10}$/.test(formData.mobile)) {

                alert(
                    'Please enter a valid 10-digit mobile number.'
                )

                return
            }


            // ==========================================
            // REGISTER RESIDENT
            // ==========================================

            const response = await fetch(
                '/api/auth/register/resident',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({

                        communityId: communityId,

                        fullName:
                            formData.fullName.trim(),

                        email:
                            formData.email.trim(),

                        mobile:
                            formData.mobile.trim(),

                        flatNumber:
                            formData.flatNumber.trim(),

                        meterNumber:
                            formData.meterNumber.trim()

                    })
                }
            )


            // ==========================================
            // READ BACKEND RESPONSE
            // ==========================================

            const responseText =
                await response.text()


            console.log(
                'Backend status:',
                response.status
            )

            console.log(
                'Backend response:',
                responseText
            )


            // ==========================================
            // HANDLE ERROR
            // ==========================================

            if (!response.ok) {

                let errorMessage =
                    'Failed to add resident.'

                try {

                    const errorData =
                        JSON.parse(responseText)

                    if (errorData?.message) {

                        errorMessage =
                            errorData.message

                    } else if (typeof errorData === 'string') {

                        errorMessage =
                            errorData
                    }

                } catch {

                    if (responseText) {

                        errorMessage =
                            responseText
                    }
                }


                throw new Error(
                    errorMessage
                )
            }


            // ==========================================
            // SUCCESS
            // ==========================================

            console.log(
                'Resident added successfully.'
            )


            alert(
                'Resident added successfully! Invitation email sent.'
            )


            // ==========================================
            // GO TO RESIDENTS PAGE
            // ==========================================

            navigate('/admin/residents')


        } catch (error) {

            console.error(
                'Add resident error:',
                error
            )


            alert(
                error.message ||
                'Failed to add resident.'
            )

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className={`add-resident-page ${embedded ? 'embedded-add-resident-page' : ''}`}>




            {/* ==========================================
                MAIN CONTENT
            ========================================== */}

            <main className="add-resident-main">





                {/* ======================================
                    FORM
                ====================================== */}

                <form
                    className="resident-form"
                    onSubmit={handleSubmit}
                >


                    {/* ==================================
                        PERSONAL INFORMATION
                    ================================== */}

                    <div className="form-section">

                        <div className="form-section-title">

                            <div className="form-number">
                                01
                            </div>


                            <div>

                                <h2>
                                    Personal Information
                                </h2>

                                <p>
                                    Basic details of the resident.
                                </p>

                            </div>

                        </div>


                        <div className="form-grid">


                            {/* FULL NAME */}

                            <div className="input-group full-width">

                                <label>
                                    Full Name
                                </label>


                                <input
                                    type="text"
                                    name="fullName"
                                    placeholder="Enter resident's full name"
                                    value={formData.fullName}
                                    onChange={handleChange}
                                    required
                                />

                            </div>


                            {/* EMAIL */}

                            <div className="input-group">

                                <label>
                                    Email Address
                                </label>


                                <input
                                    type="email"
                                    name="email"
                                    placeholder="resident@example.com"
                                    value={formData.email}
                                    onChange={handleChange}
                                    required
                                />

                            </div>


                            {/* MOBILE */}

                            <div className="input-group">

                                <label>
                                    Mobile Number
                                </label>


                                <input
                                    type="tel"
                                    name="mobile"
                                    placeholder="Enter mobile number"
                                    value={formData.mobile}
                                    onChange={handleChange}
                                    maxLength="10"
                                    required
                                />

                            </div>

                        </div>

                    </div>


                    {/* ==================================
                        HOUSEHOLD INFORMATION
                    ================================== */}

                    <div className="form-section">

                        <div className="form-section-title">

                            <div className="form-number">
                                02
                            </div>


                            <div>

                                <h2>
                                    Household Information
                                </h2>

                                <p>
                                    Details required for water monitoring.
                                </p>

                            </div>

                        </div>


                        <div className="form-grid">


                            {/* FLAT NUMBER */}

                            <div className="input-group">

                                <label>
                                    Flat Number
                                </label>


                                <input
                                    type="text"
                                    name="flatNumber"
                                    placeholder="Example: A-101"
                                    value={formData.flatNumber}
                                    onChange={handleChange}
                                    required
                                />

                            </div>


                            {/* METER NUMBER */}

                            <div className="input-group">

                                <label>
                                    Meter Number
                                </label>


                                <input
                                    type="text"
                                    name="meterNumber"
                                    placeholder="Example: MTR001"
                                    value={formData.meterNumber}
                                    onChange={handleChange}
                                    required
                                />

                            </div>

                        </div>

                    </div>


                    {/* ==================================
                        INFORMATION NOTE
                    ================================== */}

                    <div className="form-note">

                        <span>
                            ⓘ
                        </span>


                        <p>
                            The resident will receive an
                            invitation to create their password
                            and activate their account.
                        </p>

                    </div>


                    {/* ==================================
                        FORM ACTIONS
                    ================================== */}

                    <div className="form-actions">


                        {/* CANCEL */}

                        <button
                            type="button"
                            className="cancel-btn"
                            onClick={() =>
                                navigate('/admin/residents')
                            }
                        >
                            Cancel
                        </button>


                        {/* SUBMIT */}

                        <button
                            type="submit"
                            className="submit-btn"
                            disabled={loading}
                        >

                            {loading
                                ? 'Adding Resident...'
                                : 'Add Resident →'
                            }

                        </button>

                    </div>

                </form>

            </main>

        </div>
    )
}

export default AddResident