const API_BASE = "http://localhost";

export async function assignDevices(idUser, idDevice) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(
      `${API_BASE}/sync/assign/${idUser}/${idDevice}`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
          Authorization: `Bearer ${token}`,
        },
      }
    );

    if (!response.ok) {
      if (response.status === 401) throw new Error("Credențiale invalide");
      throw new Error(`Eroare server (${response.status})`);
    }

    const data = await response.text();
    console.log("Devices:", data);
    return data;
  } catch (error) {
    console.error("Error get devices:", error);
    throw error;
  }
}

export async function getDevicesForUser(idUser) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/sync/assign/user/${idUser}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 401)
        throw new Error("Eroare, device-urile nu pot fi incarcate!");
      throw new Error(`Eroare server (${response.status})`);
    }

    const data = await response.json();
    console.log("Devices:", data);
    return data;
  } catch (error) {
    console.error("Error get devices:", error);
    throw error;
  }
}

export async function getAllUsersDevices() {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/sync/assign/allUsersDevices`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 401)
        throw new Error("Eroare, asignările nu pot fi încărcate!");
      throw new Error(`Eroare server (${response.status})`);
    }

    const data = await response.json();
    console.log("All users devices:", data);
    return data;
  } catch (error) {
    console.error("Error getting all users devices:", error);
    throw error;
  }
}
