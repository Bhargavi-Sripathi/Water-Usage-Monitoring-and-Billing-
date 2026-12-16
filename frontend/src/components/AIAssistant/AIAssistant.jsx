import { useState, useRef } from 'react'
import './AIAssistant.css'


function formatAIText(text) {

    const parts = text.split(/(\*\*.*?\*\*)/g)

    return parts.map((part, index) => {

        if (
            part.startsWith('**') &&
            part.endsWith('**')
        ) {

            return (
                <strong key={index}>
                    {part.slice(2, -2)}
                </strong>
            )

        }

        return (
            <span key={index}>
                {part}
            </span>
        )

    })

}
function AIAssistant() {

    const conversationId = useRef(
        crypto.randomUUID()
    ).current

    const [isOpen, setIsOpen] = useState(false)
    const [message, setMessage] = useState('')
    const [messages, setMessages] = useState([
        {
            type: 'bot',
            text: "Hi! 👋 I'm WaterMaster Bot, your smart water conservation & billing assistant. How can I help you understand your water usage, bills, or alerts today?"
        }
    ])
    const [loading, setLoading] = useState(false)


    // =====================================================
    // SEND MESSAGE TO BACKEND
    // =====================================================

    const sendMessage = async (text = message) => {

        const userMessage = text.trim()

        if (!userMessage || loading) {
            return
        }


        // Add user message immediately
        setMessages(prev => [
            ...prev,
            {
                type: 'user',
                text: userMessage
            }
        ])

        setMessage('')
        setLoading(true)


        try {
            const admin = JSON.parse(localStorage.getItem("admin"));
            const resident = JSON.parse(localStorage.getItem("resident"));

            const currentPath = window.location.pathname;

            const isResidentPortal =
                currentPath.toLowerCase().includes("resident");

            const loggedInUser = isResidentPortal
                ? resident
                : admin;

            const token = loggedInUser?.token;

            const headers = {
                "Content-Type": "application/json"
            };

            if (token) {
                headers["Authorization"] = `Bearer ${token}`;
            }

            const response = await fetch(
                "/api/assistant/chat",
                {
                    method: "POST",
                    headers: headers,
                    body: JSON.stringify({
                        message: userMessage,
                        conversationId: conversationId
                    })
                }
            );


            if (!response.ok) {
                throw new Error('Failed to get AI response')
            }


            const data = await response.json()


            setMessages(prev => [
                ...prev,
                {
                    type: 'bot',
                    text: data.response ||
                        'Sorry, I could not generate a response right now.'
                }
            ])

        } catch (error) {

            console.error('AI Assistant Error:', error)

            setMessages(prev => [
                ...prev,
                {
                    type: 'bot',
                    text: 'Sorry, I am unable to connect to the AI Assistant right now. Please try again.'
                }
            ])

        } finally {

            setLoading(false)

        }
    }


    // =====================================================
    // HANDLE ENTER KEY
    // =====================================================

    const handleKeyDown = (event) => {

        if (event.key === 'Enter' && !event.shiftKey) {

            event.preventDefault()
            sendMessage()

        }
    }


    // =====================================================
    // SUGGESTED QUESTIONS
    // =====================================================

    const suggestedQuestions = [
        'How is my bill calculated?',
        'Why was a leak alert triggered?',
        'How can I save water?'
    ]


    return (

        <>

            {/* =================================================
                CHAT WINDOW
            ================================================= */}

            {isOpen && (

                <div className="ai-chat-window">


                    {/* =================================================
                        HEADER
                    ================================================= */}

                    <div className="ai-chat-header">

                        <div className="ai-header-left">

                            <div className="ai-header-icon">
                                💧
                            </div>

                            <div>

                                <h3>
                                    <h3>
                                        WaterMaster AI Assistant
                                    </h3>
                                </h3>

                                <span>
                                    <i></i>
                                    Online
                                </span>

                            </div>

                        </div>


                        <button
                            className="ai-close-button"
                            onClick={() => setIsOpen(false)}
                        >
                            ×
                        </button>

                    </div>


                    {/* =================================================
                        MESSAGES
                    ================================================= */}

                    <div className="ai-chat-messages">

                        {messages.map((item, index) => (

                            <div
                                key={index}
                                className={
                                    item.type === 'user'
                                        ? 'ai-message-row user-row'
                                        : 'ai-message-row'
                                }
                            >

                                <div
                                    className={
                                        item.type === 'user'
                                            ? 'ai-message user-message'
                                            : 'ai-message bot-message'
                                    }
                                >
                                    {item.type === 'bot'
                                        ? formatAIText(item.text)
                                        : item.text
                                    }
                                </div>

                            </div>

                        ))}


                        {/* =================================================
                            LOADING
                        ================================================= */}

                        {loading && (

                            <div className="ai-message-row">

                                <div className="ai-message bot-message ai-loading">

                                    <span></span>
                                    <span></span>
                                    <span></span>

                                </div>

                            </div>

                        )}

                    </div>


                    {/* =================================================
                        SUGGESTED QUESTIONS
                    ================================================= */}

                    <div className="ai-suggestions">

                        {suggestedQuestions.map(
                            (question, index) => (

                                <button
                                    key={index}
                                    onClick={() =>
                                        sendMessage(question)
                                    }
                                    disabled={loading}
                                >
                                    {question}
                                </button>

                            )
                        )}

                    </div>


                    {/* =================================================
                        INPUT
                    ================================================= */}

                    <div className="ai-input-area">

                        <input
                            type="text"
                            placeholder="Ask anything about water usage..."
                            value={message}
                            onChange={(event) =>
                                setMessage(event.target.value)
                            }
                            onKeyDown={handleKeyDown}
                            disabled={loading}
                        />

                        <button
                            className="ai-send-button"
                            onClick={() => sendMessage()}
                            disabled={
                                !message.trim() || loading
                            }
                        >
                            ➤
                        </button>

                    </div>

                </div>

            )}


            {/* =================================================
                FLOATING AI BUTTON
            ================================================= */}

            {!isOpen && (

                <button
                    className="ai-floating-button"
                    onClick={() => setIsOpen(true)}
                    aria-label="Open WaterMaster AI Assistant"
                >

                    <div className="ai-bot-face">
                        🤖
                    </div>

                    <span className="ai-online-dot"></span>

                </button>

            )}

        </>

    )
}

export default AIAssistant