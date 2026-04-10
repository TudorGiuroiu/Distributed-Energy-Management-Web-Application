import { useEffect, useState } from "react";
import Cookies from "js-cookie";
// Consolidated the device-api imports and removed unused 'createDevice'
import { getDevicesByUserId, deleteDevice } from "../apis/device-api";
import { getUserById, deleteUser } from "../apis/user-api";
import Button from "../components/Button";
import { useNavigate, useParams } from "react-router-dom";
import UserForm from "../components/UserForm";

interface Device {
  id: string;
  description: string;
  address: string;
  maximumHourlyEnergyConsumption: number;
}

function UserPage() {
  const navigate = useNavigate();
  const { userId } = useParams();

  // Removed the unused 'user' state variables and setter

  const [devices, setDevices] = useState<Device[]>([]);

  useEffect(() => {
    // Early return prevents deep nesting
    if (!userId) return;

    const jwt = Cookies.get("jwt");

    getUserById(
      userId,
      (data, status, error) => {
        if (status === 200) {
          console.log("Get user succeeded:", data);
        } else {
          console.log("Get user failed:", error);
        }
      },
      jwt,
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
      jwt,
    );
  }, [userId]);

  const delUser = () => {
    if (!userId) return;

    deleteUser(
      userId,
      (data, status, error) => {
        if (status === 200) {
          console.log("Delete user succeeded:", data);
        } else {
          console.log("Delete user failed:", error);
        }
      },
      Cookies.get("jwt"),
    );
  };

  const delDevice = (id?: string) => {
    if (!id) return;

    deleteDevice(
      id,
      (data, status, error) => {
        if (status === 200) {
          console.log("Delete device succeeded:", data);
          setDevices((prevDevices) =>
            prevDevices.filter((device) => device.id !== id),
          );
        } else {
          console.log("Delete device failed:", error);
        }
      },
      Cookies.get("jwt"),
    );
  };

  const handleNavigate = (id?: string) => {
    if (id) {
      navigate("/user/" + userId + "/device/" + id);
    } else {
      navigate("/user/" + userId + "/device");
    }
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
