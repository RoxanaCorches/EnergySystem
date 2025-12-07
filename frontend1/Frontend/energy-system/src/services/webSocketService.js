/*
import SockJS from "sockjs-client";
import { Stomp } from "@stomp/stompjs";

console.log("Connecting to WebSocket...");

const socket = new SockJS("http://localhost/websocket/ws");
const stompClient = Stomp.over(socket);

stompClient.connect(
  {},
  () => {
    console.log("CONNECTED to WS!");

    stompClient.subscribe("/topic/overconsumption", (msg) => {
      const payload = JSON.parse(msg.body);
      console.log("🔥 Overconsumption alert:", payload);
    });
  },
  (error) => {
    console.error("❌ WebSocket ERROR:", error);
  }
);
*/
