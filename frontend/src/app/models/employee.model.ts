export type EmploymentStatus = 'ACTIVE' | 'ON_LEAVE' | 'TERMINATED';

/** Matches backend EmployeeRequestDTO */
export interface EmployeeRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  hireDate?: string;          // ISO date string (yyyy-MM-dd)
  salary: number;
  status: EmploymentStatus;
  departmentId?: number | null;
}

/** Matches backend EmployeeResponseDTO */
export interface EmployeeResponse {
  id: number;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone?: string;
  hireDate?: string;
  salary: number;
  status: EmploymentStatus;
  departmentId?: number;
  departmentName?: string;
  createdAt: string;
  updatedAt: string;
}

/** Matches backend ApiResponse<T> envelope */
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

/** Matches Spring Data Page<T> JSON shape */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;       // current page index
  size: number;
}
