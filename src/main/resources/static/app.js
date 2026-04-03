const usernameInput = document.getElementById("username");
const messageInput = document.getElementById("message");
const saveNameButton = document.getElementById("save-name");
const sendButton = document.getElementById("send-button");
const messagesBox = document.getElementById("messages");
const statusBox = document.getElementById("status");

let currentName = "";

function renderMessages(messages) {
    messagesBox.innerHTML = "";

    messages.forEach((message) => {
        const item = document.createElement("div");
        item.className = "message-item";

        const name = document.createElement("strong");
        name.textContent = message.username || "Anonymous";

        const text = document.createElement("div");
        text.textContent = message.text || "";

        const time = document.createElement("div");
        time.className = "message-time";
        time.textContent = message.createdAt || "";

        item.appendChild(name);
        item.appendChild(text);
        item.appendChild(time);
        messagesBox.appendChild(item);
    });

    messagesBox.scrollTop = messagesBox.scrollHeight;
}

async function loadMessages() {
    try {
        const response = await fetch("/api/messages");
        const data = await response.json();
        renderMessages(data);
        statusBox.textContent = "Connected";
    } catch (error) {
        statusBox.textContent = "Could not load messages";
    }
}

async function sendMessage() {
    const text = messageInput.value;

    if (!currentName) {
        statusBox.textContent = "Save your name first";
        return;
    }

    if (!text) {
        statusBox.textContent = "Type some message";
        return;
    }

    try {
        await fetch("/api/messages", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                username: currentName,
                text: text
            })
        });

        messageInput.value = "";
        statusBox.textContent = "Message sent";
        loadMessages();
    } catch (error) {
        statusBox.textContent = "Message failed";
    }
}

saveNameButton.addEventListener("click", () => {
    currentName = usernameInput.value;

    if (currentName) {
        statusBox.textContent = "Name saved as " + currentName;
    } else {
        statusBox.textContent = "Enter a name first";
    }
});

sendButton.addEventListener("click", sendMessage);

loadMessages();
setInterval(loadMessages, 2000);
