import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createDevice } from '../../services/deviceService';

export default function AddDevicePage() {
  const navigate = useNavigate();

  const [device, setDevice] = useState({
    name: '',
    maxConsumption: '',
    description: ''
   
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setDevice(prev => ({ ...prev, [name]: value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const { name, maxConsumption, description } = device;
    if (!name || !maxConsumption || !description) {
      setError('Complete all fields!');
      setLoading(false);
      return;
    }

    const maxConsumptionNum = parseFloat(maxConsumption);
    if (isNaN(maxConsumptionNum) || maxConsumptionNum <= 0) {
      setError('Max Consumption must be a valid positive number!');
      setLoading(false);
      return;
    }

    const deviceData = {
      name,
      maxConsumption: maxConsumptionNum,
      description
    };
    
    //console.log("Date device înainte de trimitere:", deviceData);
    //console.log("Tip maxConsumption:", typeof maxConsumptionNum, maxConsumptionNum);
    //console.log("Valoare originală (string):", maxConsumption);

    try {
      await createDevice(deviceData); 
      alert('Device created successfully!');
      navigate('/devices');
    } catch (err) {
      setError(`Error creating device: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto bg-white shadow-lg rounded-2xl p-6 mt-10">
      <h2 className="text-2xl font-bold text-gray-800 mb-4">Add New Device</h2>

      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded-xl mb-4">
          {error}
        </div>
      )}

      <form onSubmit={handleSave} className="space-y-6">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-gray-700 mb-1 font-medium">Name</label>
            <input
              type="text"
              name="name"
              value={device.name}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition"
              required
              disabled={loading}
            />
          </div>

          <div>
            <label className="block text-gray-700 mb-1 font-medium">Max Consumption</label>
            <input
              type="number"
              name="maxConsumption"
              value={device.maxConsumption}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition"
              required
              disabled={loading}
            />
          </div>

          <div>
            <label className="block text-gray-700 mb-1 font-medium">Description</label>
            <input
              type="text"
              name="description"
              value={device.description}
              onChange={handleChange}
              className="w-full px-4 py-3 border border-gray-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition"
              required
              disabled={loading}
            />
          </div>

        </div>

        <div className="flex justify-end space-x-3">
          <button
            type="button"
            onClick={() => navigate('/devices')}
            className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
            disabled={loading}
          >
            Cancel
          </button>
          <button
            type="submit"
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
            disabled={loading}
          >
            {loading ? 'Loading...' : 'Save'}
          </button>
        </div>
      </form>
    </div>
  );
}
