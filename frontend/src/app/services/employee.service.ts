import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import {
  ApiResponse,
  EmployeeRequest,
  EmployeeResponse,
  EmploymentStatus,
  PageResponse
} from '../models/employee.model';

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/employees';

  getAll(): Observable<EmployeeResponse[]> {
    return this.http.get<ApiResponse<EmployeeResponse[]>>(this.baseUrl)
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<EmployeeResponse> {
    return this.http.get<ApiResponse<EmployeeResponse>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }

  search(lastName: string, page = 0, size = 10): Observable<PageResponse<EmployeeResponse>> {
    const params = new HttpParams()
      .set('lastName', lastName)
      .set('page', page)
      .set('size', size);
    return this.http
      .get<ApiResponse<PageResponse<EmployeeResponse>>>(`${this.baseUrl}/search`, { params })
      .pipe(map(r => r.data));
  }

  create(payload: EmployeeRequest): Observable<EmployeeResponse> {
    return this.http.post<ApiResponse<EmployeeResponse>>(this.baseUrl, payload)
      .pipe(map(r => r.data));
  }

  update(id: number, payload: EmployeeRequest): Observable<EmployeeResponse> {
    return this.http.put<ApiResponse<EmployeeResponse>>(`${this.baseUrl}/${id}`, payload)
      .pipe(map(r => r.data));
  }

  updateStatus(id: number, status: EmploymentStatus): Observable<EmployeeResponse> {
    const params = new HttpParams().set('status', status);
    return this.http
      .patch<ApiResponse<EmployeeResponse>>(`${this.baseUrl}/${id}/status`, null, { params })
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
