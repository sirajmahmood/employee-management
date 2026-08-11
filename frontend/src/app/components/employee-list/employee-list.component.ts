import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { EmployeeService } from '../../services/employee.service';
import { EmployeeResponse, EmploymentStatus } from '../../models/employee.model';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './employee-list.component.html'
})
export class EmployeeListComponent implements OnInit {
  private readonly employeeService = inject(EmployeeService);

  employees: EmployeeResponse[] = [];
  loading = false;
  error: string | null = null;
  successMessage: string | null = null;

  // status filter (client-side)
  statusFilter: '' | EmploymentStatus = '';

  ngOnInit(): void {
    this.loadEmployees();
  }

  loadEmployees(): void {
    this.loading = true;
    this.error = null;
    this.employeeService.getAll().subscribe({
      next: (data) => {
        this.employees = data;
        this.loading = false;
      },
      error: (err: Error) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  get filteredEmployees(): EmployeeResponse[] {
    if (!this.statusFilter) return this.employees;
    return this.employees.filter(e => e.status === this.statusFilter);
  }

  deleteEmployee(emp: EmployeeResponse): void {
    if (!confirm(`Delete ${emp.fullName}?`)) return;
    this.employeeService.delete(emp.id).subscribe({
      next: () => {
        this.employees = this.employees.filter(e => e.id !== emp.id);
        this.showSuccess(`${emp.fullName} deleted`);
      },
      error: (err: Error) => (this.error = err.message)
    });
  }

  toggleStatus(emp: EmployeeResponse): void {
    const next: EmploymentStatus =
      emp.status === 'ACTIVE' ? 'ON_LEAVE' :
      emp.status === 'ON_LEAVE' ? 'TERMINATED' : 'ACTIVE';
    this.employeeService.updateStatus(emp.id, next).subscribe({
      next: (updated) => {
        const idx = this.employees.findIndex(e => e.id === emp.id);
        if (idx >= 0) this.employees[idx] = updated;
        this.showSuccess(`Status changed to ${next}`);
      },
      error: (err: Error) => (this.error = err.message)
    });
  }

  private showSuccess(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => (this.successMessage = null), 3000);
  }
}
