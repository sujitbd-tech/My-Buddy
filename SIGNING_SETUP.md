# My Buddy release signing setup

## One-time signing key

Keep the release keystore private and make a secure offline backup. Never commit the JKS file or passwords to this repository. Losing this key means Android will reject future in-place updates signed with a different key.

On a trusted computer with Java JDK installed, run:

    keytool -genkeypair -v -keystore my-buddy-release.jks -alias mybuddy -keyalg RSA -keysize 4096 -validity 10000

Choose strong passwords and keep them safe. Back up the keystore securely.

Encode the keystore as one Base64 line in PowerShell:

    [Convert]::ToBase64String([IO.File]::ReadAllBytes('.\my-buddy-release.jks')) | Set-Clipboard

## Add GitHub Actions secrets

Open Settings > Secrets and variables > Actions > New repository secret. Add these four secrets:

- ANDROID_KEYSTORE_BASE64: paste the Base64 value copied above
- ANDROID_KEYSTORE_PASSWORD: keystore password
- ANDROID_KEY_ALIAS: mybuddy
- ANDROID_KEY_PASSWORD: key password

Do not send the keystore, Base64 value, or passwords in chat or commit them to Git.

## Publish a release

After all four secrets are saved, create and push a version tag:

    git tag v1.0.0
    git push origin v1.0.0

GitHub Actions builds a signed APK, publishes it as MyBuddy.apk, and updates update.json on main.

Important: the first installed APK must be this signed release. Debug APKs and APKs signed with another key cannot be upgraded in place. Keep the same keystore for every future release.
