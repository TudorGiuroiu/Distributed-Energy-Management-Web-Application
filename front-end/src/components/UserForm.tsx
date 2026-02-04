import { useState, useEffect, FormEvent } from "react";
import { getUserById, updateUser, createUser } from "../apis/user-api";
import Cookies from "js-cookie";

interface Props {
    id?: string;
}

function UserForm(props: Props) {
    const [newName, setNewName] = useState<string>("");
    const [newPassword, setNewPassword] = useState<string>("");
    const [newRoles, setNewRoles] = useState<string[]>(["CLIENT"]);

    useEffect(() => {
        if (props.id) {
            getUserById(
                props.id,
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Get user succeeded:", data);
                        setNewName(data.name);
                        setNewRoles(data.roles);
                    } else {
                        console.log("Get user failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
        }
    }, []);

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        console.log(newName);
        console.log(newPassword);
        console.log(newRoles);
        if (props.id)
                updateUser(
                    props.id,
                    { name: newName, password: newPassword, roles: newRoles },
                    (data, status, error) => {
                        if (status === 200) {
                            console.log("Update user succeeded:", data);
                        } else {
                            console.log("Update user failed:", error);
                        }
                    },
                    Cookies.get("jwt")
                );
        else
            createUser(
                { name: newName, password: newPassword, roles: newRoles },
                (data, status, error) => {
                    if (status === 200) {
                        console.log("Create user succeeded:", data);
                    } else {
                        console.log("Create user failed:", error);
                    }
                },
                Cookies.get("jwt")
            );
    };

    return (
        <form onSubmit={handleSubmit}>
            <div className="form-group">
                <label>
                    Name:
                    <input
                        className="form-control"
                        type="text"
                        value={newName}
                        onChange={(e) => setNewName(e.target.value)}
                        disabled={Cookies.get("id") === props.id}
                        required
                    />
                </label>
            </div>
            <br />
            <div className="form-group">
                <label>
                    Password:
                    <input
                        className="form-control"
                        type="text"
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        disabled={Cookies.get("id") === props.id}
                    />
                </label>
            </div>
            <br />
            <div className="form-group">
                <label>
                    Is Admin:
                    <input
                        type="checkbox"
                        checked={newRoles.includes("ADMINISTRATOR")}
                        onChange={() => {
                            if (!newRoles.includes("ADMINISTRATOR"))
                                setNewRoles(["CLIENT", "ADMINISTRATOR"]);
                            else setNewRoles(["CLIENT"]);
                        }}
                        disabled={Cookies.get("id") === props.id}
                    />
                </label>
            </div>
            <br />
            <button className="btn btn-primary" type="submit" disabled={Cookies.get("id") === props.id}>Submit</button>
        </form>
    );
}

export default UserForm;
