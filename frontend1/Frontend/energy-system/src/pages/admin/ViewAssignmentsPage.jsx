import { useState, useEffect } from 'react';
import { FaSpinner, FaChevronDown, FaChevronUp } from 'react-icons/fa';
import { getAllUsersDevices } from '../../services/assignService';

export default function ViewAssignmentsPage() {
  const [usersDevices, setUsersDevices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [expandedUsers, setExpandedUsers] = useState(new Set());

  useEffect(() => {
    const loadUsersDevices = async () => {
      try {
        setLoading(true);
        const data = await getAllUsersDevices();
        setUsersDevices(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    loadUsersDevices();
  }, []);

  const toggleUserExpansion = (userId) => {
    setExpandedUsers(prev => {
      const newSet = new Set(prev);
      if (newSet.has(userId)) {
        newSet.delete(userId);
      } else {
        newSet.add(userId);
      }
      return newSet;
    });
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-8">
        <FaSpinner className="text-gray-400 animate-spin mr-2" />
        <span className="text-gray-600">Loading...</span>
      </div>
    );
  }

  if (error) {
    return (
      <div className="text-center py-8">
        <p className="text-red-600 mb-2">{error}</p>
        <button
          onClick={() => window.location.reload()}
          className="text-sm text-gray-600 underline"
        >
          Retry
        </button>
      </div>
    );
  }

  if (usersDevices.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        No assignments found
      </div>
    );
  }

  return (
    <div>
      <h2 className="text-2xl font-bold text-gray-800">User Device Assignments</h2>
      <div className="space-y-2">
        {usersDevices.map((userData) => {
          const userId = userData.userId || userData.id;
          const userName = userData.userName || userData.name || 'Unknown User';
          const isExpanded = expandedUsers.has(userId);
          const hasDevices = userData.devices && userData.devices.length > 0;

          return (
            <div key={userId} className="border-b border-gray-200">
              <div
                className="py-3 cursor-pointer hover:text-gray-700"
                onClick={() => toggleUserExpansion(userId)}
              >
                <div className="flex items-center justify-between">
                  <div>
                    <span className="font-medium text-gray-900">{userName}</span>
                    <span className="text-sm text-gray-500 ml-2">
                      ({hasDevices ? userData.devices.length : 0} devices)
                    </span>
                  </div>
                  {hasDevices && (
                    <span className="text-gray-400">
                      {isExpanded ? <FaChevronUp /> : <FaChevronDown />}
                    </span>
                  )}
                </div>
              </div>

              {isExpanded && hasDevices && (
                <div className="pl-4 pb-3 space-y-2">
                  {userData.devices.map((device) => (
                    <div key={device.id} className="text-sm text-gray-700 py-2 border-l-2 border-gray-200 pl-3">
                      <div className="font-medium">{device.name}</div>
                      <div className="text-gray-600 mt-1">
                        {device.maxConsumption}W · {device.description || 'No description'}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}