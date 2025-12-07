const API_BASE = "http://localhost";

export async function getDevices() {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/devices`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 401) throw new Error("Credențiale invalide");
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

export async function getDeviceById(userId) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/devices/${userId}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 404) throw new Error("Device not found");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.json();
  } catch (error) {
    console.error("Error get device by id:", error);
    throw error;
  }
}

export async function deleteDevice(deviceId) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/devices/${deviceId}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 404) throw new Error("Device not found");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.text();
  } catch (error) {
    console.error("Error delete device:", error);
    throw error;
  }
}

export async function updateDevice(deviceId, updatedData) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/devices/${deviceId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(updatedData),
    });

    if (!response.ok) {
      const errorText = await response.text();
      if (response.status === 401)
        throw new Error("Nu ai permisiunea să faci update");
      if (response.status === 404)
        throw new Error(errorText || "Device inexistent");
      throw new Error(errorText || `Eroare server (${response.status})`);
    }

    const text = await response.text();
    return text;
  } catch (error) {
    console.error("Error update device:", error);
    throw error;
  }
}

export async function createDevice(addData) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    console.log("Date trimise la server:", addData);
    console.log("JSON stringified:", JSON.stringify(addData));

    const response = await fetch(`${API_BASE}/devices`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(addData),
    });

    if (!response.ok) {
      if (response.status === 401)
        throw new Error("Nu ai permisiunea să creezi device");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.json();
  } catch (error) {
    console.error("Error create user:", error);
    throw error;
  }
}
