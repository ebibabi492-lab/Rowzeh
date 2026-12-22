<div dir="rtl" align="right">

# مستندات معماری نرم‌افزار «ساعت روضه»

این سند ساختار معماری، لایه‌بندی، جریان داده، الگوی مدیریت وضعیت و تصمیمات کلیدی طراحی نرم‌افزار **«ساعت روضه»** را تشریح می‌کند.

---

## ۱. الگوی معماری کلان

نرم‌افزار بر پایهٔ الگوی **MVVM (Model–View–ViewModel)** و اصول **تفکیک مسئولیت‌ها (Separation of Concerns)** پیاده‌سازی شده است تا منطق رابط کاربری، مدیریت وضعیت، زمان‌بندی پس‌زمینه و ذخیره‌سازی داده کاملاً مستقل و قابل نگهداری باشند.

```text
┌────────────────────────────────────────────────────────────────┐
│                        لایهٔ نمایش (UI)                        │
│  MainActivity (CompositionLocal: Language / Strings / RTL-LTR) │
│  ├── RowzehMainScreen                                          │
│  ├── RowzehSettingsScreen  (تغییر زبان + بازه‌های زمانی)       │
│  ├── RowzehGuideScreen     (راهنما + پوستر با زوم)             │
│  └── TraditionalComponents + LanguageSelectionDialog           │
└───────────────────────────────┬────────────────────────────────┘
                                │ collectAsStateWithLifecycle()
                                │ رویدادهای کاربر
                                ▼
┌────────────────────────────────────────────────────────────────┐
│                   لایهٔ وضعیت (ViewModel)                      │
│                        RowzehViewModel                         │
│  - StateFlow<List<RowzehTrack>>                                │
│  - StateFlow<ScheduleConfig?>                                  │
│  - StateFlow<List<TimeInterval>>                               │
│  - StateFlow<AppLanguage>                                      │
│  - StateFlow<Boolean> (hasPlayedToday)                         │
└───────────────┬───────────────────────────────┬────────────────┘
                │                               │
                ▼                               ▼
┌───────────────────────────────┐  ┌─────────────────────────────┐
│      لایهٔ داده (Data)        │  │  سرویس‌های سیستمی و پس‌زمینه │
│  RowzehRepository             │  │  - RowzehScheduler          │
│  ├── TrackDao                 │  │  - RowzehAlarmReceiver      │
│  ├── ScheduleDao              │  │  - RowzehPlaybackService    │
│  ├── TimeIntervalDao          │  │  - RowzehNotificationHelper │
│  └── AppDatabase (Room)       │  │  - RowzehAppWidgetProvider  │
│  SharedPreferences (زبان و    │  │  - AudioRecorderHelper      │
│  کلید روزانهٔ پخش خودکار)     │  │  - AudioFileImporter        │
└───────────────────────────────┘  └─────────────────────────────┘
```

---

## ۲. نقش هر لایه

### ۲.۱. لایهٔ نمایش (Presentation / UI)
- کاملاً با **Jetpack Compose** و **Material 3** ساخته شده است.
- هیچ صفحهٔ Compose به‌طور مستقیم به پایگاه‌داده یا `AlarmManager` دسترسی ندارد؛ تمام تعاملات از طریق `RowzehViewModel` انجام می‌شوند.
- جهت چیدمان (`LayoutDirection`) و منابع متنی (`AppStrings`) فقط یک‌بار در ریشهٔ `MainActivity` با `CompositionLocalProvider` تزریق می‌شوند و به‌صورت خودکار در تمام صفحات و دیالوگ‌ها جریان می‌یابند.
- پالت رنگ **آبی فیروزه‌ای** از `Theme.kt` و `Color.kt` تأمین می‌شود و حالت‌های روشن و تاریک سیستم را پشتیبانی می‌کند.

### ۲.۲. لایهٔ مدیریت وضعیت (ViewModel)
- `RowzehViewModel` از نوع `AndroidViewModel` بوده و از طریق `RowzehViewModelFactory` ایجاد می‌شود (تزریق وابستگی سبک بدون سربار فریم‌ورک‌های سنگین DI).
- جریان‌های `Flow` پایگاه‌داده با `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ...)` به `StateFlow` تبدیل می‌شوند تا در چرخش صفحه و تغییرات پیکربندی پایدار بمانند.
- وضعیت پخش زنده به‌صورت `StateFlow<PlayingState?>` مستقیماً از `RowzehPlaybackService` مشاهده می‌شود.

### ۲.۳. لایهٔ داده (Repository & Local Data)
- `RowzehRepository` تنها درگاه دسترسی به DAOهای Room است و تمام عملیات I/O را در `Dispatchers.IO` اجرا می‌کند.
- دو نوع دادهٔ سبک و هم‌زمان (`app_language` و `last_auto_played_day_key`) در `SharedPreferences` ذخیره می‌شوند تا هم نیاز به مهاجرت پایگاه‌داده نباشد و هم در `BroadcastReceiver` و `onCreate` دسترسی فوری و مطمئن فراهم گردد.

