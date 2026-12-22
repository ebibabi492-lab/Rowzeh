<div dir="rtl" align="right">

# مستندات فنی نرم‌افزار «ساعت روضه»

این سند جزئیات پیاده‌سازی، ساختار کد، پایگاه‌داده، زمان‌بندی دقیق یک‌بار در روز، سرویس صوتی، سیستم چندزبانه‌سازی، توکن‌های تم **آبی فیروزه‌ای** و فرآیند ساخت نرم‌افزار **«ساعت روضه»** را شرح می‌دهد.

---

## ۱. مشخصات کلی و فناوری‌ها

| مؤلفه | مقدار / کتابخانه |
| :--- | :--- |
| **زبان برنامه‌نویسی** | Kotlin |
| **سیستم ساخت** | Gradle با Kotlin DSL (`.gradle.kts`) و Version Catalog |
| **Application ID** | `com.aistudio.rowzehclock.irqpt` |
| **Namespace** | `com.example` |
| **حداقل / هدف / کامپایل SDK** | `minSdk = 24` / `targetSdk = 36` / `compileSdk = 36` |
| **رابط کاربری** | Jetpack Compose + Material Design 3 (`androidx.compose.material3`) |
| **مدیریت وضعیت** | `AndroidViewModel`، `StateFlow` و `collectAsStateWithLifecycle` |
| **هم‌زمانی** | Kotlin Coroutines و Flow |
| **پایگاه‌دادهٔ محلی** | Room (`androidx.room.runtime`, `room.ktx`, پردازشگر KSP) — نسخهٔ طرحواره: `2` |
| **تنظیمات کلید-مقدار** | `SharedPreferences` با نام `rowzeh_prefs` |
| **پردازش صوت** | `MediaPlayer`، `MediaRecorder` / `AudioRecorderHelper` و `AudioFocusRequest` |
| **زمان‌بندی پس‌زمینه** | `AlarmManager` (`setAlarmClock` با بازگشت امن به `setAndAllowWhileIdle`) |

---

## ۲. ساختار پوشه‌ها و پکیج‌ها

```text
app/src/main/
├── AndroidManifest.xml                  # مجوزها، Activity، Service و Receiverها
├── java/com/example/
│   ├── MainActivity.kt                  # نقطهٔ ورود UI، تزریق CompositionLocal و ناوبری Crossfade
│   ├── RowzehApplication.kt             # مقداردهی پایگاه‌داده، کانال اعلان و باززمان‌بندی در شروع
│   ├── audio/                           # ابزارهای ضبط و واردکردن فایل‌های صوتی
│   │   ├── AudioFileImporter.kt         # کپی امن فایل صوتی انتخابی به حافظهٔ داخلی برنامه
│   │   └── AudioRecorderHelper.kt       # ضبط صدا با میکروفون و محاسبهٔ مدت‌زمان
│   ├── data/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt           # کلاس RoomDatabase (فایل rowzeh_clock.db)
│   │   │   ├── TrackDao.kt              # عملیات CRUD فهرست روضه‌ها
│   │   │   ├── ScheduleDao.kt           # عملیات پیکربندی زمان‌بندی اصلی
│   │   │   └── TimeIntervalDao.kt       # عملیات بازه‌های زمانی دلخواه
│   │   ├── model/
│   │   │   ├── RowzehTrack.kt           # موجودیت فایل‌های صوتی
│   │   │   ├── ScheduleConfig.kt        # موجودیت پیکربندی برنامه
│   │   │   └── TimeInterval.kt          # موجودیت بازه‌های زمانی چندگانه
│   │   └── repository/
│   │       └── RowzehRepository.kt      # لایهٔ انتزاع دسترسی به داده‌ها
│   ├── service/
│   │   ├── RowzehScheduler.kt           # موتور زمان‌بندی هوشمند (تضمین یک‌بار در روز)
│   │   ├── RowzehAlarmReceiver.kt       # دریافت‌کنندهٔ آلارم، BOOT_COMPLETED و تغییر ساعت
│   │   ├── RowzehPlaybackService.kt     # سرویس Foreground پخش صوت با AudioFocus و WakeLock
│   │   └── RowzehNotificationHelper.kt  # ساخت کانال‌ها و اعلان‌های هشدار و پخش
│   ├── ui/
│   │   ├── RowzehViewModel.kt           # مدیریت State، زبان، ضبط، فهرست و زمان‌بندی
│   │   ├── RowzehMainScreen.kt          # صفحهٔ اصلی
│   │   ├── settings/
│   │   │   └── RowzehSettingsScreen.kt  # صفحهٔ تنظیمات، کارت تغییر زبان و بازه‌های دلخواه
│   │   ├── guide/
│   │   │   └── RowzehGuideScreen.kt     # صفحهٔ راهنما و نمایشگر تمام‌صفحهٔ پوستر با زوم
│   │   ├── components/
│   │   │   ├── TraditionalComponents.kt # کامپوننت‌های مشترک (سربرگ، کارت‌ها، دیالوگ‌ها و پخش‌کننده)
│   │   │   └── LanguageSelectionDialog.kt # دیالوگ انتخاب زبان (فارسی، عربی، انگلیسی)
│   │   └── theme/
│   │       ├── Color.kt                 # پالت رنگ آبی فیروزه‌ای روشن و تاریک
│   │       ├── Theme.kt                 # تعریف LightColorScheme و DarkColorScheme
│   │       └── Type.kt                  # تایپوگرافی پایهٔ Material 3
│   ├── util/
│   │   └── Localization.kt              # AppLanguage، AppStrings، StringsProvider و تبدیل ارقام
│   └── widget/
│       └── RowzehAppWidgetProvider.kt   # ارائه‌دهندهٔ ویجت صفحهٔ اصلی
└── res/
    ├── drawable/                        # پس‌زمینهٔ ویجت و آیکون لانچر با تم آبی فیروزه‌ای و تصاویر
    ├── layout/widget_rowzeh_layout.xml  # چیدمان RemoteViews ویجت
    ├── values/strings.xml               # رشته‌های فارسی (پیش‌فرض)
    ├── values-ar/strings.xml            # رشته‌های عربی
    └── values-en/strings.xml            # رشته‌های انگلیسی
```

