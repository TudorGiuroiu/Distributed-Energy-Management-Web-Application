import { authenticateUser } from "../apis/auth-api";
import { useState } from "react";
import Cookies from "js-cookie";
import { useNavigate } from "react-router-dom";

function LoginForm() {
  const navigate = useNavigate();
  const [username, setUsername] = useState<string>("");
  const [password, setPassword] = useState<string>("");
  // Renamed 'err' to 'error' to match the 'setError' setter convention
  const [error, setError] = useState<string>("");
  const [loading, setLoading] = useState<boolean>(false);

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    // Renamed the callback parameter to 'apiError' to prevent shadowing the 'error' state variable
    authenticateUser({ username, password }, (data, status, apiError) => {
      setLoading(false);
      if (status === 200) {
        console.log("Login successful:", data);

        Cookies.set("id", data.id, { expires: 1 });
        Cookies.set("username", data.name, { expires: 1 });
        Cookies.set("roles", data.roles, { expires: 1 });
        Cookies.set("jwt", data.jwt, { expires: 1 });
        navigate("/account");
      } else {
        console.log("Login unsuccessful:", apiError);
        apiError ? setError(apiError) : setError("Failed");
      }
    });
  };

  return (
    <div>
      <h2>Login</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="username">Username:</label>
          <input
            className="form-control"
            id="username"
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </div>
        <div className="form-group">
          <label htmlFor="password">Password:</label>
          <input
            className="form-control"
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>
        <button type="submit" disabled={loading} className="btn btn-primary">
          {loading ? "Logging in..." : "Login"}
        </button>
        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}
      </form>
    </div>
  );
}

export default LoginForm;
