# APD ALPHA 9.1 — source integration

Windows, PowerShell, configured Java and Gradle dependencies:

```powershell
.\TEST.ps1
.\RUN.ps1 -Dev -Clean
.\BUILD.ps1 -Dev -Clean
.\BUILD.ps1 -Clean
```

The default build is RELEASE. Developer implementation is compiled only with `-PapdDev=true`. The archive is the complete source folder, not an executable or a verified release binary. It intentionally excludes old build caches and outputs. Back up saves before testing. See `ALPHA9_1_TEST_REPORT.md`, `CHANGELOG_FORK.md`, `docs/api/README.md` and `docs/specs/`.
