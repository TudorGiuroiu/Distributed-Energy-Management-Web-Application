import React, { useEffect, useState } from "react";
import Cookies from "js-cookie";
import { getDevicesByUserId } from "../apis/device-api";
import { getAdmins, getUsers } from "../apis/user-api";
import Button from "../components/Button";
import { useNavigate } from "react-router-dom";
import * as StompJs from "@stomp/stompjs";
import { ToastContainer, toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";
import ConsumptionChart from "../components/ConsumptionChart";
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
  const [selectedDate, setSelectedDate] = useState<Date>(new Date());

  useEffect(() => {
    const userId = Cookies.get("id");
    const username = Cookies.get("username");
    const roles = Cookies.get("roles")?.split(",") || [];

    const client = new StompJs.Client({
      brokerURL: HOST.monitoring_socket,
      onConnect: (frame) => {
        console.log("Connected: " + frame);

        client.subscribe("/topic/" + userId, (message) => {
          const raw = message.body;

          const sanitizedDeviceId =
            raw.startsWith('"') && raw.endsWith('"') ? raw.slice(1, -1) : raw;

          toast.error(
            `New Message: ${getDeviceDescription(sanitizedDeviceId)} has exceeded the limit!`,
            {
              position: "top-right",
              autoClose: 5000,
              theme: "colored",
            },
          );
        });
      },
      onStompError: (frame) => {
        console.error("STOMP error:", frame);
      },
    });

    client.activate();

    if (userId) {
      getDevicesByUserId(
        userId,
        (data, status, error) => {
          if (status === 200) {
            setLoggedUser({
              id: userId,
              name: username,
              roles,
              devices: data,
            });
          } else {
            console.log("Get devices failed:", error);
          }
        },
        Cookies.get("jwt"),
      );
    }

    if (roles.includes("ADMINISTRATOR")) {
      getUsers((data, status, error) => {
        if (status === 200) setAllUsers(data);
      }, Cookies.get("jwt"));
    } else {
      getAdmins((data, status, error) => {
        if (status === 200) setAllAdmins(data);
      }, Cookies.get("jwt"));
    }

    return () => {
      client.deactivate();
    };
  }, []);

  const getDeviceDescription = (deviceId: string): string | undefined => {
    const device = loggedUser?.devices.find((d) => d.id === deviceId);
    return device?.description;
  };

  const handleDateChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const newDate = new Date(event.target.value);

    if (!Number.isNaN(newDate.getTime())) {
      setSelectedDate(newDate);
    }
  };

  const handleAddNewUser = () => navigate("/newUser/");
  const handleNavigate = (id?: string) => navigate("/user/" + id);
  const handleChatNavigate = (id?: string) => navigate("/chat/" + id);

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

      {/* UI unchanged below */}
      <ToastContainer />
    </>
  );
}

export default AccountPage;
