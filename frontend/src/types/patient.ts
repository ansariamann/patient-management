export interface Patient {
  id: string;
  name: string;
  email: string;
  address: string;
  dateOfBirth: string;
}

export interface PatientFormData {
  name: string;
  email: string;
  address: string;
  dateOfBirth: string;
  registeredDate?: string;
}

export type ApiError = Record<string, string>;
