import { useEffect, useState } from 'react'
import './Recommendations.css'
import AIAssistant from './components/AIAssistant/AIAssistant'

function Recommendations() {

    const [searchTerm, setSearchTerm] = useState('')
    const [recommendations, setRecommendations] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {

        const fetchRecommendations = async () => {

            try {

                setLoading(true)
                setError('')

                const token =
                    localStorage.getItem('token') ||
                    localStorage.getItem('residentToken')

                if (!token) {
                    throw new Error('Authentication token not found')
                }

                const response = await fetch(
                    '/api/recommendations',
                    {
                        method: 'GET',
                        headers: {
                            'Authorization': `Bearer ${token}`,
                            'Content-Type': 'application/json'
                        }
                    }
                )

                if (!response.ok) {
                    throw new Error(
                        'Failed to load recommendations'
                    )
                }

                const data = await response.json()

                setRecommendations(
                    Array.isArray(data) ? data : []
                )

            } catch (error) {

                console.error(
                    'Error loading recommendations:',
                    error
                )

                setError(
                    'Unable to load recommendations right now.'
                )

            } finally {

                setLoading(false)

            }
        }

        fetchRecommendations()

    }, [])

    const filteredRecommendations =
        recommendations.filter((recommendation) =>
            `${recommendation.title} ${recommendation.description}`
                .toLowerCase()
                .includes(searchTerm.toLowerCase())
        )

    return (
        <>
            <section className="recommendations-container">

                {/* TOP SECTION */}
                <div className="recommendations-heading">

                    <div>

                        <span className="recommendations-label">
                            PERSONALIZED FOR YOU
                        </span>

                        <h2>
                            Smart Water-Saving Tips
                        </h2>

                        <p>
                            Personalized recommendations based on
                            your household water usage and billing activity.
                        </p>

                    </div>

                    {/* SEARCH */}
                    <div className="recommendations-search">

                        <span className="search-icon">
                            ⌕
                        </span>

                        <input
                            type="text"
                            placeholder="Search recommendations..."
                            value={searchTerm}
                            onChange={(e) =>
                                setSearchTerm(e.target.value)
                            }
                        />

                    </div>

                </div>


                {/* RECOMMENDATIONS */}
                <div className="recommendation-list">

                    {loading ? (

                        <div className="recommendations-empty">

                            <h3>
                                Loading recommendations...
                            </h3>

                        </div>

                    ) : error ? (

                        <div className="recommendations-empty">

                            <h3>
                                {error}
                            </h3>

                        </div>

                    ) : filteredRecommendations.length > 0 ? (

                        filteredRecommendations.map(
                            (recommendation, index) => (

                                <div
                                    className="recommendation-item"
                                    key={recommendation.id}
                                >

                                    <div className="recommendation-number">
                                        {index + 1}
                                    </div>

                                    <div className="recommendation-content">

                                        <h3>
                                            {recommendation.title}
                                        </h3>

                                        <p>
                                            {recommendation.description}
                                        </p>

                                    </div>

                                    <div className="recommendation-light">
                                        💡
                                    </div>

                                </div>

                            )
                        )

                    ) : (

                        <div className="recommendations-empty">

                            <span>
                                ⌕
                            </span>

                            <h3>
                                No recommendations available
                            </h3>

                            <p>
                                New water-saving tips will appear when updated usage information is available.
                            </p>

                        </div>

                    )}

                </div>


                {/* INFORMATION NOTE */}
                <div className="recommendations-footer">

                    <div className="recommendations-footer-icon">
                        ✦
                    </div>

                    <div>

                        <strong>
                            Personalized recommendations
                        </strong>

                        <p>
                            New recommendations will be generated
                            when updated water usage or billing
                            information becomes available.
                        </p>

                    </div>

                </div>

            </section>

            <AIAssistant />
        </>
    )
}

export default Recommendations