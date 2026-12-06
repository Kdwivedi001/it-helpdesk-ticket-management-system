# Acceptance checklist

Run `mvn verify` for the supplied unit tests, then start the Docker stack and complete these integration checks.

| Scenario | Expected result |
|---|---|
| Valid employee login | Employee dashboard |
| Invalid credentials | Generic error, no authenticated session |
| Employee creates ticket | OPEN ticket appears in own dashboard |
| Admin signs in | All tickets visible |
| Admin assigns ticket and updates priority/status | Changes persisted and visible to employee |
| Employee requests `/app/report` | HTTP 403 |
| Employee submits `/app/update` with valid session token | HTTP 403 |
| Missing or incorrect CSRF token | HTTP 403 |
| HTML markup in subject or description | Displayed as text, not executed |
| Excel export | Workbook opens with Tickets and Summary sheets |
| Logout | Session invalidated |
| Restart containers | Existing database records remain |

For ownership isolation, provision an additional employee in a test database and verify neither employee can see the other's tickets. The included bootstrap creates one employee and one admin by default. These are planned acceptance checks, not recorded passing results.
