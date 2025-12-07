const API_BASE = "http://localhost";

export async function getUsers() {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/users`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 401) throw new Error("Credențiale invalide");
      throw new Error(`Eroare server (${response.status})`);
    }

    const data = await response.json();
    console.log("Users:", data);
    return data;
  } catch (error) {
    console.error("Error get users:", error);
    throw error;
  }
}


export async function getUserById(userId) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/users/${userId}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 404) throw new Error("User not found");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.json();
  } catch (error) {
    console.error("Error get user by id:", error);
    throw error;
  }
}


export async function deleteUser(userId) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/users/${userId}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      if (response.status === 404) throw new Error("User not found");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.text();
  } catch (error) {
    console.error("Error delete user by id:", error);
    throw error;
  }
}

export async function updateUser(userId, updatedData) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/users/${userId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": `Bearer ${token}`,
      },
      body: JSON.stringify(updatedData),
    });

    if (!response.ok) {
      if (response.status === 401) throw new Error("Nu ai permisiunea să faci update");
      if (response.status === 404) throw new Error("User inexistent");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.json();
  } catch (error) {
    console.error("Error update user:", error);
    throw error;
  }
}

export async function createUser(addData) {
  try {
    const token = localStorage.getItem("token");
    if (!token) throw new Error("Nu ești autentificat");

    const response = await fetch(`${API_BASE}/auth/register`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Accept": "application/json",
        "Authorization": `Bearer ${token}`,
      },
      body: JSON.stringify(addData),
    });

    if (!response.ok) {
      if (response.status === 401) throw new Error("Nu ai permisiunea să creezi user");
      throw new Error(`Eroare server (${response.status})`);
    }

    return await response.json();
  } catch (error) {
    console.error("Error create user:", error);
    throw error;
  }
}