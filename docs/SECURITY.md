# Security

This page adds detail to the Security section of the [README](../README.md): notes on the scan results, and the plan for a production wallet.

## Notes on the scan results

- **Semgrep `exported_activity` on `MainActivity`.** The launcher activity must be exported for the app to start from the launcher. It reads no intent extras, data or deep links, and it is the only exported activity.
- **Partial parsing.** Semgrep could only partly parse `WalletNavHost.kt` (its Kotlin parser stops at `&& !` on line 92) and the POSIX `gradlew` script. The rest of those files was scanned.
- **Merged manifest.** AndroidX adds two entries. `ProfileInstallReceiver` is exported but protected by `android.permission.DUMP`, which only the system and the adb shell hold. `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` is a signature-level permission. Both are standard and cannot be used by other apps.
- **Test credentials.** The documented demo credentials are in the mock data source by design. Unit tests contain dummy passwords as test data.

## Production hardening plan

This challenge has no network, tokens or stored sensitive data, so the controls below are left out on purpose: they would add complexity without protecting anything. I have applied them in production: I hardened apps against the OWASP Mobile Top 10 for government, enterprise and consumer clients, and fixed the findings of client and third-party security audits. For a real wallet, they would come right after a real backend.

| OWASP Mobile Top 10 (2024) | In this challenge | Production plan |
|---|---|---|
| M1 Improper credential usage | No real credentials or secrets in the app. Demo values exist only in the mock. | Short-lived access and refresh tokens from the backend. No API secrets in the APK. |
| M2 Inadequate supply chain security | Minimal, official Jetpack dependencies with versions pinned in a catalog; the Gradle wrapper is checksum-verified. | Dependency vulnerability scanning in CI, and checksum or signature verification of artifacts. |
| M3 Insecure authentication / authorization | Mock login; session in memory only; logout clears it and the back stack. | Server-side auth, biometric re-authentication for sensitive actions, and session timeout or auto-lock. |
| M4 Insufficient input / output validation | Login input is validated in the domain. | Server-side validation as well, and strict parsing of API responses. |
| M5 Insecure communication | No network, so no `INTERNET` permission. | TLS only (cleartext blocked in `network_security_config`), SPKI certificate pinning with backup pins and a rotation plan. |
| M6 Inadequate privacy controls | No personal data stored. No `Log` calls; credentials are never logged (`toString` masked). | Data minimisation, logs stripped from release builds with R8 (`-assumenosideeffects class android.util.Log`), and redaction in analytics and crash reporting. |
| M7 Insufficient binary protections | R8 minification and resource shrinking in release. | Runtime application self-protection (RASP): detection of root, emulators, debuggers, hooking frameworks (e.g. Frida) and installs outside the official store, plus Play Integrity attestation checked on the server. |
| M8 Security misconfiguration | `allowBackup="false"`, exclude-all backup rules, only the launcher exported, merged manifest reviewed. | Release checklist in CI (debuggable off, no test endpoints), plus `filterTouchesWhenObscured` against tapjacking on sensitive actions. |
| M9 Insecure data storage | Nothing stored on disk; the password is never saved, not even in saved instance state. `FLAG_SECURE` on the wallet screens in all builds. | Tokens encrypted with Android Keystore keys. Financial data on the device is a risk (rooted or stolen devices, backups), so it is cached only if the product needs offline access: then Room encrypted with SQLCipher (key in the Keystore), only the minimum data (e.g. the latest statement), wiped on logout, excluded from backup, with a TTL. Otherwise it is always fetched from the server. |
| M10 Insufficient cryptography | No custom cryptography. | Platform crypto only (Keystore-backed AES-GCM). No home-made algorithms or hardcoded keys. |
