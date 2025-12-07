import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getUserById, updateUser } from '../../services/userService';

export default function UpdateUserPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const loadUser = async () => {
      try {
        const data = await getUserById(id);
        setUser(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };
    loadUser();
  }, [id]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setUser(prev => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    try {
      await updateUser(id, user);
      alert('User updated successfully!');
      navigate('/users');
    } catch (err) {
      alert(`Error updating user: ${err.message}`);
    }
  };

  if (loading) return <p className="text-gray-500">Loading user...</p>;
  if (error) return <p className="text-red-500">Error: {error}</p>;

  return (
    <div className="max-w-md mx-auto bg-white shadow-lg rounded-2xl p-6 mt-10">
      <h2 className="text-2xl font-bold mb-4">Edit User</h2>

      <div className="space-y-3">
        <input type="text" name="name" onChange={handleChange} className="w-full border p-2 rounded" placeholder="Name" />
        <input type="text" name="username"  onChange={handleChange} className="w-full border p-2 rounded" placeholder="Username" />
         <input type="password" name="password"  onChange={handleChange} className="w-full border p-2 rounded" placeholder="Password" />
        
      </div>

      <div className="flex justify-end mt-6 space-x-3">
        <button onClick={() => navigate('/users')}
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
          Cancel
        </button>
        <button onClick={handleSave} 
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
          Save
        </button>
      </div>
    </div>
  );
}