### ۲.۴. لایهٔ پس‌زمینه و سخت‌افزار (Services, Receivers & Widget)
- **زمان‌بندی:** `RowzehScheduler` با الگوریتم یک‌بار در روز، زمان دقیق هشدار را محاسبه و از طریق `AlarmManager` ثبت می‌کند.
- **پخش صوت:** `RowzehPlaybackService` چرخهٔ حیات مستقل از UI دارد و حتی پس از بسته شدن برنامه، پخش را تا پایان فایل یا فرمان توقف ادامه می‌دهد.
- **ویجت:** `RowzehAppWidgetProvider` مستقیماً از `RowzehRepository` وضعیت را خوانده و پس از تغییر در برنامه یا سرویس، از طریق `updateAllWidgets()` هم‌گام‌سازی می‌شود.

---

## ۳. چرخهٔ حیات پخش خودکار یک‌بار در روز

```text
[تغییر تنظیمات / شروع برنامه / راه‌اندازی مجدد گوشی]
                       │
                       ▼
      RowzehScheduler.scheduleNextAlarm()
                       │
          آیا امروز قبلاً پخش شده؟ (hasAutoPlayedToday)
          ├── بله  ──► جست‌وجو از فردا (dayOffset = 1..7)
          └── خیر  ──► جست‌وجو از امروز (dayOffset = 0..7)
                       │
                       ▼
   انتخاب اولین روز مجاز (طبق DAILY یا بیت‌ماسک WEEKLY)
                       │
                       ▼
   انتخاب تصادفی «یک» بازه از بازه‌های فعال آن روز
   + انتخاب یک زمان تصادفی درون همان بازه
                       │
                       ▼
   ثبت در AlarmManager (setAlarmClock / setAndAllowWhileIdle)
                       │
               (رسیدن زمان آلارم)
                       ▼
      RowzehAlarmReceiver.onReceive()
                       │
          گارد دوباره: آیا امروز پخش شده؟
          ├── بله  ──► پخش نکن! فقط آلارم روز بعد را تنظیم کن
          └── خیر  ──► markAutoPlayedToday()
                       │
                       ├── ارسال اعلان اولویت‌بالای «زمان روضه»
                       ├── شروع RowzehPlaybackService با صوت تصادفی
                       ├── scheduleNextAlarm(forceSkipToday = true)
                       └── به‌روزرسانی ویجت صفحهٔ اصلی
```

---

## ۴. جریان چندزبانه‌سازی واکنشی

```text
انتخاب کاربر در RowzehSettingsScreen / LanguageSelectionDialog
                       │
                       ▼
         viewModel.setLanguage(AppLanguage)
         ├── ذخیره در SharedPreferences ("app_language")
         └── به‌روزرسانی _currentLanguage (MutableStateFlow)
                       │
                       ▼
              MainActivity (recomposition)
              ├── appStrings = StringsProvider.getStrings(lang)
              ├── layoutDirection = if (lang.isRtl) Rtl else Ltr
              └── CompositionLocalProvider(...)
                       │
                       ▼
   به‌روزرسانی آنی تمام صفحات، دیالوگ‌ها، ارقام و جهت چیدمان
```

---

## ۵. تصمیمات کلیدی معماری (ADR)

| موضوع | تصمیم اتخاذشده | دلیل و مزیت |
| :--- | :--- | :--- |
| **ناوبری میان صفحات** | `Crossfade` روی `enum class AppScreen` همراه با `BackHandler` | سادگی، سرعت بالا و عدم نیاز به وابستگی سنگین برای تنها سه صفحهٔ اصلی، تنظیمات و راهنما |
| **ضمانت پخش یک‌بار در روز** | ذخیرهٔ `last_auto_played_day_key` (`yyyy-MM-dd`) در `SharedPreferences` | پایداری در برابر بسته‌شدن برنامه و ری‌استارت گوشی، دسترسی سریع در Receiver و پرهیز از پیچیدگی مهاجرت طرحوارهٔ Room |
| **تفکیک تست دستی از پخش خودکار** | ثبت کلید روزانه صرفاً در `RowzehAlarmReceiver` | امکان آزمایش آزادانهٔ صدا و هشدار بدون مصرف کردن سهمیهٔ پخش روزانه |
| **تزریق منابع چندزبانه** | `CompositionLocalProvider` + `AppStrings` | تغییر لحظه‌ای زبان و جهت RTL/LTR بدون نیاز به بازآفرینی Activity یا از دست رفتن وضعیت پخش |
| **تم بصری آبی فیروزه‌ای** | متمرکزسازی در `Color.kt` و `Theme.kt` | حفظ هویت بصری یکپارچه در کل صفحات، دیالوگ‌ها، آیکون و ویجت در هر دو حالت روشن و تاریک |

---

## ۶. راهنمای نگهداری و توسعه‌پذیری

- **افزودن زبان جدید:** تنها کافی است عضو جدیدی به `AppLanguage` و یک مجموعهٔ `AppStrings` در `StringsProvider` اضافه شود و در `res/values-<code>/strings.xml` نام و متون ویجت/اعلان قرار گیرند.
- **افزودن صفحهٔ جدید:** مقدار جدیدی به `AppScreen` در `MainActivity.kt` بیفزایید و داخل آن از `BackHandler`، `LocalAppStrings.current` و `MaterialTheme.colorScheme` استفاده کنید.
- **نگاشت تاریخ شمسی یا تنظیمات پیشرفته:** می‌توان در `RowzehSettingsScreen` فرمت تاریخ نوبت بعدی را با تقویم جلالی توسعه داد و یا امکان انتخاب تم روشن/تاریک دستی را به `RowzehViewModel` اضافه نمود.

</div>
