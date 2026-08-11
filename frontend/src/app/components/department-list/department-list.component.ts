import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { DepartmentService } from '../../services/department.service';
import { DepartmentResponse } from '../../models/department.model';

@Component({
  selector: 'app-department-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './department-list.component.html'
})
export class DepartmentListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly departmentService = inject(DepartmentService);

  departments: DepartmentResponse[] = [];
  loading = false;
  submitting = false;
  error: string | null = null;
  successMessage: string | null = null;

  form: FormGroup = this.fb.group({
    name:        ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(500)]]
  });

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.error = null;
    this.departmentService.getAll().subscribe({
      next: (data) => { this.departments = data; this.loading = false; },
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  hasError(control: string, error: string): boolean {
    const c = this.form.get(control);
    return !!(c && c.touched && c.hasError(error));
  }

  onCreate(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting = true;
    this.error = null;
    this.departmentService.create(this.form.value).subscribe({
      next: (d) => {
        this.departments = [...this.departments, d];
        this.form.reset({ name: '', description: '' });
        this.submitting = false;
        this.showSuccess(`Created "${d.name}"`);
      },
      error: (err: Error) => { this.error = err.message; this.submitting = false; }
    });
  }

  onDelete(dept: DepartmentResponse): void {
    if (!confirm(`Delete department "${dept.name}"?`)) return;
    this.departmentService.delete(dept.id).subscribe({
      next: () => {
        this.departments = this.departments.filter(d => d.id !== dept.id);
        this.showSuccess(`Deleted "${dept.name}"`);
      },
      error: (err: Error) => (this.error = err.message)
    });
  }

  private showSuccess(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => (this.successMessage = null), 3000);
  }
}
