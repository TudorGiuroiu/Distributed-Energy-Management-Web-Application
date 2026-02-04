import { Route, Outlet, Navigate } from "react-router-dom";
import Cookies from "js-cookie";

function PrivateRoute() {
    const isJwtPresent = Cookies.get("jwt") != null;

    return isJwtPresent ? <Outlet/> : <Navigate to="/login"/>
}

export default PrivateRoute;
