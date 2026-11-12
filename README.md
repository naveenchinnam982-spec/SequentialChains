# Sequential Chains Lab

![App Screenshot Placeholder](https://via.placeholder.com/400x200?text=Sequential+Chains+Lab)

An Android application that demonstrates a 5-step sequential text transformation chain. Input text is processed asynchronously, displaying UI updates at every stage and yielding structured JSON output.

## Features
- **5-Step Chain Pipeline**: Clean → Tokenize → Enrich → Summarize → Structure.
- **Dynamic UI**: Live updates reflecting PENDING, RUNNING, DONE, or ERROR statuses.
- **Structured JSON Output**: Displays the final output prettified, with a simple button to copy the result.
- **Fully Responsive**: Adapts natively to both Light and Dark mode variations.

## Prerequisites
- Android Studio (Hedgehog or newer recommended)
- Java Development Kit (JDK) 17
- Android SDK 34 (Target SDK)

## Building from Android Studio

### Debug APK
1. Open the project in Android Studio.
2. Select **Build** > **Build Bundle(s)/APK(s)** > **Build APK(s)**.
3. Wait for the "APK(s) generated successfully" notification and click **locate**.
4. The APK will be available in `app/build/outputs/apk/debug/app-debug.apk`.

### Release APK
1. Go to **Build** > **Generate Signed Bundle / APK...**
2. Choose **APK** and click Next.
3. Use the `release-keystore.jks` in the root of the project with:
   - Alias: `sequentialchains`
   - Passwords: `ChainLab@123`
4. Select the `release` build variant and hit **Finish**.

## Building via Command Line (CLI)

Ensure you are at the project root directory.

- **To build Debug APK:**
  ```bash
  # Mac/Linux
  ./gradlew assembleDebug
  
  # Windows
  gradlew.bat assembleDebug
  ```

- **To build Release APK:**
  *(Requires `keystore.properties` setup)*
  ```bash
  # Mac/Linux
  ./gradlew assembleRelease
  
  # Windows
  gradlew.bat assembleRelease
  ```

- **To build BOTH and output to a shared root directory:**
  ```bash
  # Mac/Linux
  ./gradlew copyApks
  
  # Windows
  gradlew.bat copyApks
  ```
  *(APKs will be generated and copied to `apk_output/debug` and `apk_output/release`)*

- **To clean the build directory:**
  ```bash
  # Mac/Linux
  ./gradlew clean
  
  # Windows
  gradlew.bat clean
  ```

## Setting up Release Signing (Self-Signed)
If you want to manually create your own self-signed keystore to use with command line builds:

1. Open your terminal at the project root directory and generate a keystore:
   ```bash
   keytool -genkeypair -v \
     -keystore release-keystore.jks \
     -alias sequentialchains \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -storepass ChainLab@123 -keypass ChainLab@123 \
     -dname "CN=Sequential Chains Lab, OU=Dev, O=Example, L=City, S=State, C=IN"
   ```
2. Create a `keystore.properties` file in the project root:
   ```properties
   storeFile=../release-keystore.jks
   storePassword=ChainLab@123
   keyAlias=sequentialchains
   keyPassword=ChainLab@123
   ```
   *(This keystore is configured to be automatically read by the `build.gradle.kts` for Release builds)*

## CI/CD - GitHub Actions
The project includes a ready-to-use GitHub Actions workflow (`.github/workflows/build-apk.yml`) to automatically compile and export your APK files when you push to the `main` branch.

To enable the release signing on CI, you will need to add the following Secrets to your GitHub repository:
- `KEYSTORE_BASE64`: A Base64 encoded string of your `release-keystore.jks` file.
- `KEYSTORE_PASSWORD`: Keystore password (e.g., `ChainLab@123`)
- `KEY_ALIAS`: Keystore alias (e.g., `sequentialchains`)
- `KEY_PASSWORD`: Key password (e.g., `ChainLab@123`)

## Installing on Device
### Command Line
If your device is connected via ADB:
```bash
./gradlew installDebug
```

### Manual Installation
1. Move the generated `app-debug.apk` or `app-release.apk` to your phone via USB, email, or Google Drive.
2. Locate the file on your device using a File Manager.
3. Tap on it and follow the prompts. Make sure **"Install unknown apps"** is enabled in your Android settings.

---
*License: MIT*