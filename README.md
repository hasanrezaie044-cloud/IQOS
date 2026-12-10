# IQOS ILUMA i PRIME Controller

Offline Android app built with Kotlin to communicate with IQOS ILUMA i PRIME via Bluetooth Low Energy (BLE).

## GitHub Actions Build
This repository includes `.github/workflows/build.yml` which runs protocol unit tests and builds debug and release APKs on pushes and pull requests using JDK 17 and Gradle 8.11.1.

## v5.3.0
- رابط Compose با رنگ‌بندی گرافیتی/نیلی و انیمیشن‌های نرم‌تر به‌روز شد؛ حرکت‌ها از تنظیمات قابل خاموش‌کردن هستند.
- صفحه‌ها و شمارنده‌های عیب‌یابی از رابط عادی حذف شدند؛ اطلاعات کاربردی دستگاه و تاریخچه مصرف باقی مانده‌اند.
- نسخه برنامه: `versionCode 14` / `versionName 5.3.0`.
- جزئیات در `CHANGES_V5_3_0.md`.
- تست‌ها و بیلد: `gradle testDebugUnitTest`, `gradle assembleDebug`, `gradle assembleRelease`
