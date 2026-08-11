import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import { ApiResponse } from '../models/employee.model';
import { DepartmentRequest, DepartmentResponse } from '../models/department.model';

@Injectable({ providedIn: 'root' })
export class DepartmentService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8081/api/departments';

  getAll(): Observable<DepartmentResponse[]> {
    return this.http.get<ApiResponse<DepartmentResponse[]>>(this.baseUrl)
      .pipe(map(r => r.data));
  }

  create(payload: DepartmentRequest): Observable<DepartmentResponse> {
    return this.http.post<ApiResponse<DepartmentResponse>>(this.baseUrl, payload)
      .pipe(map(r => r.data));
  }

  update(id: number, payload: DepartmentRequest): Observable<DepartmentResponse> {
    return this.http.put<ApiResponse<DepartmentResponse>>(`${this.baseUrl}/${id}`, payload)
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
