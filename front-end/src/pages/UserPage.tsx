import { useEffect, useState } from "react";
import Cookies from "js-cookie";
import { createDevice, getDevicesByUserId } from "../apis/device-api";
import { getUserById, deleteUser } from "../apis/user-api";
import Button from "../components/Button";
import { useNavigate, useParams } from "react-router-dom";
import UserForm from "../components/UserForm";
import { deleteDevice } from "../apis/device-api";

interface User {
    id: string;
    name: string;
    password: string;
    roles: string[];
}

interface Device {
    id: string;
    description: string;
    address: string;
    maximumHourlyEnergyConsumption: number;
}

function UserPage() {
    const navigate = useNavigate();
    const { userId } = useParams();
    const [user, setUser] = useState<User | null>(null);
    const [devices, setDevices] = useState<Device[]>([]);

    useEffect(() => {
        if (userId) {
            getUserById(
                userId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get user succeeded:", data);
                        setUser(data);
                    } else {
                        console.log("Get user failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
            getDevicesByUserId(
                userId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get devices by user ID succeeded:", data);
                        setDevices(data);
                    } else {
                        console.log("Get devices by user ID failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }
    }, [userId]);

    const delUser = () => {
        if (userId)
            deleteUser(
                userId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Delete user succeeded:", data);
                    } else {
                        console.log("Delete user failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
    };

    const delDevice = (id?: string) => {
        if (id)
            deleteDevice(
                id,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Delete device succeeded:", data);
                        setDevices((prevDevices) =>
                            prevDevices.filter((device) => device.id !== id)
                        );
                    } else {
                        console.log("Delete device failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
    };

    const handleNavigate = (id?: string) => {
        if (id) navigate("/user/" + userId + "/device/" + id);
        else navigate("/user/" + userId + "/device");
    };

    const handleNavigateBack = () => {
        navigate("/account");
    };

    return (
        <div>
            <Button label="Back" onClick={handleNavigateBack}></Button>
            <UserForm id={userId}></UserForm>
            <Button label="Delete" onClick={delUser}></Button>
            <h2>Devices:</h2>
            <ul>
                {devices.map((device) => (
                    <li key={device.id}>
                        {device.description} - {device.address} - Max Energy:{" "}
                        {device.maximumHourlyEnergyConsumption}
                        <Button
                            label="Edit Device"
                            id={device.id}
                            onClick={handleNavigate}
                        ></Button>
                        <Button
                            label="Delete Device"
                            id={device.id}
                            onClick={delDevice}
                        ></Button>
                    </li>
                ))}
            </ul>
            <Button label="Add Device" onClick={handleNavigate}></Button>
        </div>
    );
}

export default UserPage;
