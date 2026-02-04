import React from "react";
import { BrowserRouter as Router, Route, Routes } from "react-router-dom";
import NavigationBar from "./components/NavigationBar";
import HomePage from "./pages/HomePage";
import ErrorPage from "./pages/ErrorPage";
import LoginForm from "./components/LoginForm";
import AccountPage from "./pages/AccountPage";
import UserPage from "./pages/UserPage";
import UserForm from "./components/UserForm";
import DeviceFormWrapper from "./components/DeviceForm";
import PrivateRoute from "./components/PrivateRoute";
import AdminRoute from "./components/AdminRoute";
import ChatPage from "./pages/ChatPage";

class App extends React.Component {
    render() {
        return (
            <div>
                <Router>
                    <NavigationBar />
                    <Routes>
                        <Route element={<AdminRoute />}>
                            <Route
                                path="/user/:userId"
                                element={<UserPage />}
                            />
                        </Route>
                        <Route element={<AdminRoute />}>
                            <Route
                                path="/user/:userId/device/:deviceId"
                                element={<DeviceFormWrapper />}
                            />
                        </Route>
                        <Route element={<AdminRoute />}>
                            <Route
                                path="/user/:userId/device"
                                element={<DeviceFormWrapper />}
                            />
                        </Route>
                        <Route element={<AdminRoute />}>
                            <Route path="/newUser" element={<UserForm />} />
                        </Route>
                        <Route path="/" element={<HomePage />} />
                        <Route path="/login" element={<LoginForm />} />
                        <Route element={<PrivateRoute />}>
                            <Route path="/chat/:receiverId" element={<ChatPage />} />
                        </Route>
                        <Route element={<PrivateRoute />}>
                            <Route path="/account" element={<AccountPage />} />
                        </Route>
                        <Route path="*" element={<ErrorPage />} />
                    </Routes>
                </Router>
            </div>
        );
    }
}

export default App;
