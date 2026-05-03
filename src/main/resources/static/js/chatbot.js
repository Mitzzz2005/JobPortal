document.addEventListener('DOMContentLoaded', () => {
    const chatbotBubble = document.getElementById('chatbot-bubble');
    const chatbotWindow = document.getElementById('chatbot-window');
    const chatMessages = document.getElementById('chat-messages');
    const chatInput = document.getElementById('chat-input');
    const sendBtn = document.getElementById('chat-send-btn');

    let isOpen = false;

    // Toggle Chat Window
    chatbotBubble.addEventListener('click', () => {
        isOpen = !isOpen;
        chatbotWindow.classList.toggle('active', isOpen);
        if (isOpen) {
            chatInput.focus();
            // Show suggestion buttons on first open
            if (chatMessages.querySelectorAll('.suggestion-buttons').length === 0) {
                showSuggestions();
            }
        }
    });

    // Show quick suggestion buttons
    function showSuggestions() {
        const suggestionsDiv = document.createElement('div');
        suggestionsDiv.className = 'suggestion-buttons';
        suggestionsDiv.style.cssText = 'display:flex;flex-wrap:wrap;gap:8px;padding:5px 0 10px;';

        const suggestions = ['Show jobs', 'Resume tips', 'Interview help', 'Top skills', 'Salary info'];
        suggestions.forEach(label => {
            const btn = document.createElement('button');
            btn.textContent = label;
            btn.style.cssText = `
                background: rgba(96, 165, 250, 0.15);
                border: 1px solid rgba(96, 165, 250, 0.4);
                color: #93c5fd;
                border-radius: 20px;
                padding: 6px 14px;
                font-size: 0.78rem;
                cursor: pointer;
                transition: background 0.2s ease;
            `;
            btn.onmouseover = () => btn.style.background = 'rgba(96, 165, 250, 0.3)';
            btn.onmouseleave = () => btn.style.background = 'rgba(96, 165, 250, 0.15)';
            btn.addEventListener('click', () => {
                chatInput.value = label;
                sendMessage();
            });
            suggestionsDiv.appendChild(btn);
        });

        chatMessages.appendChild(suggestionsDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    // Send Message Function
    const sendMessage = async () => {
        const text = chatInput.value.trim();
        if (!text) return;

        // Remove suggestions after first message
        const sug = chatMessages.querySelector('.suggestion-buttons');
        if (sug) sug.remove();

        appendMessage('user', text);
        chatInput.value = '';

        // Show animated typing indicator
        const typingId = 'typing-' + Date.now();
        showTypingIndicator(typingId);

        try {
            const response = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ message: text })
            });

            const data = await response.json();
            const replyText = data.reply || "I'm here to help! Try asking about jobs, skills, resume, or interview tips.";

            // Simulate typing delay for natural feel
            await delay(500);
            removeTypingIndicator(typingId);
            appendMessage('bot', replyText);

        } catch (error) {
            removeTypingIndicator(typingId);
            appendMessage('bot', "I'm here to help! Try asking about jobs, skills, resume, or interview tips.");
        }

        chatMessages.scrollTop = chatMessages.scrollHeight;
    };

    // Typing indicator
    function showTypingIndicator(id) {
        const typingDiv = document.createElement('div');
        typingDiv.id = id;
        typingDiv.className = 'message bot typing-indicator';
        typingDiv.innerHTML = '<span></span><span></span><span></span>';
        typingDiv.style.cssText = 'display:flex;align-items:center;gap:4px;padding:10px 16px;';

        // Add CSS for dots animation if not already added
        if (!document.getElementById('typing-style')) {
            const style = document.createElement('style');
            style.id = 'typing-style';
            style.textContent = `
                .typing-indicator span {
                    width: 7px; height: 7px;
                    background: #93c5fd;
                    border-radius: 50%;
                    display: inline-block;
                    animation: typing-bounce 1.2s infinite ease-in-out;
                }
                .typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
                .typing-indicator span:nth-child(3) { animation-delay: 0.4s; }
                @keyframes typing-bounce {
                    0%, 80%, 100% { transform: translateY(0); opacity: 0.4; }
                    40% { transform: translateY(-6px); opacity: 1; }
                }
            `;
            document.head.appendChild(style);
        }

        chatMessages.appendChild(typingDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function removeTypingIndicator(id) {
        const el = document.getElementById(id);
        if (el) el.remove();
    }

    const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms));

    const appendMessage = (sender, text, id = null) => {
        const msgDiv = document.createElement('div');
        msgDiv.className = `message ${sender}`;
        if (id) msgDiv.id = id;
        // Preserve line breaks from backend responses
        msgDiv.style.whiteSpace = 'pre-line';
        msgDiv.textContent = text;
        chatMessages.appendChild(msgDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    };

    sendBtn.addEventListener('click', sendMessage);
    chatInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') sendMessage();
    });

    // Close window if clicked outside
    document.addEventListener('click', (e) => {
        if (chatbotWindow && !chatbotWindow.contains(e.target) && !chatbotBubble.contains(e.target)) {
            chatbotWindow.classList.remove('active');
            isOpen = false;
        }
    });
});