---

## ۳. طرحوارهٔ پایگاه‌دادهٔ محلی (Room)

نام فایل پایگاه‌داده: **`rowzeh_clock.db`** (نسخه: `2`، با `fallbackToDestructiveMigration()`).

### جدول `rowzeh_tracks` (`RowzehTrack`)
| ستون | نوع | توضیح |
| :--- | :--- | :--- |
| `id` | `Long` (PK, Auto) | شناسهٔ یکتای اثر |
| `title` | `String` | عنوان روضه یا نوا |
| `speaker` | `String` | نام مداح / ذاکر |
| `filePath` | `String` | مسیر فایل در حافظهٔ داخلی اختصاصی برنامه |
| `isBuiltIn` | `Boolean` | نشانگر فایل‌های پیش‌فرض (حذف‌شده) |
| `isRecorded` | `Boolean` | `true` برای فایل ضبط‌شده و `false` برای بارگذاری‌شده |
| `isIncludedInRandom` | `Boolean` | شرکت در انتخاب تصادفی روزانه |
| `durationSeconds` | `Int` | مدت‌زمان صوت به ثانیه |
| `createdAt` | `Long` | برچسب زمانی ایجاد |

### جدول `schedule_config` (`ScheduleConfig`)
| ستون | نوع | مقدار پیش‌فرض | توضیح |
| :--- | :--- | :--- | :--- |
| `id` | `Int` (PK) | `1` | تک‌ردیف پیکربندی |
| `isEnabled` | `Boolean` | `true` | وضعیت فعال بودن زمان‌بندی |
| `startHour` / `startMinute` | `Int` | `18:00` | ساعت شروع بازهٔ پایه |
| `endHour` / `endMinute` | `Int` | `21:00` | ساعت پایان بازهٔ پایه |
| `repeatMode` | `String` | `"DAILY"` | `"DAILY"` یا `"WEEKLY"` |
| `weeklyDaysMask` | `Int` | `127` | بیت‌ماسک ۷ روز هفته (شنبه = بیت `0` تا جمعه = بیت `6`) |
| `volumePercent` | `Int` | `85` | بلندی صدای پخش (`5..100`) |
| `lastPlayedTitle` | `String?` | `null` | عنوان آخرین صوت پخش‌شده |
| `lastPlayedTimestamp` | `Long` | `0L` | زمان آخرین پخش |
| `nextScheduledTimestamp` | `Long` | `0L` | زمان تنظیم‌شده برای آلارم بعدی |

### جدول `time_intervals` (`TimeInterval`)
| ستون | نوع | توضیح |
| :--- | :--- | :--- |
| `id` | `Long` (PK, Auto) | شناسهٔ یکتای بازه |
| `title` | `String` | عنوان بازه (مثلاً «بازه غروب تا شب») |
| `startHour` / `startMinute` | `Int` | زمان شروع بازه |
| `endHour` / `endMinute` | `Int` | زمان پایان بازه |
| `isEnabled` | `Boolean` | وضعیت فعال بودن بازه |

