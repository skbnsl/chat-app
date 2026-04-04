const roomInput = document.getElementById("room-id");
const usernameInput = document.getElementById("username");
const messageInput = document.getElementById("message");
const connectButton = document.getElementById("connect-button");
const sendButton = document.getElementById("send-button");
const messagesBox = document.getElementById("messages");
const statusBox = document.getElementById("status");
const membersBox = document.getElementById("members");
const typingBox = document.getElementById("typing-box");
const roleBox = document.getElementById("role-box");
const messageTypeSelect = document.getElementById("message-type");
const fileNameInput = document.getElementById("file-name");
const fileUrlInput = document.getElementById("file-url");

let socket = null;
let currentName = "";
let currentRoom = "main-room";
let currentUserId = "user-" + Math.floor(Math.random() * 100000);
let typingTimer = null;

function renderMessages(messages) {
    messagesBox.innerHTML = "";
    messages.forEach(addMessageToScreen);
}

function addMessageToScreen(message) {
    const item = document.createElement("div");
    item.className = "message-item";

    const name = document.createElement("strong");
    name.textContent = (message.username || "Anonymous") + " ";

    const meta = document.createElement("div");
    meta.className = "message-meta";
    meta.textContent = (message.role || "WRITE") + " | " + (message.messageType || "TEXT");

    const text = document.createElement("div");
    if (message.messageType && message.messageType !== "TEXT") {
        text.textContent = (message.text || "") + " " + (message.fileName || "") + " " + (message.fileUrl || "");
    } else {
        text.textContent = message.text || "";
    }

    const time = document.createElement("div");
    time.className = "message-time";
    time.textContent = message.createdAt || "";

    item.appendChild(name);
    item.appendChild(meta);
    item.appendChild(text);
    item.appendChild(time);
    messagesBox.appendChild(item);
    messagesBox.scrollTop = messagesBox.scrollHeight;
}

function renderMembers(members) {
    membersBox.innerHTML = "";

    members.forEach((member) => {
        const item = document.createElement("div");
        item.className = "member-item";
        item.textContent = member.username + " (" + member.role + ")";
        membersBox.appendChild(item);

        if (member.userId === currentUserId) {
            roleBox.textContent = "Role: " + member.role;
        }
    });
}

function connectSocket() {
    currentName = usernameInput.value || "Guest";
    currentRoom = roomInput.value || "main-room";

    if (socket && socket.readyState === WebSocket.OPEN) {
        socket.close();
    }

    const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
    socket = new WebSocket(protocol + "//" + window.location.host + "/ws/chat");

    socket.onopen = () => {
        statusBox.textContent = "Socket connected";
        socket.send(JSON.stringify({
            action: "join",
            roomId: currentRoom,
            userId: currentUserId,
            username: currentName
        }));
    };

    socket.onmessage = (event) => {
        const data = JSON.parse(event.data);

        if (data.event === "history") {
            renderMessages(data.messages || []);
        }

        if (data.event === "message" && data.message) {
            addMessageToScreen(data.message);
            typingBox.textContent = "";
        }

        if (data.event === "typing" && data.message) {
            if (data.message.userId !== currentUserId && data.message.typing) {
                typingBox.textContent = data.message.username + " is typing...";
            } else if (data.message.userId !== currentUserId) {
                typingBox.textContent = "";
            }
        }

        if (data.event === "members") {
            renderMembers(data.members || []);
        }

        if (data.event === "system" || data.event === "error") {
            statusBox.textContent = data.note || "";
        }
    };

    socket.onclose = () => {
        statusBox.textContent = "Socket disconnected";
    };
}

function sendMessage() {
    const text = messageInput.value;

    if (!socket || socket.readyState !== WebSocket.OPEN) {
        statusBox.textContent = "Connect first";
        return;
    }

    if (!text && !fileUrlInput.value) {
        statusBox.textContent = "Type a message or file url";
        return;
    }

    socket.send(JSON.stringify({
        action: "message",
        roomId: currentRoom,
        userId: currentUserId,
        username: currentName,
        text: text,
        messageType: messageTypeSelect.value,
        fileName: fileNameInput.value,
        fileUrl: fileUrlInput.value
    }));

    messageInput.value = "";
    fileNameInput.value = "";
    fileUrlInput.value = "";
    sendTyping(false);
}

function sendTyping(isTyping) {
    if (!socket || socket.readyState !== WebSocket.OPEN) {
        return;
    }

    socket.send(JSON.stringify({
        action: "typing",
        roomId: currentRoom,
        userId: currentUserId,
        username: currentName,
        typing: isTyping
    }));
}

connectButton.addEventListener("click", connectSocket);
sendButton.addEventListener("click", sendMessage);

messageInput.addEventListener("input", () => {
    if (!currentName) {
        currentName = usernameInput.value || "Guest";
    }

    sendTyping(true);

    clearTimeout(typingTimer);
    typingTimer = setTimeout(() => {
        sendTyping(false);
    }, 1500);
});
