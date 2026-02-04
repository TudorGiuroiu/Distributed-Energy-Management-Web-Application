import Button from "./Button";
import { useNavigate } from "react-router-dom";
import Cookies from "js-cookie";

function NavigationBar() {
    const navigate = useNavigate();
    const isJwtPresent = Cookies.get("jwt") != null;
    
    const handleNavigationLogin = () => {
        navigate("/login");
    };

    const handleNavigateAccount = () => {
        navigate("/account");
    };

    const handleNavigateHome = () => {
        navigate("/");
    };

    const handleLogout = () => {
        const allCookies = Cookies.get();
        Object.keys(allCookies).forEach(cookieName => Cookies.remove(cookieName));
        navigate("/");
    }
    
    return (
        <div>
            {!isJwtPresent && <Button label="Login" onClick={handleNavigationLogin}></Button>}
            {isJwtPresent && <Button label="Logout" onClick={handleLogout}></Button>}
            <Button label="Account" onClick={handleNavigateAccount}></Button>
            <Button label="Home" onClick={handleNavigateHome}></Button>
        </div>
    );
}

export default NavigationBar;
