import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getDeviceById, updateDevice } from '../../services/deviceService';

export default function UpdateDevicePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [device, setDevice] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const loadDevice = async () => {
      try {
        const data = await getDeviceById(id);
        setDevice(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };
    loadDevice();
  }, [id]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setDevice(prev => ({ ...prev, [name]: value }));
  };

  const handleSave = async () => {
    try {
      await updateDevice(id, device);
      alert('Device updated successfully!');
      navigate('/devices');
    } catch (err) {
      alert(`Error updating device: ${err.message}`);
    }
  };

  if (loading) return <p className="text-gray-500">Loading user...</p>;
  if (error) return <p className="text-red-500">Error: {error}</p>;

  return (
    <div className="max-w-md mx-auto bg-white shadow-lg rounded-2xl p-6 mt-10">
      <h2 className="text-2xl font-bold mb-4">Edit Device</h2>

      <div className="space-y-3">
        <input type="text" name="name" onChange={handleChange} className="w-full border p-2 rounded" placeholder="Name" />
        <input type="text" name="maxConsumption"  onChange={handleChange} className="w-full border p-2 rounded" placeholder="MaxConsumption" />
         <input type="text" name="description"  onChange={handleChange} className="w-full border p-2 rounded" placeholder="Description" />
        
      </div>

      <div className="flex justify-end mt-6 space-x-3">
        <button onClick={() => navigate('/devices')}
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


