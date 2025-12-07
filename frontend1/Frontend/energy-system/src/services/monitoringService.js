const API_BASE = "http://localhost";

export async function getConsumptions(deviceId, date) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/monitoring/${deviceId}/day?date=${date}`,
        {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
            "Authorization": `Bearer ${token}`,
          },
        }
    );

    if (!response.ok) {
      if (response.status === 401) throw new Error("Credențiale invalide");
      throw new Error(`Eroare server (${response.status})`);
    }

    const data = await response.json();
    console.log("Consumuri:", data);
    return data;
  } catch (error) {
    console.error("Eroare la preluarea consumului:", error);
    throw error;
  }
}
