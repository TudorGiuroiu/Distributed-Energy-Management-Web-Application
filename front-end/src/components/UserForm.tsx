import { useState, useEffect, FormEvent } from "react";
import { getUserById, updateUser, createUser } from "../apis/user-api";
import Cookies from "js-cookie";

interface Props {
  readonly id?: string;
}

function UserForm({ id }: Props) {
  const [newName, setNewName] = useState<string>("");
  const [newPassword, setNewPassword] = useState<string>("");
  const [newRoles, setNewRoles] = useState<string[]>(["CLIENT"]);

  const isSelf = Cookies.get("id") === id;

  useEffect(() => {
    if (id) {
      getUserById(
        id,
        (data, status, error) => {
          if (status === 200) {
            setNewName(data.name);
            setNewRoles(data.roles);
          } else {
            console.log("Get user failed:", error);
          }
        },
        Cookies.get("jwt"),
      );
    }
  }, [id]);

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (id) {
      updateUser(
        id,
        { name: newName, password: newPassword, roles: newRoles },
        (data, status, error) => {
          if (status === 200) {
            console.log("Update user succeeded:", data);
          } else {
            console.log("Update user failed:", error);
          }
        },
        Cookies.get("jwt"),
      );
    } else {
      createUser(
        { name: newName, password: newPassword, roles: newRoles },
        (data, status, error) => {
          if (status === 200) {
            console.log("Create user succeeded:", data);
          } else {
            console.log("Create user failed:", error);
          }
        },
        Cookies.get("jwt"),
      );
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-group">
        <label>
          Name:{" "}
          <input
            className="form-control"
            type="text"
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            disabled={isSelf}
            required
          />
        </label>
      </div>

      <br />

      <div className="form-group">
        <label>
          Password:{" "}
          <input
            className="form-control"
            type="text"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            disabled={isSelf}
          />
        </label>
      </div>

      <br />

      <div className="form-group">
        <label>
          Is Admin:{" "}
          <input
            type="checkbox"
            checked={newRoles.includes("ADMINISTRATOR")}
            onChange={() => {
              if (newRoles.includes("ADMINISTRATOR")) {
                setNewRoles(["CLIENT"]);
              } else {
                setNewRoles(["CLIENT", "ADMINISTRATOR"]);
              }
            }}
            disabled={isSelf}
          />
        </label>
      </div>

      <br />

      <button className="btn btn-primary" type="submit" disabled={isSelf}>
        Submit
      </button>
    </form>
  );
}

export default UserForm;
