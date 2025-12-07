import { useState, useEffect, useRef } from "react";
import { useWebSocket } from "../../components/client/WebSocketContext.jsx";

export default function ChatBotPage() {
  const { chatMessages, addUserMessage, sendToBot } = useWebSocket();
  const [input, setInput] = useState("");

  const chatEndRef = useRef(null);

  const handleSend = () => {
    if (!input.trim()) return;

    addUserMessage(input);
    sendToBot(input);
    setInput("");
  };

  useEffect(() => {
    chatEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [chatMessages]);

  return (
    <div className="p-8 flex flex-col h-full bg-gray-100">
      <h2 className="text-2xl font-bold text-gray-800 mb-4">Chat Support</h2>
      <div
        className="bg-white p-4 rounded-lg shadow overflow-y-auto"
        style={{ height: "60vh" }}  
      >
        {chatMessages.map((msg, index) => (
          <div
            key={index}
            className={`mb-4 flex ${
              msg.sender === "user" ? "justify-end" : "justify-start"
            }`}
          >
            <div
              className={`px-4 py-2 rounded-xl max-w-xs ${
                msg.sender === "user"
                  ? "bg-blue-500 text-white"
                  : "bg-gray-300 text-black"
              }`}
            >
              {msg.text}
            </div>
          </div>
        ))}

        <div ref={chatEndRef}></div>
      </div>

      <div className="mt-4 flex">
        <input
          className="flex-1 p-3 border rounded-lg text-lg"
          placeholder="Scrie un mesaj..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleSend()}
        />

        <button
          style={{
            backgroundColor: "#6b7280",
            color: "white",
            padding: "0.5rem 1rem",
            borderRadius: "0.5rem",
            border: "none",
            cursor: "pointer",
            transition: "0.3s",
          }}
          onMouseEnter={(e) =>
            (e.currentTarget.style.backgroundColor = "#4b5563")
          }
          onMouseLeave={(e) =>
            (e.currentTarget.style.backgroundColor = "#6b7280")
          }
          onClick={handleSend}
        >
          Trimite
        </button>
      </div>
    </div>
  );
}