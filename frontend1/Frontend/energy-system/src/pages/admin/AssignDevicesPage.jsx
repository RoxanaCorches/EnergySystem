import { useEffect, useState } from "react";
import { getDevices } from "../../services/deviceService";
import { getUsers } from "../../services/userService";
import { assignDevices } from "../../services/assignService";

export default function AssignDevicePage() {
  const [users, setUsers] = useState([]);
  const [devices, setDevices] = useState([]);
  const [selectedUser, setSelectedUser] = useState("");
  const [selectedDevice, setSelectedDevice] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        const [u, d] = await Promise.all([getUsers(), getDevices()]);
        setUsers(u);
        setDevices(d);
      } catch (err) {
        console.error("Error loading data:", err);
      }
    }
    loadData();
  }, []);

  const handleAssign = async () => {
    if (!selectedUser || !selectedDevice) {
      setMessage("Selectează un user și un device!");
      return;
    }

    try {
      const result = await assignDevices(selectedUser, selectedDevice);
      setMessage(result);
    } catch (err) {
      setMessage(`Eroare: ${err.message}`);
    }
  };

  return (
    <div className="max-w-lg mx-auto mt-10 bg-white shadow-lg rounded-2xl p-6">
      <h2 className="text-2xl font-bold mb-4 text-gray-800">Assign Device to User</h2>

      {message && <div className="mb-4 text-blue-700">{message}</div>}

      <div className="space-y-4">
        <div>
          <label className="block mb-1 font-medium text-gray-700">Select User:</label>
          <select
            className="w-full border border-gray-300 rounded-lg px-3 py-2"
            value={selectedUser}
            onChange={(e) => setSelectedUser(e.target.value)}
          >
            <option value="">-- Select User --</option>
            {users.map((u) => (
              <option key={u.id} value={u.id}>{u.name}</option>
            ))}
          </select>
        </div>

        <div>
          <label className="block mb-1 font-medium text-gray-700">Select Device:</label>
          <select
            className="w-full border border-gray-300 rounded-lg px-3 py-2"
            value={selectedDevice}
            onChange={(e) => setSelectedDevice(e.target.value)}
          >
            <option value="">-- Select Device --</option>
            {devices.map((d) => (
              <option key={d.id} value={d.id}>{d.name}</option>
            ))}
          </select>
        </div>
            
           <button
            onClick={handleAssign}
            style={{
                backgroundColor: '#6b7280', 
                color: 'white',
                padding: '0.5rem 1rem',
                borderRadius: '0.5rem',
                border: 'none',
                cursor: 'pointer',
                transition: 'background-color 0.3s',
             }}
            onMouseEnter={e => (e.currentTarget.style.backgroundColor = '#4b5563')} 
            onMouseLeave={e => (e.currentTarget.style.backgroundColor = '#6b7280')} 
          >
             Assign Device
          </button>
      </div>
    </div>
  );
}