---

## ۴. الگوریتم زمان‌بندی یک‌بار در روز (`RowzehScheduler`)

برای تضمین قطعی اجرای **حداکثر یک‌بار در هر روز تقویمی**، سازوکار دو‌لایه در `RowzehScheduler` و `RowzehAlarmReceiver` پیاده‌سازی شده است:

1. **کلید روزانه (`last_auto_played_day_key`):**
   - تابع `getDayKey(timeMillis)` تاریخ محلی را با قالب `yyyy-MM-dd` تولید و در `SharedPreferences("rowzeh_prefs")` نگهداری می‌کند.
   - تنها هنگام اجرای **خودکار** از طریق آلارم، `markAutoPlayedToday()` فراخوانی می‌شود؛ بنابراین پخش دستی و دکمهٔ «تست هشدار» تأثیری روی سهمیهٔ روزانه ندارند.
2. **محاسبهٔ نوبت بعدی (`calculateNextTriggerTime`):**
   - اگر `forceSkipToday == true` یا `hasAutoPlayedToday(context) == true` باشد، جست‌وجو از `dayOffset = 1` (فردا) آغاز می‌شود.
   - در حالت `WEEKLY`، روزهای غیرافعال طبق بیت‌ماسک `weeklyDaysMask` رد می‌شوند. در صورت خالی بودن ماسک (هیچ روزی انتخاب نشده)، مقدار `0L` برگردانده شده و آلارم لغو می‌شود.
   - در اولین روز مجاز، تمام بازه‌های فعال که هنوز فرصت اجرا دارند جمع‌آوری می‌شوند، سپس **به‌صورت تصادفی فقط یک بازه** انتخاب شده و درون آن یک برچسب زمانی تصادفی تولید می‌شود.
3. **گارد جلوگیری از اجرای تکراری (`RowzehAlarmReceiver`):**
   - پیش از پخش، وضعیت `hasAutoPlayedToday(context)` بررسی می‌شود. در صورت مثبت بودن (مثلاً تحویل تکراری آلارم توسط سیستم‌عامل)، پخش لغو و فقط آلارم روز بعد ثبت می‌شود.
   - بلافاصله قبل از شروع پخش، `markAutoPlayedToday(context)` ثبت شده و پس از شروع سرویس، آلارم بعدی با `forceSkipToday = true` تنظیم می‌گردد.
   - رویدادهای `BOOT_COMPLETED`، `TIME_SET` و `TIMEZONE_CHANGED` نیز آلارم را با حفظ وضعیت یک‌بار در روز بازتنظیم می‌کنند.
4. **استراتژی ثبت آلارم:**
   - در صورت مجاز بودن `canScheduleExactAlarms()` از `AlarmManager.setAlarmClock(...)` استفاده می‌شود.
   - در غیر این صورت یا بروز `SecurityException`، به‌صورت امن به `setAndAllowWhileIdle(RTC_WAKEUP, ...)` بازمی‌گردد.

---

## ۵. سرویس پخش صوت و مدیریت اعلان‌ها

- **سرویس `RowzehPlaybackService`:**
  - به‌صورت `ForegroundService` از نوع `mediaPlayback` اجرا می‌شود تا سیستم‌عامل فرآیند پخش را متوقف نکند.
  - مدیریت `AudioFocusRequest` با `AUDIOFOCUS_GAIN` و آزادسازی صحیح منابع در `AUDIOFOCUS_LOSS`، پایان پخش (`OnCompletionListener`) یا خطا (`OnErrorListener`).
  - استفاده از `PARTIAL_WAKE_LOCK` با سقف زمانی ایمن ۱۵ دقیقه جهت جلوگیری از قطع پخش در حالت خاموش بودن صفحه.
  - اعمال مستقیم `volumePercent` (بین ۵٪ تا ۱۰۰٪) بر روی `MediaPlayer.setVolume(...)`.
  - انتشار وضعیت لحظه‌ای پخش از طریق `StateFlow<PlayingState?>` برای هماهنگی هم‌زمان UI و ویجت.
- **کمک‌کنندهٔ اعلان (`RowzehNotificationHelper`):**
  - کانال `rowzeh_alert_channel` با اهمیت بالا (`IMPORTANCE_HIGH`)، لرزش و صدای هشدار پیش‌فرض.
  - کانال `rowzeh_playback_channel` با اهمیت پایین (`IMPORTANCE_LOW`) برای نمایش کنترل‌های پخش و دکمهٔ توقف.

