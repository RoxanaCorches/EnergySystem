import { useState } from "react";
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import { DateCalendar } from '@mui/x-date-pickers/DateCalendar';
import { getConsumptions } from "../../services/monitoringService.js";
import dayjs from "dayjs";

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer
} from "recharts";

import { useWebSocket } from "../../components/client/WebSocketContext.jsx";

export default function BasicDateCalendar({ deviceId }) {
  const [selectedDate, setSelectedDate] = useState(dayjs());
  const [consumptions, setConsumptions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const { alerts } = useWebSocket();

  const alertsForSelectedDay = alerts.filter(alert =>
    dayjs(alert.timestamp).format("YYYY-MM-DD") === selectedDate.format("YYYY-MM-DD")
  );

  const handleDateChange = async (date) => {
    setSelectedDate(date);
    setLoading(true);
    setError(null);

    try {
      const data = await getConsumptions(deviceId, date.format("YYYY-MM-DD"));
      setConsumptions(data);
    } catch (err) {
      setError(err.message);
      setConsumptions([]);
    } finally {
      setLoading(false);
    }
  };

  const chartData = consumptions
    .map(c => ({
      hour: dayjs(c.hourStart).format("HH:mm"),
      kWh: Number(c.total)
    }))
    .sort((a, b) => a.hour.localeCompare(b.hour));

  return (
    <LocalizationProvider dateAdapter={AdapterDayjs}>
      
      {/* 🔥 ALERTE CU SCROLL + TEMA GRI */}
      {alertsForSelectedDay.length > 0 && (
        <div
          style={{
            marginBottom: "25px",
            maxHeight: "180px",
            overflowY: "auto",
            paddingRight: "8px",
            display: "flex",
            flexDirection: "column",
            gap: "12px",
          }}
        >
          {alertsForSelectedDay.map(alert => (
            <div
              key={alert.id}
              style={{
                padding: "16px 18px",
                background: "#e6e6e6",          
                border: "1px solid #bfbfbf",    
                borderLeft: "6px solid #3a3a3a", 
                borderRadius: "8px",
                color: "#1f2937",                
                boxShadow: "0 4px 8px rgba(0,0,0,0.08)",
                animation: "fadeIn 0.4s ease-out",
                fontSize: "0.95rem",
              }}
            >
              <div style={{ fontWeight: "bold", marginBottom: "4px", color: "#073b6e" }}>
                ⚠️ Consum depășit!
              </div>

              <div><b>Device:</b> {alert.deviceId}</div>
              <div><b>Consum curent:</b> {alert.currentValue} kWh</div>
              <div><b>Limită:</b> {alert.limit} kWh</div>
            </div>
          ))}
        </div>
      )}

      <DateCalendar
        value={selectedDate}
        onChange={(newDate) => handleDateChange(newDate)}
      />

      {loading && <p>Se încarcă consumurile...</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}

      {/* 🔥 GRAFIC CU BARE ALBASTRE */}
      {!loading && !error && chartData.length > 0 && (
        <div style={{ width: "100%", height: 400, marginTop: 20 }}>
          <h3 style={{ color: "#073b6e" }}>
            Consum pe ore pentru {selectedDate.format("YYYY-MM-DD")}
          </h3>

          <ResponsiveContainer width="100%" height="100%">
            <BarChart
              data={chartData}
              margin={{ top: 20, right: 30, left: 20, bottom: 20 }}
            >
              <CartesianGrid stroke="#d0d0d0" strokeDasharray="3 3" />
              <XAxis dataKey="hour" stroke="#3a3a3a" />
              <YAxis
                stroke="#3a3a3a"
                label={{
                  value: "kWh",
                  angle: -90,
                  position: "insideLeft",
                  fill: "#3a3a3a"
                }}
              />
              <Tooltip />
              <Legend />

              {/* BARE ALBASTRE MODERNE */}
              <Bar dataKey="kWh" fill="#073b6e" barSize={35} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}

      {!loading && !error && chartData.length === 0 && (
        <p>Nu există date pentru această zi.</p>
      )}

    </LocalizationProvider>
  );
}
