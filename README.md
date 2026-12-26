# شطرنج‌آموز ♟️

اپلیکیشن اندروید آموزش شطرنج به زبان فارسی. بازی با حریف هوشمند در ۵ سطح، امتیازدهی به حرکات، هشدار حرکت از دست رفته، معماهای تاکتیکی و درس‌های تعاملی.

## امکانات

- **بازی با حریف هوشمند**: موتور شطرنج داخلی با ۵ سطح دشواری (مبتدی تا استاد)
- **۵ سطح دشواری**: از ۶۵۰ تا ۲۰۵۰ امتیاز الو
- **امتیازدهی هوشمند**: پاداش برای حرکات خوب و کسر امتیاز برای اشتباهات
- **هشدار حرکت از دست رفته**: اعلان فوری وقتی حرکت بهتری وجود دارد
- **۱۰۰ معمای تاکتیکی**: در سه سطح آسان، متوسط و سخت
- **مدرسه مهره‌ها**: آموزش تعاملی حرکت هر مهره، کیش، مات، قلعه و آن‌پاسان
- **راهنمای استراتژی و مفاهیم ویژه**: محتوای آموزشی ساختاریافته
- **سیستم امتیاز و پیشرفت**: XP، سطح، نشان و زنجیره روزانه
- **آمار و تاریخچه بازی‌ها**: ذخیره‌سازی محلی با Room
- **رابط کاربری فارسی و راست‌به‌چپ**: ساخته‌شده با Jetpack Compose و Material 3

## تکنولوژی‌ها

| بخش | تکنولوژی |
| --- | --- |
| زبان | Kotlin |
| رابط کاربری | Jetpack Compose + Material 3 |
| معماری | MVVM (ViewModel + State) |
| پایگاه داده | Room |
| موتور شطرنج | پیاده‌سازی داخلی بهینه‌شده با جستجوی آلفا-بتا |
| صدا | MediaPlayer / SoundPool |
| تست | JUnit، Robolectric، Compose UI Test |
| ابزار ساخت | Gradle 9.3.1 + AGP 9.1.1 |

## ساختار پروژه

```
app/src/main/java/com/example/
├── MainActivity.kt          # نقطه ورود برنامه و ناوبری
├── audio/                   # پخش صدای حرکات و اعلان‌ها
├── chess/                   # موتور شطرنج، درس‌ها، معماها و راهنماها
├── data/                    # پایگاه داده Room و مخزن داده
├── gamification/            # امتیاز، سطح و نشان‌ها
└── ui/
    ├── ChessViewModel.kt    # مدیریت وضعیت بازی
    ├── components/          # صفحه شطرنج، مهره‌ها و بخش‌های مشترک
    ├── screens/             # صفحه‌های اصلی برنامه
    └── theme/               # رنگ‌ها و تایپوگرافی
```

## پیش‌نیازها

- Android Studio (نسخه جدید) یا فقط Android SDK + JDK 17 یا بالاتر
- Android SDK Platform 37 (با نصب Android Studio خودکار دانلود می‌شود)

## اجرای پروژه روی سیستم

1. مخزن را کلون کنید:

   ```bash
   git clone <repository-url>
   cd Shatranj_Amooz
   ```

2. فایل کی‌استور دیباگ را بسازید (در ریشه پروژه):

   ```bash
   keytool -genkeypair -v -keystore debug.keystore \
     -storepass android -alias androiddebugkey -keypass android \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -dname "CN=Android Debug,O=Android,C=US"
   ```

   یا فایل `debug.keystore` را از مسیر `~/.android/debug.keystore` کپی کنید.

3. پروژه را در Android Studio باز کنید و دکمه Run را بزنید، یا از خط فرمان بیلد کنید.

## بیلد از خط فرمان

```bash
# ویندوز
./gradlew assembleDebug

# لینوکس / مک
./gradlew assembleDebug
```

فایل APK در مسیر زیر ساخته می‌شود:

```
app/build/outputs/apk/debug/app-debug.apk
```

## اجرای تست‌ها

```bash
./gradlew testDebugUnitTest
```

تست‌ها شامل بررسی قانون‌های موتور شطرنج، درستی جواب همه معماها، منطق بازی و تست رابط کاربری با Robolectric هستند.

## نصب روی دستگاه اندروید

دستگاه را با کابل وصل کنید و حالت USB Debugging را روشن کنید. سپس:

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-universal-debug.apk
```

بیلد برای هر معماری CPU یک APK جدا می‌سازد (arm64-v8a، armeabi-v7a، x86، x86_64) و یک APK یونیورسال هم می‌سازد که روی همه دستگاه‌ها نصب می‌شود. اگر حجم کمتر می‌خواهید، APK معماری دستگاه خود را نصب کنید. برای دیدن معماری دستگاه:

```bash
adb shell getprop ro.product.cpu.abi
```

## یکپارچه‌سازی و انتشار (CI/CD)

فایل [.github/workflows/android.yml](.github/workflows/android.yml) به‌صورت خودکار کارهای زیر را انجام می‌دهد:

- در هر Push روی شاخه‌های `main` و `master`، هر Pull Request و اجرای دستی:
  - اجرای تست‌های واحد
  - ساخت APK نسخه debug برای چهار معماری arm64-v8a، armeabi-v7a، x86، x86_64 و یک APK یونیورسال
  - بارگذاری APKها در بخش Artifacts گیت‌هاب با نام `shatranj-amuz-debug`
- در هر Push روی تگ نسخه (مثل `v1.0.0`):
  - ساخت APKهای نسخه release و امضاشده برای همان چهار معماری و یک APK یونیورسال
  - ساخت یک GitHub Release و قرار دادن همه APKها در آن

### تنظیم امضای نسخه release

برای ساخت نسخه release، این Secretها را در `Settings → Secrets and variables → Actions` مخزن گیت‌هاب اضافه کنید:

| نام Secret | مقدار |
| --- | --- |
| `KEYSTORE_BASE64` | محتوای Base64 فایل `my-upload-key.jks` |
| `STORE_PASSWORD` | رمز کی‌استور |
| `KEY_PASSWORD` | رمز کلید `upload` |

برای ساخت مقدار Base64 کی‌استور:

```bash
# لینوکس / مک
base64 -w 0 my-upload-key.jks

# ویندوز (Git Bash)
base64 -w 0 my-upload-key.jks
```

اگر این Secretها تنظیم نشده باشند، مرحله release با یک پیام اطلاع‌رسانی رد می‌شود و بیلد debug بدون خطا انجام می‌شود.

### انتشار نسخه جدید

```bash
git tag v1.0.0
git push origin v1.0.0
```

## نکته درباره هوش مصنوعی

پروژه از متغیر `GEMINI_API_KEY` پشتیبانی می‌کند (فایل `.env`). در کد فعلی از سرویس هوش مصنوعی استفاده نمی‌شود، بنابراین این کلید برای اجرای برنامه لازم نیست. اگر بعداً قابلیت هوش مصنوعی اضافه شود، یک فایل `.env` در ریشه پروژه بسازید:

```env
GEMINI_API_KEY=your-api-key
```

## مجوز

این پروژه برای استفاده شخصی و آموزشی ساخته شده است.
