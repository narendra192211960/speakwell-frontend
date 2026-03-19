(function() {
    // Pre-initialize voices for better performance on first click
    window.speechSynthesis.getVoices();
    if (window.speechSynthesis.onvoiceschanged !== undefined) {
        window.speechSynthesis.onvoiceschanged = () => window.speechSynthesis.getVoices();
    }

    // Local Session State
    let session = {
        title: "Practice Session",
        items: [],
        currentIndex: 0,
        scores: [],
        sessionResults: [], // Track individual item results
        sessionId: "",      // Unique ID for the session
        isRecording: false,
        recognition: null,
        startTime: null,
        totalDuration: 0,
        currentTranscript: "",
        category: ""
    };

    const VOWEL_ITEMS = [
        "eat eat eat", "it it it", "ice ice ice", "at at at", 
        "hot hot hot", "out out out", "boot boot boot", "but but but"
    ];

    const WORD_ITEMS = [
        "hello hello hello", "thank you thank you thank you", "water water water",
        "food food food", "help help help", "yes yes yes",
        "no no no", "please please please", "home home home",
        "sorry sorry sorry", "doctor doctor doctor", "phone phone phone",
        "money money money", "friend friend friend", "family family family"
    ];

    const NUMBER_ITEMS = [
        "One One One", "Two Two Two", "Three Three Three",
        "Four Four Four", "Five Five Five", "Six Six Six",
        "Seven Seven Seven", "Eight Eight Eight", "Nine Nine Nine", "Ten Ten Ten"
    ];

    const CONSONANT_ITEMS = [
        "Red Red Red", "Led Led Led", "Right Right Right",
        "Light Light Light", "Road Road Road", "Load Load Load",
        "Pray Pray Pray", "Play Play Play", "Rice Rice Rice",
        "Lice Lice Lice", "Read Read Read", "Lead Lead Lead"
    ];

    const PARAGRAPH_ITEMS = [
        "I wake up early. I drink water and eat breakfast. I start my day with a smile.",
        "I went to the market with my friend. We bought milk and fruits. It was a good day.",
        "I practice my speech every day. I speak clearly and slowly. This helps me improve.",
        "We planned a short trip. The weather was cool and pleasant. We enjoyed a lot.",
        "Helping others is a good habit. I speak kindly. Good words make people happy."
    ];

    const SENTENCE_ITEMS = [
        "How are you today?",
        "I am feeling well.",
        "The weather is nice.",
        "Thank you very much.",
        "Please open the door.",
        "I will try again.",
        "This is very good.",
        "Can you help me?"
    ];

    function init() {
        const exercise = JSON.parse(localStorage.getItem('selected_exercise'));
        const category = localStorage.getItem('selected_category');
        
        session.sessionId = "sess_" + Date.now() + "_" + Math.floor(Math.random() * 1000);
        session.category = category || "vowels";
        session.title = exercise ? exercise.title : session.category.replace(/-/g, ' ').replace(/\b\w/g, l => l.toUpperCase());

        // Category-based item loading
        switch(session.category) {
            case "vowels":
                session.items = VOWEL_ITEMS;
                break;
            case "words":
                session.items = WORD_ITEMS;
                break;
            case "numbers":
                session.items = NUMBER_ITEMS;
                break;
            case "consonants":
                session.items = CONSONANT_ITEMS;
                break;
            case "paragraphs":
                session.items = PARAGRAPH_ITEMS;
                break;
            case "sentences":
                session.items = SENTENCE_ITEMS;
                break;
            default:
                session.items = exercise ? [exercise.text] : ["Hello World"];
        }

        updateHeader();
        showPhase('instruction');
        bindEvents();
    }

    function updateHeader() {
        document.getElementById('practiceTitle').textContent = session.title;
        const current = session.currentIndex + 1; // Start from 1
        const total = session.items.length;
        document.getElementById('progressCount').textContent = `${current} / ${total}`;
        const percent = total > 0 ? Math.round((current / total) * 100) : 0;
        document.getElementById('progressBar').style.width = `${percent}%`;
        document.getElementById('progressPercent').textContent = `${percent}%`;
    }

    function showPhase(phase) {
        // Phases: instruction, practice, complete
        document.getElementById('instructionPhase').style.display = (phase === 'instruction' ? 'block' : 'none');
        document.getElementById('practicePhase').style.display = (phase === 'practice' ? 'block' : 'none');
        document.getElementById('completePhase').style.display = (phase === 'complete' ? 'block' : 'none');
        
        if (phase === 'practice') {
            loadCurrentItem();
        }
    }

    function loadCurrentItem() {
        const word = session.items[session.currentIndex];
        document.getElementById('wordDisplay').textContent = word;
        
        // Reset UI for item
        session.currentTranscript = ""; // Reset transcript on load/retry
        document.getElementById('initialPracticeUI').style.display = 'block';
        document.getElementById('recordingUI').style.display = 'none';
        document.getElementById('resultSection').style.display = 'none';
        
        updateHeader();
    }

    function playExample() {
        const word = session.items[session.currentIndex];
        if (!word) return;
        
        // Cancel any pending speech
        window.speechSynthesis.cancel();
        
        const utterance = new SpeechSynthesisUtterance(word);
        
        // Advanced high-quality voice selection
        const voices = window.speechSynthesis.getVoices();
        
        // Priority list for premium voice keywords
        const priorityKeywords = ["Google", "Natural", "Neural", "HD", "Premium", "Pro"];
        
        let bestVoice = null;
        
        // 1. Try to find a US English voice with premium keywords
        for (const kw of priorityKeywords) {
            bestVoice = voices.find(v => v.lang.startsWith('en-US') && v.name.includes(kw));
            if (bestVoice) break;
        }
        
        // 2. Fallback to any US English voice
        if (!bestVoice) {
            bestVoice = voices.find(v => v.lang.startsWith('en-US'));
        }
        
        // 3. Fallback to any English voice (GB/AU etc) with premium keywords
        if (!bestVoice) {
            for (const kw of priorityKeywords) {
                bestVoice = voices.find(v => v.lang.startsWith('en') && v.name.includes(kw));
                if (bestVoice) break;
            }
        }

        if (bestVoice) {
            utterance.voice = bestVoice;
            console.log("Selected voice for clarity:", bestVoice.name);
        }
        
        utterance.lang = 'en-US';
        utterance.rate = 0.9;  // Slightly faster than 0.8 for better clarity/less slurring
        utterance.pitch = 1.0; // Keep pitch natural
        utterance.volume = 1.0; 
        
        window.speechSynthesis.speak(utterance);
    }

    function bindEvents() {
        // Let's Begin
        document.getElementById('btnLetsBegin').onclick = async () => {
            try {
                // Request mic permission and KEEP it alive for the duration of the session
                // This ensures the browser "holds" the permission for the entire session
                session.micStream = await navigator.mediaDevices.getUserMedia({ audio: true });
                console.log("[Practice] Mic permission active and stream held.");
            } catch (err) {
                console.warn("[Practice] Mic permission denied or error:", err);
                alert("Microphone permissions must be granted for speech training.");
                return;
            }
            showPhase('practice');
        };

        // Exit
        document.getElementById('exitSessionBtn').onclick = () => {
            stopAllMedia();
            window.Router.navigate('training');
        };
        document.getElementById('btnBackToTraining').onclick = () => {
            stopAllMedia();
            window.Router.navigate('training');
        };

        // Play Example
        document.getElementById('btnPlayExample').onclick = playExample;

        // Recording
        document.getElementById('btnTapToRecord').onclick = startRecording;
        document.getElementById('btnStopRecord').onclick = stopRecording;

        // Results
        document.getElementById('btnNextWord').onclick = nextItem;
        document.getElementById('btnTryAgain').onclick = loadCurrentItem;
        document.getElementById('btnFinishExercise').onclick = finishSession;
    }

    async function startRecording() {
        if (!session.recognition) {
            const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
            if (!SpeechRecognition) {
                alert("Speech recognition not supported in this browser.");
                return;
            }
            session.recognition = new SpeechRecognition();
            session.recognition.continuous = false;
            session.recognition.interimResults = true;
            session.recognition.lang = 'en-US';

            session.recognition.onstart = () => {
                session.isRecording = true;
                session.startTime = Date.now();
                document.getElementById('initialPracticeUI').style.display = 'none';
                document.getElementById('recordingUI').style.display = 'block';
                document.getElementById('recordingStatus').textContent = "Listening...";
                console.log("[Practice] Recording started.");
            };

            session.recognition.onresult = (event) => {
                let interimTranscript = "";
                let finalTranscript = "";
                for (let i = event.resultIndex; i < event.results.length; ++i) {
                    const transcript = event.results[i][0].transcript;
                    if (event.results[i].isFinal) finalTranscript += transcript;
                    else interimTranscript += transcript;
                }
                session.currentTranscript = finalTranscript || interimTranscript;
                if (session.currentTranscript) {
                    document.getElementById('recordingStatus').textContent = `"${session.currentTranscript}..."`;
                }
            };

            session.recognition.onerror = (event) => {
                console.error("[Practice] Speech Recognition Error:", event.error);
                if (event.error === 'not-allowed') {
                    alert("Microphone permissions must be required for this website.");
                }
                stopRecording();
            };

            session.recognition.onend = () => {
                console.log("[Practice] Recording ended.");
                if (session.isRecording) stopRecording();
            };
        }

        try {
            session.recognition.start();
        } catch (err) {
            console.warn("[Practice] Recognition already started or error:", err.message);
        }
    }

    function stopRecording() {
        if (!session.isRecording) return;
        session.isRecording = false;
        
        // Final attempt to get transcript from recognition if it's still running
        if (session.recognition) {
            try { session.recognition.stop(); } catch(e) {}
        }
        
        document.getElementById('recordingUI').style.display = 'none';
        document.getElementById('analyzingLoader').style.display = 'flex';
        
        const duration = Math.round((Date.now() - session.startTime) / 1000);
        session.totalDuration += duration;

        // Simulate analysis delay
        setTimeout(() => {
            document.getElementById('analyzingLoader').style.display = 'none';
            processResults();
        }, 1500);
    }

    function processResults() {
        const target = session.items[session.currentIndex];
        const actual = session.currentTranscript || "";
        
        const accuracy = calculateAccuracy(target, actual);
        session.scores.push(accuracy);

        document.getElementById('resultSection').style.display = 'block';
        document.getElementById('itemScore').textContent = `Accuracy: ${accuracy}%`;
        document.getElementById('itemTranscript').textContent = `You Said: "${actual || "..."}"`;
        
        let feedback = "Try to speak more clearly.";
        if (accuracy >= 90) feedback = "Excellent pronunciation!";
        else if (accuracy >= 70) feedback = "Good job! Keep practicing.";
        else if (accuracy >= 40) feedback = "Not bad, but try to focus on the sounds.";
        
        document.getElementById('itemFeedback').textContent = feedback;

        // Show appropriate buttons based on whether it's the last word
        const isLast = session.currentIndex === session.items.length - 1;
        
        if (isLast) {
            document.getElementById('btnNextWord').style.display = 'none';
            document.getElementById('btnFinishExercise').style.display = 'block';
        } else {
            document.getElementById('btnNextWord').style.display = 'block';
            document.getElementById('btnFinishExercise').style.display = 'none';
        }
        document.getElementById('btnTryAgain').style.display = 'block';

        // Add to session results for final saving
        session.sessionResults.push({
            expected: target,
            actual: actual,
            accuracy: accuracy,
            feedback: feedback
        });
    }

    function calculateAccuracy(target, actual) {
        if (!actual) return 0;
        const targetWords = target.toLowerCase().replace(/[^\w\s]/g, "").split(/\s+/).filter(w => w.length > 0);
        const actualWordsList = actual.toLowerCase().replace(/[^\w\s]/g, "").split(/\s+/).filter(w => w.length > 0);
        
        // Use frequency mapping to handle repeated words accurately
        const actualFreq = {};
        actualWordsList.forEach(w => {
            actualFreq[w] = (actualFreq[w] || 0) + 1;
        });

        let matches = 0;
        targetWords.forEach(word => {
            if (actualFreq[word] && actualFreq[word] > 0) {
                matches++;
                actualFreq[word]--;
            }
        });

        return Math.round((matches / targetWords.length) * 100);
    }

    function nextItem() {
        session.currentIndex++;
        session.currentTranscript = "";
        
        if (session.currentIndex >= session.items.length) {
            finishSession();
        } else {
            loadCurrentItem();
        }
    }

    async function finishSession() {
        const avgScore = Math.round(session.scores.reduce((a, b) => a + b, 0) / session.scores.length);
        
        document.getElementById('finalAvgAccuracy').textContent = `${avgScore}%`;
        document.getElementById('finalWordsPracticed').textContent = session.items.length;
        
        showPhase('complete');

        // Save to backend dynamically
        const userId = Auth.getUserId();
        if (userId && session.sessionResults.length > 0) {
            console.log(`[Practice] Saving ${session.sessionResults.length} attempts...`);
            try {
                // Save each attempt in the session
                const savePromises = session.sessionResults.map(res => {
                    return API.saveAttempt(
                        userId, 
                        session.sessionId, // session_id
                        res.expected,      // expected_sentence
                        res.actual,        // recognized_text
                        res.accuracy,      // accuracy
                        res.feedback       // feedback
                    );
                });
                
                // Also send a general session summary or just rely on individual attempts
                // The backend save_attempt currently handles everything per attempt.
                await Promise.all(savePromises);
                console.log("[Practice] All attempts saved successfully.");
                
            } catch (err) {
                console.error("[Practice] Failed to save some attempts:", err);
            }
        }
    }

    function stopAllMedia() {
        if (session.micStream) {
            session.micStream.getTracks().forEach(track => track.stop());
            session.micStream = null;
        }
        if (session.recognition) {
            try { session.recognition.stop(); } catch(e) {}
            session.recognition = null;
        }
    }

    // Start initialization
    init();

})();
