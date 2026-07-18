document.addEventListener("DOMContentLoaded", () => {
    const chatLauncher = document.getElementById("chatLauncher");
    const chatWindow = document.getElementById("chatWindow");
    const chatClose = document.getElementById("chatClose");
    const chatForm = document.getElementById("chatForm");
    const chatInput = document.getElementById("chatInput");
    const chatMessages = document.getElementById("chatMessages");

    chatLauncher.addEventListener("click", () => chatWindow.classList.remove("hidden"));
    chatClose.addEventListener("click", () => chatWindow.classList.add("hidden"));

    chatForm.addEventListener("submit", (e) => {
        e.preventDefault();
        const rawMessage = chatInput.value.trim();
        if (!rawMessage) return;

        appendMessage(rawMessage, "outgoing");
        chatInput.value = "";
        simulateAiResponse(rawMessage);
    });

    function appendMessage(text, sender) {
        const messageDiv = document.createElement("div");
        messageDiv.classList.add("message", sender);
        const bubble = document.createElement("div");
        bubble.classList.add("message-bubble");
        bubble.textContent = text;
        messageDiv.appendChild(bubble);
        chatMessages.appendChild(messageDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function simulateAiResponse(userText) {
        const typingDiv = document.createElement("div");
        typingDiv.classList.add("message", "incoming");
        typingDiv.innerHTML = `
            <div class="message-bubble">
                <div class="typing-indicator">
                    <span></span><span></span><span></span>
                </div>
            </div>
        `;
        chatMessages.appendChild(typingDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;

        fetch('/api/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: userText })
        })
        .then(res => {
            if (!res.ok) throw new Error("Server communication error");
            return res.json();
        })
        .then(data => {
            typingDiv.remove();
            appendMessage(data.response, "incoming");
        })
        .catch(err => {
            typingDiv.remove();
            appendMessage("Error: Could not connect to backend server.", "incoming");
            console.error(err);
        });
    }
});