# Provider authorization benchmark

Measured on 6 December 2026 using a Fedora development machine with a 12-thread Intel Core i5-1235U, Docker Engine 29.10.0, Java 21 in the containers, and MongoDB 7.0. All services, the database and the load driver shared the machine. Run `make benchmark` after starting the stack and installing the Playwright Chromium browser.

The test creates a fresh single-use grant with real student and recruiter sign-ins. It sends 100 simultaneous requests with distinct request IDs to UniVault using an authenticated TalentPortal client. The measurement includes HTTP, provider enforcement, the ConsentHub transaction and database work. It excludes the time to create the grant and acquire the consumer token. Replay is checked separately.

| Measure | Observed |
| --- | ---: |
| Total requests | 100 |
| Successful disclosures | 1 |
| Denials | 99 |
| Total elapsed | 1,483 ms |
| Median request latency | 1,230 ms |
| 95th percentile latency | 1,409 ms |
| Completed requests per second | 67 |
| Replay of the successful request | Denied |

This is one local burst of requests against one grant. It tests the single-use invariant and gives an initial latency measurement. It does not estimate sustained throughput, latency on another deployment, or database growth.
