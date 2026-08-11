-- ===========================================
-- Seed data (loaded after Hibernate creates the schema)
-- ===========================================

INSERT INTO departments (name, description) VALUES
  ('Engineering', 'Builds and maintains products'),
  ('Sales',       'Drives revenue and customer relationships'),
  ('HR',          'People operations and culture'),
  ('Marketing',   'Brand, content and demand generation');

INSERT INTO employees (first_name, last_name, email, phone, hire_date, salary, status, department_id, created_at, updated_at) VALUES
  ('Alice',  'Anderson', 'alice@example.com',  '+15551001001', '2022-04-15', 95000.00, 'ACTIVE',    1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Bob',    'Brown',    'bob@example.com',    '+15551001002', '2021-08-20', 88000.00, 'ACTIVE',    1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Carol',  'Chen',     'carol@example.com',  '+15551001003', '2023-01-10', 72000.00, 'ON_LEAVE',  2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('David',  'Davies',   'david@example.com',  '+15551001004', '2020-11-05', 65000.00, 'ACTIVE',    3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Eve',    'Evans',    'eve@example.com',    '+15551001005', '2024-03-01', 81000.00, 'ACTIVE',    4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
