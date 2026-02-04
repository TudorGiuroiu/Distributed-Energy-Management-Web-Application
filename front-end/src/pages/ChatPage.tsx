import { useState, useEffect } from "react";
import Chat from "../components/Chat";
import Cookies from "js-cookie";
import { useParams } from "react-router-dom";
import { getUserById } from "../apis/user-api";
import Button from "../components/Button";
import { useNavigate } from "react-router-dom";

interface User {
    id: string;
    username: string;
}

function ChatPage() {
    
    const navigate = useNavigate();
    const { receiverId } = useParams<{ receiverId: string }>();

    const [sender, setSender] = useState<User | null>(null);
    const [receiver, setReceiver] = useState<User | null>(null);

    useEffect(() => {
        const idFromCookies = Cookies.get("id");
        const usernameFromCookies = Cookies.get("username");
        console.log(idFromCookies);
        console.log(usernameFromCookies);
        console.log(receiverId);
        if (idFromCookies) {
            setSender({
                id: idFromCookies,
                username: usernameFromCookies
            });
        }

        if (receiverId) {
            getUserById(
                receiverId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get user succeeded:", data);
                        setReceiver({
                            id: receiverId,
                            username: data.name
                        });
                    } else {
                        console.log("Get user failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }
    }, []);

    if (sender === null || receiver === null) {
        return <div>Loading...</div>;
    }

    const handleNavigateBack = () => {
        navigate("/account");
    }
    
    return (
        <div>
            <Button label="Back" onClick={handleNavigateBack}></Button>
            <h1>Chat Page</h1>
            <Chat sender={sender} receiver={receiver} />
        </div>
    );
}

export default ChatPage;
