import { HOST } from "../commons/hosts";
import { performRequest, Callback } from "../commons/rest-client";
import { endpoints } from "../commons/endpoints";

const formatDateToYYYYMMDD = (date: Date): string => {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, "0");
    const day = date.getDate().toString().padStart(2, "0");

    return `${year}-${month}-${day}`;
};

function getConsumptions(userid : string, day: Date, callback: Callback, token : string){
    let request = new Request(HOST.monitoring_backend_api + endpoints.consumptionsByUser + userid + '/' + formatDateToYYYYMMDD(day), {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

export { getConsumptions };
