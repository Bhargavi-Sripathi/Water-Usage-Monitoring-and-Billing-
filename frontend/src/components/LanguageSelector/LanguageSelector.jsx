import { useEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import './LanguageSelector.css'

function LanguageSelector({ pageType = 'resident' }) {

    const [language, setLanguage] = useState('en')
    const [search, setSearch] = useState('')
    const [isOpen, setIsOpen] = useState(false)

    const dropdownRef = useRef(null)
    const initialized = useRef(false)

    /* =====================================================
       LANGUAGES
    ===================================================== */

    const languages = [
        { value: 'en', label: 'English' },

        // Indian Languages

        { value: 'te', label: 'Telugu' },
        { value: 'hi', label: 'Hindi' },
        { value: 'ta', label: 'Tamil' },
        { value: 'kn', label: 'Kannada' },
        { value: 'ml', label: 'Malayalam' },
        { value: 'mr', label: 'Marathi' },
        { value: 'bn', label: 'Bengali' },
        { value: 'gu', label: 'Gujarati' },
        { value: 'pa', label: 'Punjabi' },
        { value: 'ur', label: 'Urdu' },
        { value: 'or', label: 'Odia' },
        { value: 'as', label: 'Assamese' },
        { value: 'sa', label: 'Sanskrit' },
        { value: 'ne', label: 'Nepali' },
        { value: 'bho', label: 'Bhojpuri' },

        // Other Languages - Alphabetical Order
        { value: 'af', label: 'Afrikaans' },
        { value: 'sq', label: 'Albanian' },
        { value: 'am', label: 'Amharic' },
        { value: 'ar', label: 'Arabic' },
        { value: 'hy', label: 'Armenian' },
        { value: 'az', label: 'Azerbaijani' },
        { value: 'ba', label: 'Bashkir' },
        { value: 'be', label: 'Belarusian' },
        { value: 'bs', label: 'Bosnian' },
        { value: 'br', label: 'Breton' },
        { value: 'bg', label: 'Bulgarian' },
        { value: 'ca', label: 'Catalan' },
        { value: 'ceb', label: 'Cebuano' },
        { value: 'ny', label: 'Chichewa' },
        { value: 'zh-CN', label: 'Chinese (Simplified)' },
        { value: 'zh-TW', label: 'Chinese (Traditional)' },
        { value: 'co', label: 'Corsican' },
        { value: 'hr', label: 'Croatian' },
        { value: 'cs', label: 'Czech' },
        { value: 'da', label: 'Danish' },
        { value: 'nl', label: 'Dutch' },
        { value: 'eo', label: 'Esperanto' },
        { value: 'et', label: 'Estonian' },
        { value: 'fo', label: 'Faroese' },
        { value: 'fi', label: 'Finnish' },
        { value: 'fr', label: 'French' },
        { value: 'fy', label: 'Frisian' },
        { value: 'gl', label: 'Galician' },
        { value: 'ka', label: 'Georgian' },
        { value: 'de', label: 'German' },
        { value: 'el', label: 'Greek' },
        { value: 'ht', label: 'Haitian Creole' },
        { value: 'ha', label: 'Hausa' },
        { value: 'haw', label: 'Hawaiian' },
        { value: 'he', label: 'Hebrew' },
        { value: 'hu', label: 'Hungarian' },
        { value: 'is', label: 'Icelandic' },
        { value: 'id', label: 'Indonesian' },
        { value: 'io', label: 'Ido' },
        { value: 'ga', label: 'Irish' },
        { value: 'it', label: 'Italian' },
        { value: 'ja', label: 'Japanese' },
        { value: 'jw', label: 'Javanese' },
        { value: 'kk', label: 'Kazakh' },
        { value: 'km', label: 'Khmer' },
        { value: 'ko', label: 'Korean' },
        { value: 'ku', label: 'Kurdish' },
        { value: 'ky', label: 'Kyrgyz' },
        { value: 'lo', label: 'Lao' },
        { value: 'la', label: 'Latin' },
        { value: 'lv', label: 'Latvian' },
        { value: 'lb', label: 'Luxembourgish' },
        { value: 'mk', label: 'Macedonian' },
        { value: 'mg', label: 'Malagasy' },
        { value: 'ms', label: 'Malay' },
        { value: 'mt', label: 'Maltese' },
        { value: 'mi', label: 'Maori' },
        { value: 'mni-Mtei', label: 'Meiteilon' },
        { value: 'mn', label: 'Mongolian' },
        { value: 'my', label: 'Myanmar (Burmese)' },
        { value: 'no', label: 'Norwegian' },
        { value: 'oc', label: 'Occitan' },
        { value: 'ps', label: 'Pashto' },
        { value: 'fa', label: 'Persian' },
        { value: 'pl', label: 'Polish' },
        { value: 'pt', label: 'Portuguese' },
        { value: 'qu', label: 'Quechua' },
        { value: 'rm', label: 'Romansh' },
        { value: 'ro', label: 'Romanian' },
        { value: 'ru', label: 'Russian' },
        { value: 'sm', label: 'Samoan' },
        { value: 'gd', label: 'Scots Gaelic' },
        { value: 'sr', label: 'Serbian' },
        { value: 'st', label: 'Sesotho' },
        { value: 'sn', label: 'Shona' },
        { value: 'si', label: 'Sinhala' },
        { value: 'sk', label: 'Slovak' },
        { value: 'sl', label: 'Slovenian' },
        { value: 'so', label: 'Somali' },
        { value: 'es', label: 'Spanish' },
        { value: 'su', label: 'Sundanese' },
        { value: 'sw', label: 'Swahili' },
        { value: 'sv', label: 'Swedish' },
        { value: 'tl', label: 'Filipino' },
        { value: 'tg', label: 'Tajik' },
        { value: 'th', label: 'Thai' },
        { value: 'tt', label: 'Tatar' },
        { value: 'tr', label: 'Turkish' },
        { value: 'tk', label: 'Turkmen' },
        { value: 'uk', label: 'Ukrainian' },
        { value: 'ug', label: 'Uyghur' },
        { value: 'uz', label: 'Uzbek' },
        { value: 'vi', label: 'Vietnamese' },
        { value: 'cy', label: 'Welsh' },
        { value: 'xh', label: 'Xhosa' },
        { value: 'yi', label: 'Yiddish' },
        { value: 'yo', label: 'Yoruba' },
        { value: 'zu', label: 'Zulu' }
    ]

    /* =====================================================
       FILTER LANGUAGES
    ===================================================== */

    const filteredLanguages = languages.filter((item) =>
        item.label.toLowerCase().includes(search.toLowerCase())
    )


    /* =====================================================
       GOOGLE TRANSLATE SETUP
    ===================================================== */

    useEffect(() => {

        /* =====================================================
           KEEP LANGUAGE SELECTOR FIXED DURING SCROLL
        ===================================================== */
        const keepSelectorFixed = () => {

            const selector =
                document.querySelector('.language-selector')

            if (!selector) {
                return
            }

            if (pageType === 'main-admin') {
                selector.style.setProperty(
                    'position',
                    'fixed',
                    'important'
                )

                selector.style.setProperty(
                    'top',
                    '26px',
                    'important'
                )

                selector.style.setProperty(
                    'right',
                    '300px',
                    'important'
                )

                selector.style.setProperty(
                    'z-index',
                    '2147483647',
                    'important'
                )

                return
            }

            const scrollY =
                window.scrollY ||
                document.documentElement.scrollTop ||
                document.body.scrollTop ||
                0

            selector.style.position = 'absolute'

            if (pageType === 'resident') {
                selector.style.top = `${scrollY + 32}px`
                selector.style.right = '300px'
            }

            if (pageType === 'admin') {
                selector.style.top = `${scrollY + 32}px`
                selector.style.right = '300px'
            }

            if (pageType === 'landing') {
                selector.style.top = `${scrollY + 20}px`
                selector.style.right = '500px'
            }
        }


        window.addEventListener(
            'scroll',
            keepSelectorFixed,
            { passive: true }
        )

        window.addEventListener(
            'resize',
            keepSelectorFixed
        )

        keepSelectorFixed()


        /* =====================================================
           HIDE GOOGLE TRANSLATE BANNER
        ===================================================== */

        const hideGoogleBanner = () => {

            const selectors = [
                '.goog-te-banner-frame',
                'iframe.goog-te-banner-frame',
                'body > .skiptranslate'
            ]

            selectors.forEach((selector) => {

                document
                    .querySelectorAll(selector)
                    .forEach((element) => {

                        element.style.setProperty(
                            'display',
                            'none',
                            'important'
                        )

                        element.style.setProperty(
                            'visibility',
                            'hidden',
                            'important'
                        )
                    })
            })

            document.body.style.setProperty(
                'top',
                '0',
                'important'
            )
        }


        /* =====================================================
           GOOGLE TRANSLATE
        ===================================================== */

        window.googleTranslateElementInit = () => {

            if (initialized.current) {
                return
            }

            if (!window.google?.translate) {
                return
            }

            new window.google.translate.TranslateElement(
                {
                    pageLanguage: 'en',
                    autoDisplay: false
                },
                'google_translate_element'
            )

            initialized.current = true

            setTimeout(hideGoogleBanner, 100)
            setTimeout(hideGoogleBanner, 500)
            setTimeout(hideGoogleBanner, 1000)
        }


        if (!document.getElementById('google-translate-script')) {

            const script = document.createElement('script')

            script.id = 'google-translate-script'

            script.src =
                'https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit'

            script.async = true

            document.body.appendChild(script)

        } else if (window.google?.translate) {

            window.googleTranslateElementInit()
        }


        /* =====================================================
           MUTATION OBSERVER
        ===================================================== */

        const observer = new MutationObserver(() => {
            hideGoogleBanner()
        })

        observer.observe(document.body, {
            childList: true,
            subtree: true
        })

        hideGoogleBanner()


        return () => {

            window.removeEventListener(
                'scroll',
                keepSelectorFixed
            )

            window.removeEventListener(
                'resize',
                keepSelectorFixed
            )

            observer.disconnect()
        }

    }, [pageType])


    /* =====================================================
       LANGUAGE CHANGE
    ===================================================== */

    const handleLanguageChange = (selectedLanguage) => {

        setLanguage(selectedLanguage)

        setIsOpen(false)

        setSearch('')

        const googleSelect =
            document.querySelector('.goog-te-combo')

        if (!googleSelect) {
            return
        }

        googleSelect.value = selectedLanguage

        googleSelect.dispatchEvent(
            new Event('change', {
                bubbles: true
            })
        )
    }


    /* =====================================================
       SELECTOR UI
    ===================================================== */

    const selector = (

        <div
            className={`language-selector ${pageType}-language-selector notranslate`}
            translate="no"
            ref={dropdownRef}
        >
            <span className="language-globe">
                🌐
            </span>


            {/* DROPDOWN BUTTON */}

            <button
                type="button"
                className="language-dropdown-button notranslate"
                translate="no"
                onClick={() => setIsOpen(!isOpen)}
            >

                <span>
                    {
                        languages.find(
                            (item) =>
                                item.value === language
                        )?.label || 'English'
                    }
                </span>

                <span
                    className={`dropdown-arrow ${
                        isOpen ? 'open' : ''
                    }`}
                >
                    ▾
                </span>

            </button>


            {/* DROPDOWN MENU */}

            {isOpen && (

                <div
                    className="language-dropdown-menu notranslate"
                    translate="no"
                >

                    {/* SEARCH BAR */}

                    <div className="language-search-box">

                        <span>
                            🔍
                        </span>

                        <input
                            type="text"
                            placeholder="Search language..."
                            value={search}
                            onChange={(e) =>
                                setSearch(e.target.value)
                            }
                            autoFocus
                            className="language-search-input notranslate"
                            translate="no"
                        />

                    </div>


                    {/* LANGUAGE LIST */}

                    <div className="language-list">

                        {filteredLanguages.length > 0 ? (

                            filteredLanguages.map((item) => (

                                <button
                                    key={item.value}
                                    type="button"
                                    className={`language-option ${
                                        language === item.value
                                            ? 'selected'
                                            : ''
                                    }`}
                                    onClick={() =>
                                        handleLanguageChange(
                                            item.value
                                        )
                                    }
                                >
                                    {item.label}
                                </button>

                            ))

                        ) : (

                            <div className="no-language">
                                No language found
                            </div>

                        )}

                    </div>

                </div>
            )}


            {/* HIDDEN GOOGLE TRANSLATE */}

            <div
                id="google_translate_element"
                className="google-translate-hidden"
            />

        </div>
    )


    return createPortal(
        selector,
        document.body
    )
}

export default LanguageSelector