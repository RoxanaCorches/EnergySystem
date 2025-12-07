import { useState, useEffect } from 'react';
import { FaSpinner } from 'react-icons/fa';
import { LuCpu } from 'react-icons/lu';
import { getDevicesForUser } from '../../services/assignService';
import { useNavigate } from "react-router-dom";   

export default function MyDevicesPage() {
  const [devices, setDevices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const navigate = useNavigate();  

  useEffect(() => {
    const loadDevicesForUser = async () => {
      try {
        setLoading(true);
        const idUser = localStorage.getItem("idUser");
        const data = await getDevicesForUser(idUser);
        console.log("Id ul este:", idUser);
        setDevices(data);
        console.log("Devices for user:", data);
      } catch (err) {
        setError(err.message);
        console.error('Error fetching devices:', err);
      } finally {
        setLoading(false);
      }
    };

    loadDevicesForUser();
  }, []);

  return (
    <div className="overflow-x-auto">
      <div className="flex justify-between items-center mb-4">
        <h2 className="text-2xl font-bold text-gray-800">My Devices</h2>
      </div>

      <table className="w-full">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Max Consumption</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Description</th>
            <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
          </tr>
        </thead>

        <tbody className="bg-white divide-y divide-gray-200">
          {loading ? (
            <tr>
              <td colSpan="5" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <FaSpinner className="text-gray-400 text-4xl animate-spin" />
                  <div className="text-gray-500 text-lg">Loading devices...</div>
                </div>
              </td>
            </tr>
          ) : error ? (
            <tr>
              <td colSpan="5" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <div className="text-red-500 text-4xl">⚠️</div>
                  <div className="text-red-500 text-lg">Error loading devices</div>
                  <div className="text-gray-400 text-sm">{error}</div>
                  <button
                    onClick={() => window.location.reload()}
                    className="bg-purple-600 text-white px-4 py-2 rounded-lg hover:bg-purple-700 transition-colors"
                  >
                    Retry
                  </button>
                </div>
              </td>
            </tr>
          ) : devices.length === 0 ? (
            <tr>
              <td colSpan="5" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <LuCpu className="text-gray-400 text-4xl" />
                  <div className="text-gray-500 text-lg">No devices found</div>
                  <div className="text-gray-400 text-sm">Add your first device to get started</div>
                </div>
              </td>
            </tr>
          ) : (
            devices.map((device, index) => (
              <tr key={device.id} className={index % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{device.id}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{device.name}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{device.maxConsumption}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{device.description}</td>
                <td className="px-6 py-4 whitespace-nowrap text-center">
                   <button
                      onClick={() => navigate(`/historicalEnergyConsumption?deviceId=${device.id}`)}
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
                     View Consumption
                  </button>
                </td>

              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
