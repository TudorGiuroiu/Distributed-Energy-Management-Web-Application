import { HOST } from "../commons/hosts";
import { performRequest, Callback } from "../commons/rest-client";
import { endpoints } from "../commons/endpoints";

function getMessages(adminId : string, clientId : string, callback : Callback, token : string){
    let request = new Request(HOST.chat_backend_api + endpoints.message + '/' + adminId + '/' + clientId, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

export { getMessages };
