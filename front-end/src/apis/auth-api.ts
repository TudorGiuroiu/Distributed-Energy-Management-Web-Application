import { HOST } from "../commons/hosts";
import { performRequest, Callback } from "../commons/rest-client";
import { endpoints } from "../commons/endpoints";


interface UserCredentials {
    username: string;
    password: string;
}

function authenticateUser({ username, password } : UserCredentials, callback : Callback){
    let request = new Request(HOST.user_backend_api + endpoints.login , {
        method: 'POST',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ username, password })
    });

    console.log("URL: " + request.url);

    performRequest(request, callback);
}

export { authenticateUser };
