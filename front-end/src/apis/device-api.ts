import { HOST } from "../commons/hosts";
import { performRequest, Callback } from "../commons/rest-client";
import { endpoints } from "../commons/endpoints";

interface Device {
    description: string;
    address: string;
    maximumHourlyEnergyConsumption: number;
    userId: string;
}

function getDevicesByUserId(userid : string, callback : Callback, token : string){
    let request = new Request(HOST.device_backend_api + endpoints.devicesByUser + userid, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function getDeviceById(deviceId : string, callback : Callback, token : string){
    let request = new Request(HOST.device_backend_api + endpoints.device + '/' + deviceId, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function updateDevice(deviceId: string, device : Device, callback : Callback, token : string){
    let request = new Request(HOST.device_backend_api + endpoints.device + '/' + deviceId , {
        method: 'PUT',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(device)
    });

    console.log("URL: " + request.url);
    console.log("body:");
    console.log(JSON.stringify(device));

    performRequest(request, callback, token);
}

function createDevice(device : Device, callback : Callback, token : string){
    let request = new Request(HOST.device_backend_api + endpoints.device, {
        method: 'POST',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(device)
    });

    console.log("URL: " + request.url);
    console.log("body:");
    console.log(JSON.stringify(device));

    performRequest(request, callback, token);
}

function deleteDevice(deviceId: string, callback : Callback, token : string){
    let request = new Request(HOST.device_backend_api + endpoints.device + '/' + deviceId, {
        method: 'DELETE',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

export { getDevicesByUserId, getDeviceById, updateDevice, createDevice, deleteDevice };
