import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { forkJoin } from 'rxjs';

import { EmployeeService } from '../../services/employee.service';
import { DepartmentService } from '../../services/department.service';
import { DepartmentResponse } from '../../models/department.model';

@Component({
  selector: 'app-employee-form',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './employee-form.component.html'
})
export class EmployeeFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly employeeService = inject(EmployeeService);
  private readonly departmentService = inject(DepartmentService);

  form!: FormGroup;
  departments: DepartmentResponse[] = [];
  editId: number | null = null;
  loading = false;
  submitting = false;
  error: string | null = null;

  get isEditMode(): boolean { return this.editId !== null; }

  ngOnInit(): void {
    this.buildForm();

    const idParam = this.route.snapshot.paramMap.get('id');
    this.editId = idParam ? Number(idParam) : null;

    this.loading = true;

    // Mirror client validation against backend Bean Validation constraints.
    if (this.isEditMode) {
      forkJoin({
        depts: this.departmentService.getAll(),
        emp:   this.employeeService.getById(this.editId!)
      }).subscribe({
        next: ({ depts, emp }) => {
          this.departments = depts;
          this.form.patchValue({
            firstName:    emp.firstName,
            lastName:     emp.lastName,
            email:        emp.email,
            phone:        emp.phone ?? '',
            hireDate:     emp.hireDate ?? '',
            salary:       emp.salary,
            status:       emp.status,
            departmentId: emp.departmentId ?? null
          });
          this.loading = false;
        },
        error: (err: Error) => {
          this.error = err.message;
          this.loading = false;
        }
      });
    } else {
      this.departmentService.getAll().subscribe({
        next: (depts) => { this.departments = depts; this.loading = false; },
        error: (err: Error) => { this.error = err.message; this.loading = false; }
      });
    }
  }

  private buildForm(): void {
    this.form = this.fb.group({
      firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      lastName:  ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      email:     ['', [Validators.required, Validators.email]],
      phone:     ['', [Validators.pattern(/^\+?[0-9]{10,15}$/)]],
      hireDate:  [''],
      salary:    [null, [Validators.required, Validators.min(0.01)]],
      status:    ['ACTIVE', [Validators.required]],
      departmentId: [null]
    });
  }

  // helper for the template
  hasError(control: string, error: string): boolean {
    const c = this.form.get(control);
    return !!(c && c.touched && c.hasError(error));
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.error = null;

    const payload = {
      ...this.form.value,
      hireDate: this.form.value.hireDate || null,
      phone:    this.form.value.phone    || null,
      departmentId: this.form.value.departmentId || null
    };

    const request$ = this.isEditMode
      ? this.employeeService.update(this.editId!, payload)
      : this.employeeService.create(payload);

    request$.subscribe({
      next: () => this.router.navigate(['/employees']),
      error: (err: Error) => {
        this.error = err.message;
        this.submitting = false;
      }
    });
  }
}
