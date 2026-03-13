import { createContext, useContext, useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

const WebSocketContext = createContext(null);

export const WebSocketProvider = ({ children }) => {
  const [alerts, setAlerts] = useState([]);

  const [chatMessages, setChatMessages] = useState([]);

  const [adminMessages, setAdminMessages] = useState([]);

  const [adminPanelMessages, setAdminPanelMessages] = useState([]);

  const userId = localStorage.getItem("idUser");

  useEffect(() => {
    const socket = new SockJS("/websocket/ws");
    const stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
      console.log("CONNECTED WebSocket");

      stompClient.subscribe("/topic/overconsumption", (msg) => {
        setAlerts((prev) => [...prev, JSON.parse(msg.body)]);
      });

      stompClient.subscribe(`/topic/bot/${userId}`, (msg) => {
        setChatMessages((prev) => [
          ...prev,
          { sender: "bot", text: msg.body }
        ]);
      });

      stompClient.subscribe(`/topic/client/${userId}`, (msg) => {
        setAdminMessages((prev) => [
          ...prev,
          { sender: "admin", text: msg.body }
        ]);
      });

    
      stompClient.subscribe(`/topic/support/incoming`, (msg) => {
        const parsed = JSON.parse(msg.body);
        setAdminPanelMessages((prev) => [
          ...prev,
          { sender: "client", text: parsed.message, userId: parsed.userId }
        ]);
      });
    });
  }, [userId]);

  
  const addUserMessage = (text) => {
    setChatMessages((prev) => [...prev, { sender: "user", text }]);
  };

  const sendToBot = async (text) => {
    await fetch("/chat/api/support/chat", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId, message: text }),
    });
  };

  
  const addAdminUserMessage = (text) => {
    setAdminMessages((prev) => [...prev, { sender: "user", text }]);
  };

  const sendToAdmin = async (text) => {
    await fetch("/chat/api/support/chat/admin", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId, message: text }),
    });
  };

    const addAdminPanelMessage = (text) => {
    setAdminPanelMessages((prev) => [...prev, { sender: "user", text }]);
  };

  const adminSendToClient = async (targetUserId, text) => {
    await fetch("/chat/api/support/chat/admin/reply", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: targetUserId, message: text }),
    });
  };

  return (
    <WebSocketContext.Provider
      value={{
        alerts,

        // CHAT BOT
        chatMessages,
        addUserMessage,
        sendToBot,

        // CHAT CLIENT UI
        adminMessages,
        addAdminUserMessage,
        sendToAdmin,

        // CHAT ADMIN UI 
        adminPanelMessages,
        addAdminPanelMessage,
        adminSendToClient
      }}
    >
      {children}
    </WebSocketContext.Provider>
  );
};

// eslint-disable-next-line react-refresh/only-export-components
export const useWebSocket = () => useContext(WebSocketContext);
