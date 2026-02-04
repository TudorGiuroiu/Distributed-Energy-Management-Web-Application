import React, { useEffect, useState } from "react";
import Cookies from "js-cookie";
import { getDevicesByUserId } from "../apis/device-api";
import { getAdmins, getUsers } from "../apis/user-api";
import { getConsumptions } from "../apis/consumptions-api";
import Button from "../components/Button";
import { useNavigate } from "react-router-dom";
import * as StompJs from "@stomp/stompjs";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";
import ConsumptionChart from "../components/ConsumptionChart";
import { DatePicker } from "rsuite";
import { HOST } from "../commons/hosts";

interface User {
    id: string;
    name: string;
    roles: string[];
    devices: Device[];
}

interface Device {
    id: string;
    description: string;
    address: string;
    maximumHourlyEnergyConsumption: number;
}

function AccountPage() {
    const navigate = useNavigate();
    const [loggedUser, setLoggedUser] = useState<User | null>(null);
    const [allAdmins, setAllAdmins] = useState<User[]>([]);
    const [allUsers, setAllUsers] = useState<User[]>([]);
    const [stompClient, setStompClient] = useState<StompJs.Client | null>(null);
    const [selectedDate, setSelectedDate] = useState<Date>(new Date());

    useEffect(() => {
        const userId = Cookies.get("id");
        const username = Cookies.get("username");
        const roles = Cookies.get("roles")?.split(",") || [];

        const stompClient = new StompJs.Client({
            brokerURL: HOST.monitoring_socket,
            onConnect: (frame) => {
                console.log("Connected: " + frame);
                stompClient.subscribe("/topic/" + userId, (message) => {
                    console.log("Received: ", message.body);
                    const sanitizedDeviceId =
                        message.body.startsWith('"') &&
                        message.body.endsWith('"')
                            ? message.body.slice(1, -1)
                            : message.body;

                    toast.error(
                        `New Message: ${getDeviceDescription(
                            sanitizedDeviceId
                        )} has exceeded the limit!`,
                        {
                            position: "top-right",
                            autoClose: 5000,
                            hideProgressBar: false,
                            closeOnClick: true,
                            pauseOnHover: true,
                            draggable: true,
                            progress: undefined,
                            theme: "colored",
                        }
                    );
                });
            },
            onStompError: (frame) => {
                console.error("STOMP error:", frame);
            },
        });

        setStompClient(stompClient);
        stompClient.activate();

        if (userId) {
            getDevicesByUserId(
                userId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get devices by user ID succeeded:", data);
                        setLoggedUser({
                            id: userId,
                            name: username,
                            roles: roles,
                            devices: data,
                        });
                    } else {
                        console.log("Get devices by user ID failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }

        if (roles.includes("ADMINISTRATOR")) {
            getUsers((data, status, error) => {
                if (status === 200) {
                    console.log("Get users succeeded:", data);
                    setAllUsers(data);
                } else {
                    console.log("Get users failed:", error);
                }
            }, Cookies.get("jwt"));
        }
        else
        {
            getAdmins((data, status, error) => {
                if (status === 200) {
                    console.log("Get admins succeeded:", data);
                    setAllAdmins(data);
                } else {
                    console.log("Get admins failed:", error);
                }
            }, Cookies.get("jwt"));
        }

        return () => {
            stompClient.deactivate();
        };
    }, []);

    const getDeviceDescription = (deviceId: string): string | undefined => {
        const device = loggedUser?.devices.find((d) => d.id === deviceId);
        console.log(loggedUser);
        return device?.description;
    };

    const handleDateChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        const newDate = new Date(event.target.value);
        if (!isNaN(newDate.getTime())) {
            setSelectedDate(newDate);
        }
    };

    const renderAdmins = () => (
        <div>
            <h3>Admins:</h3>
            <ul>
                {allAdmins.map((user, index) => (
                    <li key={user.id}>
                        <strong>{index + 1}.</strong>
                        <h4>{user.name}</h4>
                        {loggedUser?.id !== user.id && (
                            <Button
                                label="Chat"
                                id={user.id}
                                onClick={() => handleChatNavigate(user.id)}
                            ></Button>
                        )}
                    </li>
                ))}
            </ul>
        </div>
    )

    const renderElementsForAdmin = () => (
        <div>
            <h3>Users:</h3>
            <ul>
                {allUsers.map((user, index) => (
                    <li key={user.id}>
                        <strong>{index + 1}.</strong>
                        <h4>{user.name}</h4>
                        <Button
                            label="View"
                            id={user.id}
                            onClick={() => handleNavigate(user.id)}
                        ></Button>
                        {loggedUser?.id !== user.id && (
                            <Button
                                label="Chat"
                                id={user.id}
                                onClick={() => handleChatNavigate(user.id)}
                            ></Button>
                        )}
                    </li>
                ))}
            </ul>
            <Button label="Add New User" onClick={handleAddNewUser}></Button>
        </div>
    );

    const renderElementsForClient = () => (
        <div>
            <h2>Welcome, {loggedUser?.name || "Guest"}!</h2>
            <h3>{loggedUser?.roles}</h3>
            <h5>Your Devices:</h5>
            <ul>
                {loggedUser?.devices.map((device, index) => (
                    <li key={device.id}>
                        <strong>{index + 1}.</strong>
                        <h4>{device.description}</h4>
                        <p>Address: {device.address}</p>
                        <p>
                            Max Energy Consumption:{" "}
                            {device.maximumHourlyEnergyConsumption} kWh
                        </p>
                    </li>
                ))}
            </ul>
        </div>
    );

    const handleAddNewUser = () => {
        navigate("/newUser/");
    };

    const handleNavigate = (id?: string) => {
        navigate("/user/" + id);
    };

    const handleChatNavigate = (id?: string) => {
        navigate("/chat/" + id);
    };

    return (
        <>
            <div style={{ marginBottom: "20px" }}>
                <label htmlFor="datePicker">Select a Date: </label>
                <input
                    id="datePicker"
                    type="date"
                    value={selectedDate.toISOString().split("T")[0]}
                    onChange={handleDateChange}
                />
            </div>
            <div style={{ width: "1000px", height: "400px" }}>
                <ConsumptionChart userId={loggedUser?.id} date={selectedDate} />
            </div>
            {renderElementsForClient()}
            {loggedUser?.roles?.includes("ADMINISTRATOR") &&
                renderElementsForAdmin()}
            {!loggedUser?.roles.includes("ADMINISTRATOR") &&
                renderAdmins()}
            <ToastContainer />
        </>
    );
}

export default AccountPage;
