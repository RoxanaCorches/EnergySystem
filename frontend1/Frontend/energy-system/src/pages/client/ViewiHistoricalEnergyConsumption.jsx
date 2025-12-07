import BasicDateCalendar from "../../components/client/BasicDateCalendar.jsx";
import { useLocation } from "react-router-dom";

export default function ViewHistoricalEnergyConsumption() {
  const location = useLocation();
  const deviceId = new URLSearchParams(location.search).get("deviceId");

  return (
    <div style={{ padding: "20px" }}>
      <h2 className="text-2xl font-bold text-gray-800">Historical Energy Consumption</h2>
      {!deviceId ? (
        <p style={{ color: "red" }}>No device selected.</p>
      ) : (
        <BasicDateCalendar deviceId={deviceId} />
      )}
    </div>
  );
}
