-- Fix admin password hash (previous hash was truncated/invalid)
UPDATE users SET password = '$2a$10$x4WdFdElUWITwJnsxq1hmOoJs7yALU4X.GT9hK45kjEoATHeW/Udu'
WHERE username = 'admin';
