# Faculty demonstration

Run `make demo` from the repository root. View the generated demo credentials in the local `.env` file. Use separate browser profiles or sign out before changing roles.

1. Open TalentPortal at http://localhost:5173/talentportal. Sign in as `recruiter` with `DEMO_RECRUITER_PASSWORD`.
2. Request both **CGPA is at least 8.0** and **Exact CGPA** for Mira Rao. Keep **Five times** selected.
3. Open ConsentHub at http://localhost:5173 as `student` with `DEMO_STUDENT_PASSWORD`. Approve the eligibility field alone and choose **Five times**. The UniVault tab shows the linked synthetic record.
4. Return to TalentPortal and select **Check eligibility**. The result is **Eligible**. Select **Request exact CGPA** to observe **Access denied**.
5. Refresh ConsentHub, show both entries in access history, and revoke the permission. Retry **Check eligibility** and observe the denial.
6. Run `make benchmark` to create a separate single-use grant and send 100 simultaneous provider requests. The script expects exactly one disclosure, 99 denials and a denied replay.

For the developer console and administration, sign in at ConsentHub with `developer` or `administrator`. Their passwords are in `DEMO_DEVELOPER_PASSWORD` and `DEMO_ADMIN_PASSWORD`. Register an organisation as the developer, approve it as the administrator, then register an application under it. Custom applications require a matching Keycloak service client, provisioned separately.

Use the [syllabus map](../SYLLABUS_MAP.md) to jump to the Java and React code during the viva.
