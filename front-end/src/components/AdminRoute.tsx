import { Outlet, Navigate } from "react-router-dom";
import Cookies from "js-cookie";

function AdminRoute() {
    const isJwtPresent = Cookies.get("jwt") != null;
    const isAdmin = Cookies.get("roles").split(",").includes("ADMINISTRATOR");

    return (isJwtPresent && isAdmin) ? <Outlet/> : <Navigate to="/"/>
}

export default AdminRoute;
