import { useState, useEffect } from 'react';
import { FaEye, FaEdit, FaTrash, FaSpinner } from 'react-icons/fa';
import { LuUsers } from 'react-icons/lu';
import { getUsers,deleteUser } from '../../services/userService';
import { useNavigate } from 'react-router-dom';

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const loadUsers = async () => {
      try {
        setLoading(true);
        const data = await getUsers();
        setUsers(data);
        console.log("Users:", data);
      } catch (err) {
        setError(err.message);
        console.error('Error fetching users:', err);
      } finally {
        setLoading(false);
      }
    };

    loadUsers();
  }, []);

  const handleView = (userId) => {
    const user = users.find(u => u.id === userId);
    if (user) {
      alert(`User details:
                    Name: ${user.name}
                    Email: ${user.email}
                    Username: ${user.username}
                    Address: ${user.address}
                    Age: ${user.age}`);
        }
  };

  const handleEdit = (userId) => {
    navigate(`/users/edit/${userId}`);
  };

 

const handleDelete = async (userId) => {
  const user = users.find(u => u.id === userId);
  if (!user) return;

  const confirmDelete = window.confirm(`Ești sigur că vrei să ștergi utilizatorul "${user.name}"?`);
  if (!confirmDelete) return;

  try {
    await deleteUser(userId);
    setUsers(prevUsers => prevUsers.filter(u => u.id !== userId)); 
    alert(`Userul "${user.name}" a fost șters cu succes.`);
  } catch (error) {
    console.error("Eroare la ștergerea utilizatorului:", error);
    alert(`Eroare: ${error.message}`);
  }
};


  return (
    <div className="overflow-x-auto">
      <div className="flex justify-between items-center mb-4">
    <h2 className="text-2xl font-bold text-gray-800">Members</h2>
    <button
        onClick={() => navigate('/users/add')}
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
  Add Member
</button>
  </div>
      <table className="w-full">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Username</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Email</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Address</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Age</th>
            <th className="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">Operation</th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {loading ? (
            <tr>
              <td colSpan="7" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <FaSpinner className="text-gray-400 text-4xl animate-spin" />
                  <div className="text-gray-500 text-lg">Loading users...</div>
                </div>
              </td>
            </tr>
          ) : error ? (
            <tr>
              <td colSpan="7" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <div className="text-red-500 text-4xl">⚠️</div>
                  <div className="text-red-500 text-lg">Error loading users</div>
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
          ) : users.length === 0 ? (
            <tr>
              <td colSpan="7" className="px-6 py-12 text-center">
                <div className="flex flex-col items-center space-y-3">
                  <LuUsers className="text-gray-400 text-4xl" />
                  <div className="text-gray-500 text-lg">No users found</div>
                  <div className="text-gray-400 text-sm">Add your first user to get started</div>
                </div>
              </td>
            </tr>
          ) : (
            users.map((user, index) => (
              <tr key={user.id} className={index % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{user.id}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{user.name}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{user.username}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{user.email}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{user.address}</td>
                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{user.age}</td>
                <td className="px-6 py-4 whitespace-nowrap text-center">
                  <div className="flex justify-center space-x-3">
                    <button
                      onClick={() => handleView(user.id)}
                      className="text-gray-400 hover:text-blue-600 transition-colors"
                      title="View"
                    >
                      <FaEye className="text-lg" />
                    </button>
                    <button
                      onClick={() => handleEdit(user.id)}
                      className="text-gray-400 hover:text-yellow-600 transition-colors"
                      title="Edit"
                    >
                      <FaEdit className="text-lg" />
                    </button>
                    <button
                      onClick={() => handleDelete(user.id)}
                      className="text-gray-400 hover:text-red-600 transition-colors"
                      title="Delete"
                    >
                      <FaTrash className="text-lg" />
                    </button>
                  </div>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
