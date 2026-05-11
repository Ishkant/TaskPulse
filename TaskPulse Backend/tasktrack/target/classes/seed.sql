-- This file is for reference only. Run manually after the app starts and creates tables.
-- Passwords are BCrypt of "password"

INSERT IGNORE INTO users (id, name, email, password, role, created_at) VALUES
(1, 'Admin User', 'admin@demo.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36eQzMQq2WMiKqFPNPGQX2m', 'ADMIN', NOW()),
(2, 'John Developer', 'john@demo.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36eQzMQq2WMiKqFPNPGQX2m', 'EMPLOYEE', NOW()),
(3, 'Sarah Designer', 'sarah@demo.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36eQzMQq2WMiKqFPNPGQX2m', 'EMPLOYEE', NOW()),
(4, 'Mike Tester', 'mike@demo.com', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36eQzMQq2WMiKqFPNPGQX2m', 'EMPLOYEE', NOW());

INSERT IGNORE INTO projects (id, name, description, created_at) VALUES
(1, 'Website Redesign', 'Complete redesign of company website', '2025-01-15'),
(2, 'Mobile App', 'Build cross-platform mobile application', '2025-02-01'),
(3, 'API Integration', 'Third-party API integration project', '2025-03-10');

INSERT IGNORE INTO tasks (id, title, description, status, priority, project_id, assigned_user_id, created_at, due_date) VALUES
(1, 'Design homepage mockup', 'Create Figma mockup for the new homepage', 'DONE', 'HIGH', 1, 3, '2025-01-20', '2025-02-15'),
(2, 'Implement user auth', 'Build login and registration flow', 'IN_PROGRESS', 'HIGH', 1, 2, '2025-01-25', '2025-03-01'),
(3, 'Setup CI/CD pipeline', 'Configure automated deployment', 'TODO', 'MEDIUM', 2, 2, '2025-02-05', '2025-03-15'),
(4, 'Write API documentation', 'Document all REST endpoints', 'TODO', 'LOW', 3, NULL, '2025-03-12', '2025-04-01'),
(5, 'Unit tests for auth module', 'Write comprehensive tests', 'IN_PROGRESS', 'MEDIUM', 1, 4, '2025-02-10', '2025-03-20'),
(6, 'Database schema design', 'Design the database for mobile app', 'DONE', 'HIGH', 2, 2, '2025-02-03', '2025-02-20'),
(7, 'Payment gateway integration', 'Integrate Stripe payment processing', 'TODO', 'HIGH', 3, 3, '2025-03-15', '2025-04-10'),
(8, 'Performance optimization', 'Optimize page load times', 'IN_PROGRESS', 'MEDIUM', 1, 4, '2025-03-01', '2025-04-05');

INSERT IGNORE INTO time_entries (id, task_id, user_id, start_time, end_time, duration) VALUES
(1, 1, 3, '2025-02-10 09:00:00', '2025-02-10 12:30:00', 210),
(2, 2, 2, '2025-02-15 10:00:00', '2025-02-15 14:00:00', 240),
(3, 2, 2, '2025-02-16 09:00:00', NULL, NULL),
(4, 5, 4, '2025-02-20 08:00:00', '2025-02-20 11:00:00', 180),
(5, 6, 2, '2025-02-05 09:00:00', '2025-02-05 17:00:00', 480),
(6, 8, 4, '2025-03-02 10:00:00', '2025-03-02 15:00:00', 300);
