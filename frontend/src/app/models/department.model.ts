export interface DepartmentRequest {
  name: string;
  description?: string;
}

export interface DepartmentResponse {
  id: number;
  name: string;
  description?: string;
  employeeCount: number;
}
