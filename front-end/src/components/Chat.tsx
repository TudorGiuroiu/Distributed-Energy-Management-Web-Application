import React, { useState, useEffect, useRef } from "react";
import * as StompJs from "@stomp/stompjs";
import { HOST } from "../commons/hosts";
import { getMessages } from "../apis/chat-api";
import "../css/Chat.css";
import Button from "./Button";
import Cookies from "js-cookie";

enum NotificationType {
    SEEN = "SEEN",
    TYPING = "TYPING",
}

interface MessagePayload {
    messageDTO?: Message;
    notificationType?: NotificationType;
}

interface Message {
    timestamp: number;
    text: string;
    senderId: string;
    receiverId: string;
}

interface User {
    id: string;
    username: string;
}

interface Props {
    sender: User;
    receiver: User;
}

const Chat: React.FC<Props> = ({ sender, receiver }) => {
    const [messages, setMessages] = useState<Message[]>([]);
    const [client, setClient] = useState<StompJs.Client | null>(null);
    const [connected, setConnected] = useState(false);
    const [messageText, setMessageText] = useState("");
    const [isTyping, setIsTyping] = useState(false);
    const messagesEndRef = useRef<HTMLDivElement | null>(null);
    const [lastSeenTimestamp, setLastSeenTimestamp] = useState<number | null>(
        null
    );

    useEffect(() => {
        if (sender && receiver) {
            getMessages(
                sender.id,
                receiver.id,
                (data, status, error) => {
                    if (status === 200) {
                        console.log(
                            "Get messages by user IDs succeeded:",
                            data
                        );
                        setMessages(data);
                    } else {
                        console.log("Get devices by user ID failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }

        const stompClient = new StompJs.Client({
            brokerURL: HOST.chat_socket,
            onConnect: (frame) => {
                console.log("Connected: " + frame);
                setConnected(true);
                console.log(`Subscribed to /topic/${receiver.id}/${sender.id}`);
                stompClient.subscribe(
                    `/topic/${receiver.id}/${sender.id}`,
                    (payload: StompJs.Frame) => {
                        console.log("Received: ", payload.body);

                        handleReceivedMessage(payload.body);
                    }
                );
            },
            onStompError: (frame) => {
                console.error("STOMP error:", frame);
            },
        });

        setClient(stompClient);

        if (stompClient) {
            stompClient.activate();
        }

        return () => {
            if (stompClient.active) {
                stompClient.deactivate();
            }
        };
    }, [sender, receiver]);

    useEffect(() => {
        if (messagesEndRef.current) {
            messagesEndRef.current.scrollIntoView({ behavior: "smooth" });
        }
    }, [messages, isTyping, lastSeenTimestamp]);

    const handleReceivedMessage = (payload: string) => {
        const receivedMessage: Message = JSON.parse(payload);
        const receivedNotification: NotificationType = JSON.parse(payload);

        if (receivedMessage.text) {
            setMessages((prevMessages) => [...prevMessages, receivedMessage]);
            setIsTyping(false);
        } else if (receivedNotification) {
            switch (receivedNotification) {
                case NotificationType.TYPING:
                    setIsTyping(true);
                    setTimeout(() => {
                        setIsTyping(false);
                    }, 5000);
                    break;
                case NotificationType.SEEN:
                    setLastSeenTimestamp(Date.now());
                    break;
            }
        }
    };

    const sendNotification = (notificationType: NotificationType) => {
        if (client && connected) {
            const payload: MessagePayload = {
                notificationType,
            };
            client.publish({
                destination: `/app/chat/${sender.id}/${receiver.id}`,
                body: JSON.stringify(payload),
            });
            console.log(
                `Notification ${JSON.stringify(payload)} sent to /app/chat/${
                    sender.id
                }/${receiver.id}`
            );
        }
    };

    const handleSendMessage = () => {
        if (client && connected && messageText !== "") {
            const message: Message = {
                timestamp: Date.now(),
                text: messageText,
                senderId: sender.id,
                receiverId: receiver.id,
            };

            const payload: MessagePayload = {
                messageDTO: message,
            };

            client.publish({
                destination: `/app/chat/${sender.id}/${receiver.id}`,
                body: JSON.stringify(payload),
            });
            console.log(
                `Message ${JSON.stringify(payload)} sent to /app/chat/${
                    sender.id
                }/${receiver.id}`
            );
            setMessages((prevMessages) => [...prevMessages, message]);
            setMessageText("");
        } else {
            console.log("Not connected yet");
        }
    };

    const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
        if (e.key === "Enter") {
            e.preventDefault();
            handleSendMessage();
        }
    };

    return (
        <div
            className="chat-container"
            onClick={() => {
                console.log("Messages container clicked");
                sendNotification(NotificationType.SEEN);
            }}
        >
            <h1>Chat with {receiver.username}</h1>
            <div className="messages-container">
                {messages.map((message, index) => (
                    <div
                        key={index}
                        className={`message-box ${
                            message.senderId === sender.id
                                ? "sender"
                                : "receiver"
                        }`}
                    >
                        <div className="message-text">{message.text}</div>
                        <div className="message-timestamp">
                            {new Date(message.timestamp).toLocaleTimeString()}
                        </div>
                    </div>
                ))}
                {isTyping && (
                    <div className="typing-notification">
                        <span>{receiver.username} is typing...</span>
                    </div>
                )}
                {lastSeenTimestamp && (
                    <div className="seen-notification">
                        <span>
                            Last seen at{" "}
                            {new Date(lastSeenTimestamp).toLocaleTimeString()}
                        </span>
                    </div>
                )}
                <div ref={messagesEndRef} />
            </div>
            <input
                type="text"
                value={messageText}
                onChange={(e) => {
                    setMessageText(e.target.value);
                    sendNotification(NotificationType.TYPING);
                }}
                onKeyDown={handleKeyDown}
                placeholder="Type a message..."
                className="form-control"
            />
            <Button
                label="Send Message"
                onClick={handleSendMessage}
                disabled={!connected || !messageText.trim()}
            ></Button>
        </div>
    );
};

export default Chat;
