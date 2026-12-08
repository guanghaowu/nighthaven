# Security & Privacy Policy · 栖夜 (NightHaven)

NightHaven is built on **verifiable, OS-enforced privacy**:

1. **Zero Network Access (Physical Air-Gap)**:
   `AndroidManifest.xml` deliberately omits `android.permission.INTERNET` and `ACCESS_NETWORK_STATE`. Android enforces at the kernel/sandbox level that the app cannot transmit any data off-device.
2. **Minimal Accessibility Scope**:
   `accessibility_service_config.xml` explicitly sets `android:canRetrieveWindowContent="false"`. The service only observes foreground package-name switches (`typeWindowStateChanged`) and cannot read screen text, messages, or passwords.
3. **100% Local Data Sovereignty**:
   All state is stored locally in private app storage with one-tap user-initiated JSON export/restore.

## Reporting a Vulnerability
If you discover a security or privacy issue, please open a GitHub Security Advisory or contact the repository maintainer directly.
