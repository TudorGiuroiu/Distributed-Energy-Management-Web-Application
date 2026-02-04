import { HOST } from "../commons/hosts";
import { performRequest, Callback } from "../commons/rest-client";
import { endpoints } from "../commons/endpoints";

interface User {
    name: string;
    password: string;
    roles: string[];
}

function getUserById(userid : string, callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.user + '/' + userid, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function getUsers(callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.user, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function getAdmins(callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.admin, {
        method: 'GET',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function updateUser(userId: string, user : User, callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.user + '/' + userId , {
        method: 'PUT',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(user)
    });

    console.log("URL: " + request.url);
    console.log("body:");
    console.log(JSON.stringify(user));

    performRequest(request, callback, token);
}

function deleteUser(userId: string, callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.user + '/' + userId, {
        method: 'DELETE',
    });

    console.log("URL: " + request.url);

    performRequest(request, callback, token);
}

function createUser(user : User, callback : Callback, token : string){
    let request = new Request(HOST.user_backend_api + endpoints.user , {
        method: 'POST',
        headers : {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(user)
    });

    console.log("URL: " + request.url);
    console.log("body:");
    console.log(JSON.stringify(user));

    performRequest(request, callback, token);
}

export { getUserById, getUsers, getAdmins, updateUser, deleteUser, createUser };
