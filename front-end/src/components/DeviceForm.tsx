import { useState, useEffect, FormEvent } from "react";
import { getUserById, updateUser, createUser } from "../apis/user-api";
import { getDeviceById, updateDevice, createDevice } from "../apis/device-api";
import { useParams } from "react-router-dom";
import Cookies from "js-cookie";

interface Props {
    userId: string;
    deviceId?: string;
}

function DeviceForm(props: Props) {
    const [newDescription, setNewDescription] = useState<string>("");
    const [newAddress, setNewAddress] = useState<string>("");
    const [
        newMaximumHourlyEnergyConsumption,
        setNewMaximumHourlyEnergyConsumption,
    ] = useState<number>(0);

    useEffect(() => {
        if (props.deviceId) {
            getDeviceById(
                props.deviceId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get device succeeded:", data);
                        setNewDescription(data.description);
                        setNewAddress(data.address);
                        setNewMaximumHourlyEnergyConsumption(
                            data.maximumHourlyEnergyConsumption
                        );
                    } else {
                        console.log("Get device failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }
    }, []);

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        if (props.deviceId)
            updateDevice(
                props.deviceId,
                {
                    description: newDescription,
                    address: newAddress,
                    maximumHourlyEnergyConsumption:
                        newMaximumHourlyEnergyConsumption,
                    userId: props.userId,
                },
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Update device succeeded:", data);
                    } else {
                        console.log("Update device failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        else
            createDevice(
                {
                    description: newDescription,
                    address: newAddress,
                    maximumHourlyEnergyConsumption:
                        newMaximumHourlyEnergyConsumption,
                    userId: props.userId,
                },
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Create device succeeded:", data);
                    } else {
                        console.log("Create device failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        window.history.back();
    };

    return (
        <form onSubmit={handleSubmit}>
            <div className="form-group">
                <label>
                    Description:
                    <input
                        className="form-control"
                        type="text"
                        value={newDescription}
                        onChange={(e) => setNewDescription(e.target.value)}
                        required
                    />
                </label>
            </div>
            <br />
            <div className="form-group">
                <label>
                    Address:
                    <input
                        className="form-control"
                        type="text"
                        value={newAddress}
                        onChange={(e) => setNewAddress(e.target.value)}
                    />
                </label>
            </div>
            <br />
            <div className="form-group">
                <label>
                    Maximum Hourly Energy Consumption:
                    <input
                        className="form-control"
                        type="number"
                        step="0.01"
                        value={newMaximumHourlyEnergyConsumption}
                        onChange={(e) =>
                            setNewMaximumHourlyEnergyConsumption(
                                parseFloat(e.target.value) || 0
                            )
                        }
                    />
                </label>
            </div>
            <br />
            <button className="btn btn-primary" type="submit">
                Submit
            </button>
        </form>
    );
}

function DeviceFormWrapper() {
    const { userId, deviceId } = useParams();
    console.log("Device id" + deviceId);
    if (userId) return <DeviceForm userId={userId} deviceId={deviceId} />;
}

export default DeviceFormWrapper;
