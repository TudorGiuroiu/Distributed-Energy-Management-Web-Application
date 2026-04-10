import { useState, useEffect, FormEvent } from "react";
import { getDeviceById, updateDevice, createDevice } from "../apis/device-api";
import { useParams } from "react-router-dom";
import Cookies from "js-cookie";

type Props = Readonly<{
  userId: string;
  deviceId?: string;
}>;

function DeviceForm({ userId, deviceId }: Props) {
  const [newDescription, setNewDescription] = useState<string>("");
  const [newAddress, setNewAddress] = useState<string>("");
  const [
    newMaximumHourlyEnergyConsumption,
    setNewMaximumHourlyEnergyConsumption,
  ] = useState<number>(0);

  useEffect(() => {
    if (deviceId) {
      getDeviceById(
        deviceId,
        (data, status, error) => {
          if (status === 200) {
            console.log("Get device succeeded:", data);
            setNewDescription(data.description);
            setNewAddress(data.address);
            setNewMaximumHourlyEnergyConsumption(
              data.maximumHourlyEnergyConsumption,
            );
          } else {
            console.log("Get device failed:", error);
          }
        },
        Cookies.get("jwt"),
      );
    }
  }, [deviceId]);

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    const payload = {
      description: newDescription,
      address: newAddress,
      maximumHourlyEnergyConsumption: newMaximumHourlyEnergyConsumption,
      userId,
    };

    const callback = (data: unknown, status: number, error: unknown) => {
      if (status === 200) {
        console.log(
          deviceId ? "Update device succeeded:" : "Create device succeeded:",
          data,
        );
      } else {
        console.log(
          deviceId ? "Update device failed:" : "Create device failed:",
          error,
        );
      }
    };

    if (deviceId) {
      updateDevice(deviceId, payload, callback, Cookies.get("jwt"));
    } else {
      createDevice(payload, callback, Cookies.get("jwt"));
    }

    globalThis.history.back();
  };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-group">
        <label htmlFor="description">Description:</label>
        <input
          id="description"
          className="form-control"
          type="text"
          value={newDescription}
          onChange={(e) => setNewDescription(e.target.value)}
          required
        />
      </div>

      <br />

      <div className="form-group">
        <label htmlFor="address">Address:</label>
        <input
          id="address"
          className="form-control"
          type="text"
          value={newAddress}
          onChange={(e) => setNewAddress(e.target.value)}
        />
      </div>

      <br />

      <div className="form-group">
        <label htmlFor="consumption">Maximum Hourly Energy Consumption:</label>
        <input
          id="consumption"
          className="form-control"
          type="number"
          step="0.01"
          value={newMaximumHourlyEnergyConsumption}
          onChange={(e) =>
            setNewMaximumHourlyEnergyConsumption(
              Number.parseFloat(e.target.value) || 0,
            )
          }
        />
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

  if (!userId) return null;

  return <DeviceForm userId={userId} deviceId={deviceId} />;
}

export default DeviceFormWrapper;
