import { createContext, useContext, useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

const WebSocketContext = createContext(null);

export const WebSocketProvider = ({ children }) => {
  const [alerts, setAlerts] = useState([]);

  // CHAT CLIENT ↔ BOT
  const [chatMessages, setChatMessages] = useState([]);

  // CHAT CLIENT ↔ ADMIN (client UI)
  const [adminMessages, setAdminMessages] = useState([]);

  // CHAT CLIENT ↔ ADMIN (admin UI)
  const [adminPanelMessages, setAdminPanelMessages] = useState([]);

  const userId = localStorage.getItem("idUser");

  useEffect(() => {
    const socket = new SockJS("/websocket/ws");
    const stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
      console.log("CONNECTED WebSocket");

      // ----------------------------------
      // 🔥 OVERCONSUMPTION ALERTS
      // ----------------------------------
      stompClient.subscribe("/topic/overconsumption", (msg) => {
        setAlerts((prev) => [...prev, JSON.parse(msg.body)]);
      });

      // ----------------------------------
      // 🤖 BOT → CLIENT
      // ----------------------------------
      stompClient.subscribe(`/topic/bot/${userId}`, (msg) => {
        setChatMessages((prev) => [
          ...prev,
          { sender: "bot", text: msg.body }
        ]);
      });

      // ----------------------------------
      // 🟢 ADMIN → CLIENT
      // client primește mesajele adminului
      // ----------------------------------
      stompClient.subscribe(`/topic/client/${userId}`, (msg) => {
        setAdminMessages((prev) => [
          ...prev,
          { sender: "admin", text: msg.body }
        ]);
      });

      // ----------------------------------
      // 🔵 CLIENT → ADMIN
      // adminul primește mesajele clientului
      // ----------------------------------
      stompClient.subscribe(`/topic/support/incoming`, (msg) => {
        const parsed = JSON.parse(msg.body);
        setAdminPanelMessages((prev) => [
          ...prev,
          { sender: "client", text: parsed.message, userId: parsed.userId }
        ]);
      });
    });
  }, [userId]);

  // --------------------------
  // CLIENT → BOT
  // --------------------------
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

  // --------------------------
  // CLIENT → ADMIN
  // --------------------------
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
  // --------------------------
  // ADMIN → CLIENT
  // --------------------------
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

        // CHAT CLIENT UI ↔ ADMIN
        adminMessages,
        addAdminUserMessage,
        sendToAdmin,

        // CHAT ADMIN UI ↔ CLIENT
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
