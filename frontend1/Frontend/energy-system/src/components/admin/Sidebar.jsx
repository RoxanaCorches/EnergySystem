import { NavLink } from "react-router-dom";
import { FaHome } from "react-icons/fa";
import { LuUsers } from "react-icons/lu";

import { IoMdLogOut } from "react-icons/io";
import { MdImportantDevices } from "react-icons/md";
import { MdAssignmentAdd } from "react-icons/md";
import { PiUserListBold } from "react-icons/pi";
import { BsChatDots } from "react-icons/bs";

export default function Sidebar() {
    const linkClass = ({ isActive }) =>
        `flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 ${
            isActive
                ? "bg-gray-600 text-white shadow-md" 
                : "text-gray-600 hover:bg-gray-200 hover:text-black" 
        }`;

    return (
        <aside className="w-64 h-screen bg-white text-black shadow-lg flex flex-col py-12">
            <div className="px-10 mb-12">
                <h1 className="text-2xl font-bold text-gray-500 tracking-wide">
                    Energy System
                </h1>
            </div>

            <ul className="flex flex-col space-y-6 px-4 text-lg font-medium">
                <li>
                    <NavLink to="/admin" className={linkClass}>
                        <FaHome className=" text-gray-400 text-2xl" />
                        <span className="text-gray-500">Home</span>
                    </NavLink>
                </li>

                <li>
                    <NavLink to="/users" className={linkClass}>
                        <LuUsers className="text-gray-400 text-2xl" />
                        <span className="text-gray-500">Users</span>
                    </NavLink>
                </li>

                <li>
                    <NavLink to="/devices" className={linkClass}>
                        <MdImportantDevices  className="text-gray-400 text-2xl" />
                        <span className="text-gray-500">Devices</span>
                    </NavLink>
                </li>

                <li>
                    <NavLink to="/assign" className={linkClass}>
                        <MdAssignmentAdd className="text-gray-400 text-2xl" />
                        <span className="text-gray-500"> Assignments</span>
                    </NavLink>
                </li>

                 <li>
                    <NavLink to="/viewAssign" className={linkClass}>
                        <PiUserListBold  className="text-gray-400 text-2xl" />
                        <span className="text-gray-500"> View Assignments</span>
                    </NavLink>
                </li>

                <li>
                    <NavLink to="/chatClient" className={linkClass}>
                        <BsChatDots className=" text-gray-400 text-2xl" />
                        <span className="text-gray-500">Chat Client</span>
                    </NavLink>
                </li>

                <li className="mt-auto">
                    <NavLink
                        to="/"
                        className={linkClass}>
                        <IoMdLogOut className="text-gray-400 text-2xl" />
                        <span className="text-gray-500">Logout</span>
                    </NavLink>
                </li>
            </ul>
        </aside>
    );
}
