import React, { useEffect, useState } from "react";
import { Line } from "react-chartjs-2";
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
} from "chart.js";
import { getConsumptions } from "../apis/consumptions-api";
import { getDevicesByUserId } from "../apis/device-api";
import Cookies from "js-cookie";

// Register Chart.js components
ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend
);

interface Props {
    userId: string;
    date: Date;
}

interface Consumption {
    id: string;
    timestamp: number;
    value: number;
    deviceId: string;
}

interface Device {
    id: string;
    description: string;
    address: string;
    maximumHourlyEnergyConsumption: number;
    userId: string;
}

const ConsumptionChart: React.FC<Props> = ({ userId, date }) => {
    const [consumptions, setConsumptions] = useState<Consumption[]>([]);
    const [devices, setDevices] = useState<Device[]>([]);

    useEffect(() => {
        if (userId) {
            if (date)
                getConsumptions(
                    userId,
                    date,
                    (data, status, error) => {
                        if (status === 200) {
                            console.log(
                                "Get consumptions by user ID succeeded:",
                                data
                            );
                            setConsumptions(data);
                        } else
                            console.log(
                                "Get consumptions by user ID failed:",
                                error
                            );
                    },
                    Cookies.get("jwt")
                );
            getDevicesByUserId(
                userId,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get devices by user ID succeeded:", data);
                        setDevices(data);
                    } else console.log("Get devices by user ID failed:", error);
                },
                Cookies.get("jwt")
            );
        }
    }, [userId, date]);

    const getDeviceDescription = (deviceId: string): string | undefined => {
        const device = devices.find((d) => d.id === deviceId);
        return device?.description;
    };

    const groupedConsumptions: Record<string, number[]> = {};
    consumptions.forEach((consumption) => {
        const date = new Date(consumption.timestamp);
        const hour = date.getHours();

        if (!groupedConsumptions[consumption.deviceId]) {
            groupedConsumptions[consumption.deviceId] = new Array(24).fill(0);
        }

        groupedConsumptions[consumption.deviceId][hour] = consumption.value;
    });

    const datasets = Object.keys(groupedConsumptions).map(
        (deviceId, index) => ({
            label: `Device ${getDeviceDescription(deviceId)}`,
            data: groupedConsumptions[deviceId],
            borderColor: `hsl(${
                (index * 360) / Object.keys(groupedConsumptions).length
            }, 100%, 50%)`, // Dynamic color
            backgroundColor: `rgba(75, 192, 192, 0.2)`,
            tension: 0.4,
        })
    );

    const data = {
        labels: Array.from({ length: 24 }, (_, i) => `${i}:00`),
        datasets,
    };

    const options = {
        responsive: true,
        plugins: {
            legend: {
                position: "top" as const,
            },
            title: {
                display: true,
                text: "Hourly Consumption Line Chart",
            },
        },
        scales: {
            x: {
                title: {
                    display: true,
                    text: "Hours",
                },
            },
            y: {
                title: {
                    display: true,
                    text: "Consumption (kWh)",
                },
                beginAtZero: true,
            },
        },
    };

    return <Line data={data} options={options} />;
};

export default ConsumptionChart;
