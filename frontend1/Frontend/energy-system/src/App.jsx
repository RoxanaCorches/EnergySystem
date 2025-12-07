import { BrowserRouter, Routes, Route } from "react-router-dom";

import LoginPage from "./pages/LoginPage";
import AppLayout from "./components/admin/AppLayout.jsx";
import AdminPage from "./pages/admin/AdminPage.jsx";
import UsersPage from "./pages/admin/UsersPage.jsx";
import UpdateUserPage from "./pages/admin/UpdateUserPage.jsx";
import AddUserPage from "./pages/admin/AddUserPage.jsx";
import DevicesPage from "./pages/admin/DevicesPage.jsx";
import UpdateDevicePage from "./pages/admin/UpdateDevicePage.jsx";
import AddDevicePage from "./pages/admin/AddDevicePage.jsx";
import DeviceUser from "./pages/admin/DeviceUser.jsx";
import AssignDevicePage from "./pages/admin/AssignDevicesPage.jsx";
import ViewAssignmentsPage from "./pages/admin/ViewAssignmentsPage.jsx";
import AppLayoutClient from "./components/client/AppLayoutClient.jsx";
import ClientPage from "./pages/client/ClientPage.jsx";
import MyDevicesPage from "./pages/client/MyDevicesPage.jsx";
import ViewiHistoricalEnergyConsumption from "./pages/client/ViewiHistoricalEnergyConsumption.jsx";
import { WebSocketProvider } from "./components/client/WebSocketContext.jsx";
import ChatBotPage from "./pages/client/ChatBotPage.jsx";
import ChatAdminPage from "./pages/client/ChatAdminPage.jsx";
import ChatClientPage from "./pages/admin/ChatClientPage.jsx";


function App() {
  return (
   
      <BrowserRouter>
       <WebSocketProvider>
        <Routes>
          <Route path="/" element={<LoginPage />} />
          <Route element={<AppLayout />}>
            <Route path="/admin" element={<AdminPage />} />

            <Route path="/users" element={<UsersPage />} />
            <Route path="/users/edit/:id" element={<UpdateUserPage />} />
            <Route path="/users/add" element={<AddUserPage />} />

            <Route path="/devices" element={<DevicesPage />} />
            <Route path="/devices/edit/:id" element={<UpdateDevicePage />} />
            <Route path="/devices/add" element={<AddDevicePage />} />

            <Route path="/device-user" element={<DeviceUser />} />
            <Route path="/assign" element={<AssignDevicePage />} />
            <Route path="/viewAssign" element={<ViewAssignmentsPage />} />
             <Route path="/chatClient" element={<ChatClientPage />} />
          </Route>

          <Route element={<AppLayoutClient />}>
            <Route path="/client" element={<ClientPage />} />
            <Route path="/myDevices" element={<MyDevicesPage />} />
            <Route
              path="/historicalEnergyConsumption"
              element={<ViewiHistoricalEnergyConsumption />}
            />
             <Route path="/chatBot" element={<ChatBotPage />} />
             <Route path="/chatAdmin" element={<ChatAdminPage />} />
          </Route>

        </Routes>
         </WebSocketProvider>
      </BrowserRouter>
   
  );
}

export default App;
