import type { ApiError, Patient, PatientFormData } from "@/types/patient";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "/api";

async function parseError(response: Response): Promise<string> {
  try {
    const data = (await response.json()) as ApiError;
    if (data.message) {
      return data.message;
    }

    return Object.values(data).join(", ");
  } catch {
    return `Request failed with status ${response.status}`;
  }
}

export async function getPatients(): Promise<Patient[]> {
  const response = await fetch(`${API_BASE}/patients`);

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json();
}

export async function createPatient(data: PatientFormData): Promise<Patient> {
  const response = await fetch(`${API_BASE}/patients`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json();
}

export async function updatePatient(
  id: string,
  data: PatientFormData
): Promise<Patient> {
  const response = await fetch(`${API_BASE}/patients/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name: data.name,
      email: data.email,
      address: data.address,
      dateOfBirth: data.dateOfBirth,
    }),
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json();
}

export async function deletePatient(id: string): Promise<void> {
  const response = await fetch(`${API_BASE}/patients/${id}`, {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }
}
