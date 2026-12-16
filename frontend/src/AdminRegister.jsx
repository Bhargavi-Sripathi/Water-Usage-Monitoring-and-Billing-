import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './AdminRegister.css'
import AIAssistant from "./components/AIAssistant/AIAssistant.jsx";

function AdminRegister() {

    const navigate = useNavigate()

    const [formData, setFormData] = useState({
        communityName: '',
        fullName: '',
        email: '',
        mobile: '',
        password: '',
        confirmPassword: '',
        governmentIdDocument: null,
        communityProofDocument: null,
    })

    const [loading, setLoading] = useState(false)
    const [showPassword, setShowPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)

    const handleChange = (e) => {

        const { name, value, files } = e.target

        setFormData(prev => ({
            ...prev,
            [name]: files
                ? files[0]
                : value
        }))
    }

    const handleSubmit = async (e) => {

        e.preventDefault()

        if (
            !formData.communityName.trim() ||
            !formData.fullName.trim() ||
            !formData.email.trim() ||
            !formData.mobile.trim() ||
            !formData.password ||
            !formData.confirmPassword ||
            !formData.governmentIdDocument ||
            !formData.communityProofDocument
        ) {

            alert('Please fill all fields and upload a supporting document')
            return
        }


        if (
            formData.password !==
            formData.confirmPassword
        ) {

            alert(
                'Password and Confirm Password do not match'
            )

            return
        }


        if (
            !/^[0-9]{10}$/.test(
                formData.mobile
            )
        ) {

            alert(
                'Please enter a valid 10-digit phone number'
            )

            return
        }


        setLoading(true)


        try {

            const formDataToSend = new FormData()

            formDataToSend.append(
                'communityName',
                formData.communityName.trim()
            )

            formDataToSend.append(
                'fullName',
                formData.fullName.trim()
            )

            formDataToSend.append(
                'email',
                formData.email.trim()
            )

            formDataToSend.append(
                'mobile',
                formData.mobile.trim()
            )

            formDataToSend.append(
                'password',
                formData.password
            )

            formDataToSend.append(
                'confirmPassword',
                formData.confirmPassword
            )
            formDataToSend.append(
                'governmentIdDocument',
                formData.governmentIdDocument
            )

            formDataToSend.append(
                'communityProofDocument',
                formData.communityProofDocument
            )

            const response = await fetch(
                '/api/auth/register/admin',
                {
                    method: 'POST',
                    body: formDataToSend
                }
            )


            const responseText =
                await response.text()


            console.log(
                'Registration status:',
                response.status
            )

            console.log(
                'Registration response:',
                responseText
            )


            let data = null


            try {

                data =
                    responseText
                        ? JSON.parse(responseText)
                        : null

            } catch {

                data = responseText
            }


            if (!response.ok) {

                const errorMessage =
                    typeof data === 'object' &&
                    data !== null
                        ? data.message
                        : data


                throw new Error(
                    errorMessage ||
                    'Admin registration failed'
                )
            }


            alert(
                'Registration submitted successfully. Your application is pending verification by the Main Admin.'
            )


            navigate('/signin')


        } catch (error) {

            console.error(
                'Registration error:',
                error
            )

            alert(
                error.message ||
                'Failed to create admin account'
            )

        } finally {

            setLoading(false)
        }
    }


    return (

        <div className="admin-register-page">

            {/* LEFT PANEL */}

            <section className="admin-register-info">

                <div className="admin-register-brand">

                    <div className="admin-register-logo"
                         translate="no">
                        W
                    </div>

                    <div>

                        <h2>
                            Water Master
                        </h2>

                        <span>
                            Smart Community Water Management
                        </span>

                    </div>

                </div>


                <div className="admin-register-intro">

                    <span className="admin-register-label">
                        COMMUNITY ADMINISTRATION
                    </span>

                    <h1>
                        Manage your community's
                        <br />
                        water system smarter.
                    </h1>

                    <p>
                        Create your Community Admin account
                        to manage residents, meter readings,
                        billing, reports and water usage.
                    </p>

                </div>


                <div className="admin-register-note">

                    <div className="note-icon">
                        ✓
                    </div>

                    <div>

                        <strong>
                            One platform for your community
                        </strong>

                        <span>
                            Manage water consumption and
                            billing from one place.
                        </span>

                    </div>

                </div>

            </section>


            {/* RIGHT PANEL */}

            <section className="admin-register-form-area">

                <form
                    className="admin-register-card"
                    onSubmit={handleSubmit}
                >

                    <div className="admin-form-header">

                        <span>
                            CREATE ACCOUNT
                        </span>

                        <h2>
                            Community Admin Registration
                        </h2>

                        <p>
                            Enter your community and administrator
                            details to get started.
                        </p>

                    </div>


                    {/* COMMUNITY DETAILS */}

                    <div className="admin-form-section">

                        <div className="admin-section-heading">

                            <div className="admin-section-number">
                                01
                            </div>

                            <div>

                                <h3>
                                    Community Details
                                </h3>

                            </div>

                        </div>


                        <div className="admin-input-group">

                            <label>
                                Community Name
                            </label>

                            <input
                                type="text"
                                name="communityName"
                                placeholder="Enter community name"
                                value={formData.communityName}
                                onChange={handleChange}
                                required
                            />

                        </div>

                    </div>


                    {/* ADMIN DETAILS */}

                    <div className="admin-form-section">

                        <div className="admin-section-heading">

                            <div className="admin-section-number">
                                02
                            </div>

                            <div>

                                <h3>
                                    Administrator Details
                                </h3>

                            </div>

                        </div>


                        <div className="admin-input-grid">

                            <div className="admin-input-group">

                                <label>
                                    Admin Name
                                </label>

                                <input
                                    type="text"
                                    name="fullName"
                                    placeholder="Enter admin name"
                                    value={formData.fullName}
                                    onChange={handleChange}
                                    required
                                />

                            </div>


                            <div className="admin-input-group">

                                <label>
                                    Phone Number
                                </label>

                                <input
                                    type="tel"
                                    name="mobile"
                                    placeholder="10-digit phone number"
                                    value={formData.mobile}
                                    onChange={handleChange}
                                    maxLength="10"
                                    required
                                />

                            </div>


                            <div className="admin-input-group admin-full-width">

                                <label>
                                    Admin Email
                                </label>

                                <input
                                    type="email"
                                    name="email"
                                    placeholder="Enter admin email"
                                    value={formData.email}
                                    onChange={handleChange}
                                    required
                                />

                            </div>

                        </div>

                    </div>


                    {/* DOCUMENT VERIFICATION */}

                    <div className="admin-form-section">

                        <div className="admin-section-heading">

                            <div className="admin-section-number">
                                03
                            </div>

                            <div>
                                <h3>
                                    Document Verification
                                </h3>
                            </div>

                        </div>

                        <div className="admin-document-grid">

                            {/* GOVERNMENT ID */}

                            <div className="admin-input-group">

                                <label>
                                    Government ID / Authorization Proof
                                </label>

                                <input
                                    type="file"
                                    name="governmentIdDocument"
                                    accept=".pdf,.jpg,.jpeg,.png"
                                    onChange={handleChange}
                                    required
                                />

                                <small className="admin-document-help">
                                    Upload a valid government ID or authorization proof.
                                </small>

                            </div>


                            {/* COMMUNITY PROOF */}

                            <div className="admin-input-group">

                                <label>
                                    Community / Apartment Proof
                                </label>

                                <input
                                    type="file"
                                    name="communityProofDocument"
                                    accept=".pdf,.jpg,.jpeg,.png"
                                    onChange={handleChange}
                                    required
                                />

                                <small className="admin-document-help">
                                    Upload a valid community or apartment-related proof.
                                </small>

                            </div>

                        </div>

                    </div>


                    {/* ACCOUNT SECURITY */}

                    <div className="admin-form-section">

                        <div className="admin-section-heading">

                            <div className="admin-section-number">
                                04
                            </div>

                            <div>

                                <h3>
                                    Account Security
                                </h3>

                            </div>

                        </div>


                        <div className="admin-input-grid">


                            <div className="admin-input-group">

                                <label>
                                    Password
                                </label>

                                <div className="password-input-wrapper">

                                    <input
                                        type={
                                            showPassword
                                                ? 'text'
                                                : 'password'
                                        }
                                        name="password"
                                        placeholder="Create password"
                                        value={formData.password}
                                        onChange={handleChange}
                                        required
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle-btn"
                                        onClick={() =>
                                            setShowPassword(prev => !prev)
                                        }
                                        aria-label={
                                            showPassword
                                                ? 'Hide password'
                                                : 'Show password'
                                        }
                                    >
                                        {showPassword ? '👁️‍' : '👁'}
                                    </button>

                                </div>

                            </div>
                            <div className="admin-input-group">

                                <label>
                                    Confirm Password
                                </label>

                                <div className="password-input-wrapper">

                                    <input
                                        type={
                                            showConfirmPassword
                                                ? 'text'
                                                : 'password'
                                        }
                                        name="confirmPassword"
                                        placeholder="Confirm password"
                                        value={formData.confirmPassword}
                                        onChange={handleChange}
                                        required
                                    />

                                    <button
                                        type="button"
                                        className="password-toggle-btn"
                                        onClick={() =>
                                            setShowConfirmPassword(
                                                prev => !prev
                                            )
                                        }
                                        aria-label={
                                            showConfirmPassword
                                                ? 'Hide password'
                                                : 'Show password'
                                        }
                                    >
                                        {showConfirmPassword ? '👁️‍️' : '👁'}
                                    </button>

                                </div>

                            </div>

                        </div>

                    </div>


                    {/* SUBMIT BUTTON */}

                    <button
                        type="submit"
                        className="admin-create-btn"
                        disabled={loading}
                    >

                        {loading
                            ? 'Creating Account...'
                            : 'Create Community Admin Account'
                        }

                    </button>


                    {/* SIGN IN */}

                    <div className="admin-signin">

                        <span>
                            Already have a Community Admin account?
                        </span>

                        <button
                            type="button"
                            onClick={() =>
                                navigate('/signin')
                            }
                        >
                            Sign In
                        </button>

                    </div>

                </form>

            </section>
            <AIAssistant />
        </div>
    )
}

export default AdminRegister