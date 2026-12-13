# OffsetTester

OffsetTester is a legacy Android Java + Android NDK sample project for inspecting and experimenting with native-library offsets in software you own or are explicitly authorized to test.

> **Use responsibly:** Native hooks and memory patches can crash a process, corrupt data, or violate an application's terms. Use only on your own test builds/devices or with the owner's written permission. This project is not a tool for bypassing subscriptions, licensing, anti-cheat, or other access controls.

## Project layout

- `app/src/main/java/uk/lgl/` — Android launcher activity and floating-menu Java code.
- `app/src/main/jni/Main.cpp` — JNI entry point and native feature-menu wiring.
- `app/src/main/jni/KittyMemory/` — native memory utility sources.
- `app/src/main/jni/And64InlineHook/` and `Substrate/` — native support code.
- `app/src/main/res/` — Android resources.

The native target-library name is currently configured in `Main.cpp`; the produced shared-library module name is configured in `Android.mk` and loaded by `MainActivity.java`. Keep the module name and `System.loadLibrary()` value in sync.

## Existing build configuration

This repository uses an older Android toolchain:

- Android Gradle Plugin: **7.1.0**
- Gradle wrapper: **7.2**
- Compile SDK: **28**
- Minimum SDK: **19**
- Target SDK: **23**
- NDK: **21.0.6113669**
- Native ABIs configured: **armeabi-v7a**, **arm64-v8a**, and **x86**

Use a compatible JDK/Android SDK installation and install the configured NDK version in Android SDK Manager. Newer Android Gradle Plugin/Gradle/JDK combinations may require coordinated upgrades; do not upgrade only one component.

## Build

From the repository root in an environment with Android SDK and NDK configured:

```bash
./gradlew :app:assembleDebug
```

The debug APK is normally written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat :app:assembleDebug`.

For a clean rebuild:

```bash
./gradlew clean :app:assembleDebug
```

## Android permissions and service

The app requests the special `SYSTEM_ALERT_WINDOW` permission for its floating interface. Android requires the user to grant overlay access in system settings. The floating-menu service is kept private to this application; do not expose it to other apps unless you have a documented, permission-checked IPC design.

## Important limitations

- This is a legacy sample, not a maintained general-purpose ELF analyzer or debugger.
- Offset values are build-, ABI-, and version-specific. An offset from one binary must not be assumed valid for another.
- The configured target library defaults to `libil2cpp.so`; change it only for an authorized test target.
- The repository does not currently provide automated native unit tests or a verified release pipeline.
- A successful Gradle build does not prove that runtime hooks are correct or safe. Test with disposable sample applications and preserve unmodified backups.

## Safe development checklist

1. Work against a test APK/library you own or are authorized to assess.
2. Record the target package, version, ABI, library build identity, and offset source.
3. Validate offsets against the exact binary before testing.
4. Keep patch experiments reversible and retain original bytes.
5. Check Logcat and native tombstones after crashes.
6. Never ship debug signing keys or enable unnecessary exported components in a release build.

## License

See [LICENSE](LICENSE) for the repository's license terms. Third-party components may retain their own licenses; review their notices before redistribution.