---

## ۶. سیستم چندزبانه‌سازی (`Localization.kt`)

- تعریف `enum class AppLanguage` شامل سه زبان:
  - `PERSIAN` (`fa`, راست‌به‌چپ, `فارسی`)
  - `ARABIC` (`ar`, راست‌به‌چپ, `العربية`)
  - `ENGLISH` (`en`, چپ‌به‌راست, `English`)
- کلاس دادهٔ `AppStrings` تمام متون رابط کاربری، دیالوگ‌ها، اعلان‌های Toast، برچسب روزهای هفته، پیام‌های یک‌بار در روز و بخش‌های صفحهٔ راهنما را نگه می‌دارد.
- تزریق واکنشی در ریشهٔ `MainActivity` از طریق:
  - `LocalAppLanguage`
  - `LocalAppStrings`
  - `LocalLayoutDirection` (`LayoutDirection.Rtl` برای فارسی و عربی؛ `LayoutDirection.Ltr` برای انگلیسی)
- تبدیل ارقام توسط `formatNumberByLanguage(text, language)` به ارقام فارسی، عربی یا لاتین.
- ماندگاری زبان انتخابی با کلید `app_language` در `SharedPreferences("rowzeh_prefs")`.
- هیچ صفحهٔ فرعی جهت نمایش (RTL/LTR) را به‌صورت ثابت بازنویسی نمی‌کند.

---

## ۷. سیستم رنگ و تم آبی فیروزه‌ای (`Color.kt` و `Theme.kt`)

تمام کامپوننت‌های Compose از توکن‌های `MaterialTheme.colorScheme` استفاده می‌کنند و فایل‌های XML ویجت و پس‌زمینهٔ آیکون لانچر نیز با همین طیف هماهنگ شده‌اند:

| توکن | کد رنگ (روشن / تاریک) | کاربرد |
| :--- | :--- | :--- |
| `TurquoisePrimary` | `#00838F` | آبی فیروزه‌ای اصلی (دکمه‌ها، کلیدها، سربرگ) |
| `TurquoiseLight` | `#26C6DA` | رنگ اصلی در حالت تاریک و درخشش فیروزه‌ای |
| `TurquoiseDark` | `#005662` | زمینهٔ کانتینر اصلی در حالت تاریک |
| `TurquoiseContainer` | `#E0F7FA` | زمینهٔ لطیف کارت‌ها و برچسب‌های فیروزه‌ای |
| `OnTurquoiseContainer` | `#00363A` | متن با کنتراست بالا روی `TurquoiseContainer` |
| `GoldAccent` / `GoldDark` | `#D4AF37` / `#9E7B12` | عناصر تزئینی سنتی، شمسه و دکمه‌های تأکیدی |
| `SpiritualIvory` / `NightCanvas` | `#F3FAFC` / `#06161A` | پس‌زمینهٔ اصلی روشن و شبانه |
| `SpiritualSurface` / `NightSurface` | `#FFFFFF` / `#0D2329` | سطح کارت‌ها |
| `SpiritualBorder` / `NightBorder` | `#BBDCE2` / `#1F4B56` | حاشیهٔ کارت‌ها |
| `AlertCrimson` | `#B71C1C` | هشدار «زمان روضه»، ضبط فعال و دکمه‌های حذف/توقف |

---

## ۸. مجوزهای `AndroidManifest.xml`

- `RECORD_AUDIO`: ضبط صدای روضه با میکروفون (مجوز زمان اجرا).
- `POST_NOTIFICATIONS`: نمایش هشدارها و اعلان پخش در اندروید ۱۳ به بالا (مجوز زمان اجرا).
- `WAKE_LOCK`: حفظ تداوم پخش هنگام خاموش شدن صفحه.
- `FOREGROUND_SERVICE` و `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: اجرای قانونی سرویس پخش در پیش‌زمینه.
- `SCHEDULE_EXACT_ALARM` و `USE_EXACT_ALARM`: تنظیم دقیق زمان هشدار روزانه.
- `RECEIVE_BOOT_COMPLETED`: بازتنظیم خودکار آلارم پس از راه‌اندازی مجدد دستگاه.

---

## ۹. ساخت و تولید فایل نصبی (APK)

برای ساخت نسخهٔ دیباگ در محیط پروژه:

```bash
./gradlew assembleDebug
```

خروجی ساخته شده در مسیر زیر قرار می‌گیرد:

```text
app/build/outputs/apk/debug/app-debug.apk
```

</div>
