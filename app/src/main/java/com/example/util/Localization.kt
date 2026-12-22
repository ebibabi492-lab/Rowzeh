package com.example.util

import androidx.compose.runtime.compositionLocalOf

/**
 * Supported application languages
 */
enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    PERSIAN(code = "fa", displayName = "Persian", nativeName = "فارسی", isRtl = true),
    ARABIC(code = "ar", displayName = "Arabic", nativeName = "العربية", isRtl = true),
    ENGLISH(code = "en", displayName = "English", nativeName = "English", isRtl = false);

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PERSIAN
        }
    }
}

/**
 * Format numbers into Persian, Arabic, or English digits based on language
 */
fun formatNumberByLanguage(text: String, language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> {
            val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            text.map { ch ->
                if (ch in '0'..'9') persianDigits[ch - '0'] else ch
            }.joinToString("")
        }
        AppLanguage.ARABIC -> {
            val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
            text.map { ch ->
                if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
            }.joinToString("")
        }
        AppLanguage.ENGLISH -> text
    }
}

data class GuideSectionItem(
    val title: String,
    val points: List<String>
)

/**
 * Localized string resources for the entire app
 */
data class AppStrings(
    val appTitle: String,
    val appSubtitle: String,
    val statusActive: String,
    val statusInactive: String,
    val btnQuickTest: String,
    val btnSettings: String,
    val btnGuide: String,
    val btnBack: String,
    val languageLabel: String,
    val languageCardSubtitle: String,
    val btnChangeLanguage: String,

    // Once per day
    val oncePerDayBadge: String,
    val oncePerDayNote: String,
    val playedTodayStatus: String,

    // Main Screen Cards
    val autoPlayTitle: String,
    val autoPlaySubtitle: String,
    val timeRangeCardTitle: String,
    val timeRangeCardSubtitle: String,
    val repeatTitle: String,
    val repeatDaily: String,
    val repeatWeekly: String,
    val selectedWeekdaysLabel: String,
    val volumeTitle: String,
    val percentSymbol: String,
    val btnOpenSettings: String,
    val btnRecordVoice: String,
    val btnUploadAudio: String,
    val uploadFileShort: String,
    val recordVoiceShort: String,
    val trackListTitle: String,
    val ofWord: String,
    val inCycleSuffix: String,
    val trackListEmptyTitle: String,
    val trackListEmptyDesc: String,
    val emptyCategoryMessage: String,
    val filterAll: String,
    val filterRecorded: String,
    val filterUploaded: String,
    val badgeDefault: String,
    val badgeRecorded: String,
    val badgeUploaded: String,
    val includedInRandomLabel: String,
    val excludedFromRandomLabel: String,
    val nowPlayingBadge: String,
    val playNow: String,
    val stopPlay: String,
    val deleteTrack: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMessage: String,
    val deleteConfirmPermanentNote: String,
    val deleteConfirmBtn: String,
    val deleteCancelBtn: String,

    // Empty list alert
    val emptyAlertTitle: String,
    val emptyAlertBody: String,
    val btnGotIt: String,

    // Time Picker & Formatting
    val timeFromWord: String,
    val timeToWord: String,
    val timeUntilWord: String,
    val timePickerTitle: String,
    val timePickerStartLabel: String,
    val timePickerEndLabel: String,
    val hourLabel: String,
    val minuteLabel: String,
    val timePickerNote: String,
    val btnConfirmSave: String,

    // Days of week short labels (Sat to Fri)
    val daySaturday: String,
    val daySunday: String,
    val dayMonday: String,
    val dayTuesday: String,
    val dayWednesday: String,
    val dayThursday: String,
    val dayFriday: String,
    val weekdayChipNames: List<String>,

    // Alert Dialog
    val alertTitle: String,
    val alertSubtitle: String,
    val alertArrivedText: String,
    val alertNowPlayingText: String,
    val alertHeartPrep: String,
    val btnPlayRowzeh: String,
    val btnAcceptContinue: String,
    val btnStopPlayback: String,
    val btnDismiss: String,
    val btnPauseLabel: String,
    val btnResumeLabel: String,
    val btnFullStopLabel: String,

    // Voice Recording Dialog
    val recordDialogTitle: String,
    val recordDialogSubtitle: String,
    val recordingActiveText: String,
    val btnStartRecord: String,
    val btnStopRecord: String,
    val btnStopAndSave: String,
    val saveRecordedTitle: String,
    val recordDurationPrefix: String,
    val defaultRecordedTitle: String,
    val defaultRecordedSpeaker: String,
    val inputTrackTitle: String,
    val inputMaddah: String,
    val btnSaveRecord: String,
    val btnAddToList: String,
    val btnCancelRecord: String,

    // Toasts
    val toastRecordError: String,
    val toastMicPermissionRequired: String,
    val toastTrackDeleted: String,
    val toastTrackAdded: String,
    val toastSettingsSaved: String,
    val toastIntervalDeleted: String,
    val toastIntervalUpdated: String,
    val toastIntervalAdded: String,

    // Settings Screen
    val settingsTitle: String,
    val settingsSubtitle: String,
    val settingsMasterTitle: String,
    val settingsActiveSubtitle: String,
    val settingsInactiveSubtitle: String,
    val nextSchedulePrefix: String,
    val settingsGuideBannerTitle: String,
    val settingsGuideBannerDesc: String,
    val customIntervalsTitle: String,
    val customIntervalsSubtitle: String,
    val btnAddInterval: String,
    val btnAddIntervalShort: String,
    val noIntervalsMessage: String,
    val btnAddFirstInterval: String,
    val repetitionPatternTitle: String,
    val repeatDailyFull: String,
    val repeatWeeklyFull: String,
    val selectActiveDaysLabel: String,
    val volumeSettingTitle: String,
    val preAlertInfoBanner: String,
    val btnSaveAndReturn: String,
    val presetsTitle: String,
    val presetDawn: String,
    val presetMorning: String,
    val presetNoon: String,
    val presetSunset: String,
    val presetNight: String,
    val dialogAddIntervalTitle: String,
    val dialogEditIntervalTitle: String,
    val defaultIntervalTitle: String,
    val intervalLabelName: String,
    val intervalStartTime: String,
    val intervalEndTime: String,
    val btnSave: String,
    val btnSaveInterval: String,
    val btnCancel: String,
    val btnEditIntervalDesc: String,
    val btnDeleteIntervalDesc: String,
    val switchActive: String,
    val switchInactive: String,

    // Guide Screen
    val guideScreenTitle: String,
    val guidePosterTitle: String,
    val guidePosterBadge: String,
    val guideZoomHint: String,
    val btnFullscreenPoster: String,
    val guideSpiritualSlogan: String,
    val guideSpiritualDesc: String,
    val pillarHearing: String,
    val pillarPeace: String,
    val pillarRemembrance: String,
    val pillarAnytime: String,
    val guideFeaturesHeader: String,
    val guidePrayer: String,
    val guideFooterSlogan: String,
    val btnResetZoom: String,
    val zoomGestureHint: String,
    val guideSections: List<GuideSectionItem>
)

val LocalAppStrings = compositionLocalOf { StringsProvider.getStrings(AppLanguage.PERSIAN) }
val LocalAppLanguage = compositionLocalOf { AppLanguage.PERSIAN }

object StringsProvider {

    fun getStrings(language: AppLanguage): AppStrings {
        return when (language) {
            AppLanguage.PERSIAN -> PERSIAN_STRINGS
            AppLanguage.ARABIC -> ARABIC_STRINGS
            AppLanguage.ENGLISH -> ENGLISH_STRINGS
        }
    }

    private val PERSIAN_STRINGS = AppStrings(
        appTitle = "ساعت روضه",
        appSubtitle = "روزی چند دقیقه، دلمان را زنده نگه داریم...",
        statusActive = "پخش روزانه (یک‌بار در روز) فعال است",
        statusInactive = "برنامه غیرفعال است",
        btnQuickTest = "تست هشدار",
        btnSettings = "تنظیمات بازه‌ها",
        btnGuide = "راهنمای نرم‌افزار",
        btnBack = "بازگشت",
        languageLabel = "زبان برنامه",
        languageCardSubtitle = "انتخاب زبان رابط کاربری و جهت نمایش",
        btnChangeLanguage = "تغییر زبان",

        oncePerDayBadge = "روزی یک‌بار",
        oncePerDayNote = "روضه در هر روز مجاز، فقط یک‌بار به‌صورت تصادفی در بازه تنظیم‌شده پخش می‌شود.",
        playedTodayStatus = "روضه امروز پخش شده است؛ نوبت بعدی برای روز مجاز آینده تنظیم شد.",

        autoPlayTitle = "پخش خودکار روزانه",
        autoPlaySubtitle = "اجرای تصادفی روضه، فقط روزی یک‌بار در بازه معین",
        timeRangeCardTitle = "بازه زمانی پخش (شروع تا پایان)",
        timeRangeCardSubtitle = "پخش یک‌بار در روز در زمان غافلگیرکننده",
        repeatTitle = "انتخاب تکرار روضه",
        repeatDaily = "تکرار روزانه",
        repeatWeekly = "تکرار هفتگی",
        selectedWeekdaysLabel = "روزهای منتخب هفته:",
        volumeTitle = "میزان صدای پخش روضه",
        percentSymbol = "٪",
        btnOpenSettings = "صفحه تنظیمات و بازه‌های زمانی دلخواه",
        btnRecordVoice = "ضبط صدای روضه",
        btnUploadAudio = "بارگذاری فایل صوتی",
        uploadFileShort = "بارگذاری فایل",
        recordVoiceShort = "ضبط صدا",
        trackListTitle = "فهرست روضه‌ها و نواهای شما",
        ofWord = "از",
        inCycleSuffix = "در چرخه پخش",
        trackListEmptyTitle = "هنوز روضه‌ای اضافه نکرده‌اید",
        trackListEmptyDesc = "برای پخش تصادفی روزانه روضه در ساعات تعیین‌شده، لطفاً با دکمه‌های زیر اولین فایل صوتی خود را ضبط یا بارگذاری نمایید.",
        emptyCategoryMessage = "هیچ موردی در این دسته‌بندی یافت نشد.",
        filterAll = "همه",
        filterRecorded = "ضبط‌شده",
        filterUploaded = "بارگذاری",
        badgeDefault = "پیش‌فرض",
        badgeRecorded = "صدای ضبط‌شده",
        badgeUploaded = "فایل صوتی",
        includedInRandomLabel = "در چرخه پخش تصادفی قرار دارد",
        excludedFromRandomLabel = "از چرخه پخش تصادفی خارج شده",
        nowPlayingBadge = "در حال پخش",
        playNow = "پخش",
        stopPlay = "توقف",
        deleteTrack = "حذف روضه",
        confirmDeleteTitle = "حذف روضه",
        confirmDeleteMessage = "آیا از حذف روضه زیر اطمینان دارید؟",
        deleteConfirmPermanentNote = "این فایل صوتی به صورت دائمی از فهرست روضه‌ها پاک خواهد شد.",
        deleteConfirmBtn = "حذف قطعی",
        deleteCancelBtn = "انصراف",

        emptyAlertTitle = "فهرست روضه‌ها خالی است",
        emptyAlertBody = "برای پخش روضه‌ها در ساعات معین، لطفاً با فشردن دکمه «ضبط صدای روضه» یا «بارگذاری فایل صوتی»، حداقل یک فایل اضافه نمایید.",
        btnGotIt = "متوجه شدم",

        timeFromWord = "از ساعت",
        timeToWord = "تا",
        timeUntilWord = "تا",
        timePickerTitle = "تنظیم بازه زمانی پخش تصادفی",
        timePickerStartLabel = "ساعت شروع بازه:",
        timePickerEndLabel = "ساعت پایان بازه:",
        hourLabel = "ساعت",
        minuteLabel = "دقیقه",
        timePickerNote = "در این بازه، هر روز فقط یک روضه به شکل تصادفی پس از هشدار پخش خواهد شد.",
        btnConfirmSave = "ثبت و ذخیره",

        daySaturday = "ش",
        daySunday = "ی",
        dayMonday = "د",
        dayTuesday = "س",
        dayWednesday = "چ",
        dayThursday = "پ",
        dayFriday = "ج",
        weekdayChipNames = listOf("شنبه", "۱شنبه", "۲شنبه", "۳شنبه", "۴شنبه", "۵شنبه", "جمعه"),

        alertTitle = "زمان روضه",
        alertSubtitle = "پخش خودکار نوای معنوی تا لحظاتی دیگر...",
        alertArrivedText = "زمان معین پخش روضه فرا رسیده است.",
        alertNowPlayingText = "هم‌اکنون در حال پخش فایل صوتی روضه...",
        alertHeartPrep = "برای شروع دلنشین زمزمه و ذکر اهل‌بیت (ع) آماده‌اید؟",
        btnPlayRowzeh = "پخش روضه",
        btnAcceptContinue = "قبول و ادامه پخش",
        btnStopPlayback = "توقف پخش",
        btnDismiss = "انصراف",
        btnPauseLabel = "توقف موقت",
        btnResumeLabel = "ادامه",
        btnFullStopLabel = "توقف کامل",

        recordDialogTitle = "ضبط روضه شخصی",
        recordDialogSubtitle = "با میکروفون گوشی نوای دلخواه را ضبط کنید",
        recordingActiveText = "در حال ضبط صدای روضه و مداحی...",
        btnStartRecord = "شروع ضبط",
        btnStopRecord = "توقف ضبط",
        btnStopAndSave = "توقف و ذخیره",
        saveRecordedTitle = "ذخیره فایل صوتی ضبط‌شده",
        recordDurationPrefix = "مدت زمان ضبط:",
        defaultRecordedTitle = "روضه شخصی",
        defaultRecordedSpeaker = "صدای ضبط‌شده",
        inputTrackTitle = "عنوان روضه یا مرثیه",
        inputMaddah = "نام مداح یا ذاکر",
        btnSaveRecord = "ذخیره در فهرست",
        btnAddToList = "افزودن به لیست",
        btnCancelRecord = "لغو",

        toastRecordError = "خطا در شروع ضبط صدا",
        toastMicPermissionRequired = "برای ضبط صدا مجوز میکروفون لازم است",
        toastTrackDeleted = "روضه با موفقیت حذف شد",
        toastTrackAdded = "روضه ضبط‌شده به فهرست اضافه شد",
        toastSettingsSaved = "تنظیمات و بازه‌های زمانی با موفقیت ذخیره شدند",
        toastIntervalDeleted = "بازه زمانی حذف شد",
        toastIntervalUpdated = "بازه زمانی به‌روزرسانی شد",
        toastIntervalAdded = "بازه زمانی جدید افزوده شد",

        settingsTitle = "تنظیمات بازه‌های زمانی",
        settingsSubtitle = "مدیریت ساعات، زبان و زمان‌بندی روزانه روضه",
        settingsMasterTitle = "پخش تصادفی روزانه روضه",
        settingsActiveSubtitle = "فعال — فقط یک‌بار در روز در بازه‌های مشخص‌شده",
        settingsInactiveSubtitle = "غیرفعال است",
        nextSchedulePrefix = "نوبت پخش تصادفی بعدی:",
        settingsGuideBannerTitle = "راهنما و پوستر ساعت روضه",
        settingsGuideBannerDesc = "مشاهده پوستر تصویری و شرح ۹ قابلیت برنامه",
        customIntervalsTitle = "بازه‌های زمانی دلخواه",
        customIntervalsSubtitle = "در هر روز فقط یک‌بار در یکی از بازه‌های فعال پخش می‌شود",
        btnAddInterval = "افزودن بازه جدید",
        btnAddIntervalShort = "افزودن بازه",
        noIntervalsMessage = "هیچ بازه زمانی فعالی ثبت نشده است",
        btnAddFirstInterval = "افزودن اولین بازه زمانی",
        repetitionPatternTitle = "الگوی تکرار برنامه",
        repeatDailyFull = "روزانه (روزی یک‌بار)",
        repeatWeeklyFull = "هفتگی (روزهای خاص)",
        selectActiveDaysLabel = "انتخاب روزهای فعال:",
        volumeSettingTitle = "میزان بلندی صدای پخش",
        preAlertInfoBanner = "پیش از پخش خودکار روضه، هشدار «زمان روضه» با لرزش و اعلان صوتی ظاهر می‌شود. هر روز فقط یک نوبت پخش خودکار اجرا خواهد شد.",
        btnSaveAndReturn = "ذخیره و بازگشت به صفحه اصلی",
        presetsTitle = "الگوهای سریع بازه:",
        presetDawn = "سحر و صبحگاه",
        presetMorning = "صبح و پیش‌ازظهر",
        presetNoon = "ظهر و بعدازظهر",
        presetSunset = "غروب و شامگاه",
        presetNight = "پایان شب",
        dialogAddIntervalTitle = "افزودن بازه زمانی دلخواه",
        dialogEditIntervalTitle = "ویرایش بازه زمانی",
        defaultIntervalTitle = "بازه زمانی دلخواه",
        intervalLabelName = "عنوان بازه زمانی",
        intervalStartTime = "ساعت شروع",
        intervalEndTime = "ساعت پایان",
        btnSave = "ذخیره",
        btnSaveInterval = "ذخیره بازه",
        btnCancel = "انصراف",
        btnEditIntervalDesc = "ویرایش بازه",
        btnDeleteIntervalDesc = "حذف بازه",
        switchActive = "فعال",
        switchInactive = "غیرفعال",

        guideScreenTitle = "راهنما و پوستر ساعت روضه",
        guidePosterTitle = "پوستر معرفی و راهنمای جامع",
        guidePosterBadge = "راهنمای تصویری",
        guideZoomHint = "برای بزرگ‌نمایی و مشاهده کامل لمس کنید",
        btnFullscreenPoster = "مشاهده تمام‌صفحه پوستر راهنما",
        guideSpiritualSlogan = "روزی چند دقیقه، دلمان را زنده نگه داریم...",
        guideSpiritualDesc = "اپلیکیشن «ساعت روضه» با طراحی آبی فیروزه‌ای اصیل به شما کمک می‌کند تا هر روز فقط یک‌بار، در بازه زمانی دلخواه، به صورت خودکار و غافلگیرکننده روضه‌های اهل‌بیت (ع) را بشنوید و دلتان را با یادشان صفا دهید.",
        pillarHearing = "شنیدن روضه",
        pillarPeace = "آرامش دل",
        pillarRemembrance = "یاد اهل‌بیت",
        pillarAnytime = "روزی یک‌بار",
        guideFeaturesHeader = "راهنمای قابلیت‌ها و امکانات برنامه",
        guidePrayer = "«اللهم عجل لولیک الفرج»",
        guideFooterSlogan = "ساعت روضه — همراه همیشگی دل‌های عاشق",
        btnResetZoom = "بازگشت به اندازه اصلی",
        zoomGestureHint = "با دو انگشت می‌توانید بزرگ‌نمایی کنید",
        guideSections = listOf(
            GuideSectionItem(
                "طراحی سنتی آبی فیروزه‌ای و مینیمال",
                listOf(
                    "ترکیب رنگ اصیل آبی فیروزه‌ای و طلایی ایرانی",
                    "نقوش هندسی شمسه و حاشیه‌های آرامش‌بخش",
                    "پشتیبانی از حالت روشن و تاریک با خوانایی بالا",
                    "رابط کاربری راست‌به‌چپ (RTL) برای فارسی و عربی و چپ‌به‌راست (LTR) برای انگلیسی",
                    "آیکون لانچر اختصاصی با نماد ساعت و ضریح مطهر"
                )
            ),
            GuideSectionItem(
                "پخش تصادفی روزانه (فقط روزی یک‌بار)",
                listOf(
                    "انتخاب بازه دلخواه (ساعت شروع و پایان) یا چندین بازه فعال",
                    "تضمین اجرای خودکار حداکثر یک‌بار در هر روز تقویمی",
                    "پخش تصادفی و غافلگیرکننده بدون تکرار در همان روز"
                )
            ),
            GuideSectionItem(
                "هشدار پیش از پخش",
                listOf(
                    "اعلان اولویت‌بالا همراه با لرزش و آوای هشدار",
                    "دیالوگ هشدار درون‌برنامه‌ای با آمادگی دل",
                    "دکمه‌های انتخابی «قبول و ادامه پخش» یا «توقف پخش»",
                    "دکمه تست سریع جهت شنیدن آنی روضه بدون تغییر نوبت روزانه"
                )
            ),
            GuideSectionItem(
                "تکرار و میزان صدا",
                listOf(
                    "تکرار روزانه یا هفتگی طبق برنامه مدنظر شما",
                    "امکان انتخاب تک‌تک روزهای دلخواه هفته",
                    "اسلایدر تنظیم دقیق بلندی صدای پخش (از ۵٪ تا ۱۰۰٪)",
                    "اعمال مستقیم روی پخش‌کننده روضه"
                )
            ),
            GuideSectionItem(
                "مدیریت فهرست روضه‌ها",
                listOf(
                    "فهرست اختصاصی صوتی با چک‌باکس فعال/غیرفعال برای هر اثر",
                    "امکان گزینش روضه‌های مورد علاقه جهت شرکت در قرعه‌کشی پخش",
                    "فیلتر بر اساس همه، ضبط‌شده و بارگذاری‌شده و حذف آسان"
                )
            ),
            GuideSectionItem(
                "ضبط صدای روضه",
                listOf(
                    "ضبط مستقیم نوای دلخواه با میکروفون گوشی",
                    "نمایش تایمر زنده و طول مدت ضبط",
                    "امکان نام‌گذاری و ثبت نام مداح برای هر صوت ضبط‌شده"
                )
            ),
            GuideSectionItem(
                "بارگذاری فایل صوتی",
                listOf(
                    "افزودن فایل‌های صوتی دلخواه از حافظه گوشی",
                    "پشتیبانی از فرمت‌های رایج: MP3, M4A, WAV, OGG",
                    "کپی امن در حافظه داخلی اختصاصی نرم‌افزار"
                )
            ),
            GuideSectionItem(
                "ویجت صفحه اصلی (Home Widget)",
                listOf(
                    "نمایش وضعیت فعال یا غیرفعال بودن برنامه روی صفحه اصلی",
                    "نمایش بازه زمانی مشخص‌شده و عنوان فایل در حال پخش",
                    "کنترل سریع روشن/خاموش کردن برنامه بدون ورود به اپ",
                    "دکمه پخش یا توقف فوری روضه با یک لمس"
                )
            ),
            GuideSectionItem(
                "پشتیبانی از سه زبان و تنظیمات اختصاصی",
                listOf(
                    "تغییر آنی زبان برنامه میان فارسی، عربی و انگلیسی",
                    "مدیریت چندین بازه زمانی دلخواه با الگوهای آماده",
                    "امکان افزودن، ویرایش و حذف بازه‌های دلخواه",
                    "ذخیره‌سازی مطمئن در پایگاه‌داده محلی Room"
                )
            )
        )
    )

    private val ARABIC_STRINGS = AppStrings(
        appTitle = "ساعة الروضة",
        appSubtitle = "بضع دقائق يومياً، لنحيي بها قلوبنا...",
        statusActive = "البث اليومي (مرة واحدة) مفعّل",
        statusInactive = "البرنامج معطّل",
        btnQuickTest = "اختبار التنبيه",
        btnSettings = "إعدادات الفترات",
        btnGuide = "دليل التطبيق والملصق",
        btnBack = "رجوع",
        languageLabel = "لغة التطبيق",
        languageCardSubtitle = "اختيار لغة الواجهة واتجاه العرض",
        btnChangeLanguage = "تغيير اللغة",

        oncePerDayBadge = "مرة يومياً",
        oncePerDayNote = "يتم تشغيل الروضة تلقائياً مرة واحدة فقط في كل يوم محدد ضمن الفترة الزمنية.",
        playedTodayStatus = "تم تشغيل روضة اليوم؛ الموعد القادم لليوم المحدد التالي.",

        autoPlayTitle = "التشغيل التلقائي اليومي",
        autoPlaySubtitle = "اختيار عشوائي للروضة مرة واحدة يومياً",
        timeRangeCardTitle = "الفترة الزمنية للبث (من البدء حتى الانتهاء)",
        timeRangeCardSubtitle = "بث مرة واحدة يومياً في وقت مفاجئ",
        repeatTitle = "تكرار البث",
        repeatDaily = "تكرار يومي",
        repeatWeekly = "تكرار أسبوعي",
        selectedWeekdaysLabel = "أيام الأسبوع المختارة:",
        volumeTitle = "مستوى صوت البث",
        percentSymbol = "٪",
        btnOpenSettings = "صفحة الإعدادات والفترات الزمنية المخصصة",
        btnRecordVoice = "تسجيل صوتي",
        btnUploadAudio = "تحميل ملف صوتي",
        uploadFileShort = "تحميل ملف",
        recordVoiceShort = "تسجيل صوت",
        trackListTitle = "قائمة الروضات والتسجيلات الخاصة بك",
        ofWord = "من",
        inCycleSuffix = "في دورة البث",
        trackListEmptyTitle = "لم تقم بإضافة أي روضة بعد",
        trackListEmptyDesc = "للبث العشوائي اليومي في الأوقات المحددة، يرجى إضافة أو تسجيل أول ملف صوتي باستخدام الأزرار أعلاه.",
        emptyCategoryMessage = "لا توجد عناصر في هذا التصنيف.",
        filterAll = "الكل",
        filterRecorded = "المسجلة",
        filterUploaded = "المحمّلة",
        badgeDefault = "افتراضي",
        badgeRecorded = "تسجيل",
        badgeUploaded = "ملف صوتي",
        includedInRandomLabel = "ضمن دورة البث العشوائي",
        excludedFromRandomLabel = "مستبعد من البث العشوائي",
        nowPlayingBadge = "جارٍ التشغيل",
        playNow = "تشغيل",
        stopPlay = "إيقاف",
        deleteTrack = "حذف التسجيل",
        confirmDeleteTitle = "حذف الروضة",
        confirmDeleteMessage = "هل أنت متأكد من حذف هذا الملف الصوتي؟",
        deleteConfirmPermanentNote = "سيتم حذف هذا الملف الصوتي نهائياً من القائمة.",
        deleteConfirmBtn = "نعم، حذف",
        deleteCancelBtn = "إلغاء",

        emptyAlertTitle = "قائمة الروضات فارغة",
        emptyAlertBody = "للبث في الأوقات المحددة، يرجى إضافة ملف صوتي واحد على الأقل عبر زر التسجيل أو تحميل ملف.",
        btnGotIt = "حسناً",

        timeFromWord = "من الساعة",
        timeToWord = "إلى",
        timeUntilWord = "إلى",
        timePickerTitle = "ضبط الفترة الزمنية للبث العشوائي",
        timePickerStartLabel = "وقت البدء:",
        timePickerEndLabel = "وقت الانتهاء:",
        hourLabel = "ساعة",
        minuteLabel = "دقيقة",
        timePickerNote = "سيتم تشغيل روضة واحدة عشوائياً يومياً بعد التنبيه خلال هذه الفترة.",
        btnConfirmSave = "حفظ وتأكيد",

        daySaturday = "س",
        daySunday = "ح",
        dayMonday = "ن",
        dayTuesday = "ث",
        dayWednesday = "ر",
        dayThursday = "خ",
        dayFriday = "ج",
        weekdayChipNames = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"),

        alertTitle = "حان وقت الروضة",
        alertSubtitle = "البث التلقائي للروضة سيبدأ بعد قليل...",
        alertArrivedText = "لقد حان الموعد المحدد لبث الروضة.",
        alertNowPlayingText = "جارٍ تشغيل الملف الصوتي للروضة الآن...",
        alertHeartPrep = "هل أنت مستعد للاستماع وذكر أهل البيت (عليهم السلام)؟",
        btnPlayRowzeh = "تشغيل الروضة",
        btnAcceptContinue = "متابعة التشغيل",
        btnStopPlayback = "إيقاف التشغيل",
        btnDismiss = "إلغاء",
        btnPauseLabel = "إيقاف مؤقت",
        btnResumeLabel = "استئناف",
        btnFullStopLabel = "إيقاف كامل",

        recordDialogTitle = "تسجيل صوت الروضة",
        recordDialogSubtitle = "سجل المقطع الصوتي المرغوب باستخدام الميكروفون",
        recordingActiveText = "جارٍ تسجيل صوت الروضة...",
        btnStartRecord = "بدء التسجيل",
        btnStopRecord = "إيقاف التسجيل",
        btnStopAndSave = "إيقاف وحفظ",
        saveRecordedTitle = "حفظ الملف الصوتي المسجل",
        recordDurationPrefix = "مدة التسجيل:",
        defaultRecordedTitle = "روضة شخصية",
        defaultRecordedSpeaker = "تسجيل صوتي",
        inputTrackTitle = "عنوان الروضة",
        inputMaddah = "اسم الرادود أو الذاكر",
        btnSaveRecord = "حفظ في القائمة",
        btnAddToList = "إضافة للقائمة",
        btnCancelRecord = "إلغاء",

        toastRecordError = "تعذر بدء تسجيل الصوت",
        toastMicPermissionRequired = "مطلوب إذن الميكروفون لتسجيل الصوت",
        toastTrackDeleted = "تم حذف الروضة بنجاح",
        toastTrackAdded = "تمت إضافة التسجيل الصوتي إلى القائمة",
        toastSettingsSaved = "تم حفظ الإعدادات والفترات الزمنية بنجاح",
        toastIntervalDeleted = "تم حذف الفترة الزمنية",
        toastIntervalUpdated = "تم تحديث الفترة الزمنية",
        toastIntervalAdded = "تمت إضافة فترة زمنية جديدة",

        settingsTitle = "إعدادات الفترات الزمنية",
        settingsSubtitle = "إدارة الأوقات واللغة والجدول اليومي للروضة",
        settingsMasterTitle = "البث العشوائي اليومي للروضة",
        settingsActiveSubtitle = "مفعّل — مرة واحدة يومياً في الفترات المحددة",
        settingsInactiveSubtitle = "معطّل",
        nextSchedulePrefix = "موعد البث العشوائي القادم:",
        settingsGuideBannerTitle = "دليل وملصق ساعة الروضة",
        settingsGuideBannerDesc = "مشاهدة الملصق التوضيحي وشرح 9 ميزات للتطبيق",
        customIntervalsTitle = "الفترات الزمنية المخصصة",
        customIntervalsSubtitle = "يتم البث مرة واحدة فقط يومياً ضمن إحدى الفترات المفعّلة",
        btnAddInterval = "إضافة فترة جديدة",
        btnAddIntervalShort = "إضافة فترة",
        noIntervalsMessage = "لا توجد فترات زمنية مسجلة",
        btnAddFirstInterval = "إضافة أول فترة زمنية",
        repetitionPatternTitle = "نمط تكرار البرنامج",
        repeatDailyFull = "يومي (مرة باليوم)",
        repeatWeeklyFull = "أسبوعي (أيام محددة)",
        selectActiveDaysLabel = "اختيار الأيام المفعّلة:",
        volumeSettingTitle = "مستوى صوت البث",
        preAlertInfoBanner = "قبل البث التلقائي يظهر تنبيه «حان وقت الروضة» مع اهتزاز وإشعار صوتي. يتم التشغيل مرة واحدة فقط يومياً.",
        btnSaveAndReturn = "حفظ والعودة للرئيسية",
        presetsTitle = "نماذج سريعة:",
        presetDawn = "السحر والصباح",
        presetMorning = "الصباح والضحى",
        presetNoon = "الظهر والعصر",
        presetSunset = "الغروب والمساء",
        presetNight = "آخر الليل",
        dialogAddIntervalTitle = "إضافة فترة زمنية جديدة",
        dialogEditIntervalTitle = "تعديل الفترة الزمنية",
        defaultIntervalTitle = "فترة زمنية مخصصة",
        intervalLabelName = "عنوان الفترة الزمنية",
        intervalStartTime = "وقت البدء",
        intervalEndTime = "وقت الانتهاء",
        btnSave = "حفظ",
        btnSaveInterval = "حفظ الفترة",
        btnCancel = "إلغاء",
        btnEditIntervalDesc = "تعديل الفترة",
        btnDeleteIntervalDesc = "حذف الفترة",
        switchActive = "مفعّل",
        switchInactive = "معطّل",

        guideScreenTitle = "دليل وملصق ساعة الروضة",
        guidePosterTitle = "الملصق التعريفي الشامل",
        guidePosterBadge = "دليل توضيحي",
        guideZoomHint = "المس للتكبير والمشاهدة الكاملة",
        btnFullscreenPoster = "عرض الملصق بالشاشة الكاملة",
        guideSpiritualSlogan = "بضع دقائق يومياً، لنحيي بها قلوبنا...",
        guideSpiritualDesc = "تطبيق «ساعة الروضة» بتصميمه الأزرق الفيروزي الأصيل يساعدك على الاستماع إلى روضة واحدة يومياً في الأوقات التي تختارها بشكل تلقائي لتنوير القلب بذكر أهل البيت (ع).",
        pillarHearing = "سماع الروضة",
        pillarPeace = "طمأنينة القلب",
        pillarRemembrance = "ذكر أهل البيت",
        pillarAnytime = "مرة يومياً",
        guideFeaturesHeader = "دليل ميزات وإمكانيات التطبيق",
        guidePrayer = "«اللهم عجل لوليك الفرج»",
        guideFooterSlogan = "ساعة الروضة — الرفيق الدائم للقلوب العاشقة",
        btnResetZoom = "العودة للحجم الأصلي",
        zoomGestureHint = "يمكنك التكبير بإصبعين",
        guideSections = listOf(
            GuideSectionItem(
                "تصميم فيروزي أزرق تراثي وبسيط",
                listOf(
                    "تناسق لوني بين الأزرق الفيروزي والذهبي الأصيل",
                    "زخارف هندسية إسلامية مريحة للنظر",
                    "دعم كامل للوضع الفاتح والداكن",
                    "دعم اتجاه RTL للفارسية والعربية وLTR للإنجليزية",
                    "أيقونة خاصة مستوحاة من الساعة والضريح الشريف"
                )
            ),
            GuideSectionItem(
                "بث عشوائي يومي (مرة واحدة فقط)",
                listOf(
                    "اختيار الفترة المرغوبة أو عدة فترات مفعّلة",
                    "ضمان تشغيل تلقائي واحد فقط في كل يوم",
                    "بث عشوائي ومفاجئ دون تكرار في نفس اليوم"
                )
            ),
            GuideSectionItem(
                "تنبيه مسبق قبل البث",
                listOf(
                    "إشعار ذو أولوية قصوى مصحوب باهتزاز وصوت تنبيه",
                    "نافذة تنبيه تفاعلية داخل التطبيق لإعداد القلب",
                    "أزرار اختيار المتابعة أو الإيقاف عند عدم توفر الظروف",
                    "زر اختبار سريع دون التأثير على جدول اليوم"
                )
            ),
            GuideSectionItem(
                "التكرار ومستوى الصوت",
                listOf(
                    "تكرار يومي أو أسبوعي حسب جدولك الخاص",
                    "إمكانية تحديد كل يوم من أيام الأسبوع بشكل مستقل",
                    "شريط تمرير دقيق للتحكم بمستوى الصوت (من 5% إلى 100%)",
                    "تطبيق فوري على مشغل الصوت"
                )
            ),
            GuideSectionItem(
                "إدارة قائمة الروضات",
                listOf(
                    "قائمة صوتية مخصصة مع خيار تفعيل/تعطيل لكل تسجيل",
                    "إمكانية اختيار المقاطع المفضلة للدخول في قرعة البث",
                    "تصفية حسب الكل والمسجلة والمحمّلة"
                )
            ),
            GuideSectionItem(
                "تسجيل صوت الروضة",
                listOf(
                    "تسجيل صوتي مباشر بميكروفون الهاتف",
                    "عرض مؤقت زمني ومدة التسجيل بدقة",
                    "إمكانية تسمية التسجيل وتدوين اسم الرادود"
                )
            ),
            GuideSectionItem(
                "تحميل الملفات الصوتية",
                listOf(
                    "إضافة ملفات صوتية من ذاكرة الهاتف",
                    "دعم الصيغ الشائعة: MP3, M4A, WAV, OGG",
                    "نسخ آمن إلى الذاكرة الداخلية للتطبيق"
                )
            ),
            GuideSectionItem(
                "أداة الشاشة الرئيسية (Widget)",
                listOf(
                    "عرض حالة تفعيل أو تعطيل البرنامج على الشاشة الرئيسية",
                    "عرض الفترة الزمنية وعنوان المقطع الحالي",
                    "تحكم سريع بالتشغيل/الإيقاف دون فتح التطبيق",
                    "زر تشغيل أو إيقاف فوري بلمسة واحدة"
                )
            ),
            GuideSectionItem(
                "ثلاث لغات وفترات متعددة",
                listOf(
                    "تبديل فوري بين الفارسية والعربية والإنجليزية",
                    "إدارة فترات زمنية متعددة مع نماذج جاهزة",
                    "إضافة وتعديل وحذف الفترات بسهولة",
                    "تخزين دائم في قاعدة البيانات المحلية (Room)"
                )
            )
        )
    )

    private val ENGLISH_STRINGS = AppStrings(
        appTitle = "Rowzeh Clock",
        appSubtitle = "A few minutes a day to enliven our hearts...",
        statusActive = "Daily playback (once a day) active",
        statusInactive = "Program is disabled",
        btnQuickTest = "Test Alert",
        btnSettings = "Interval Settings",
        btnGuide = "Guide & Poster",
        btnBack = "Back",
        languageLabel = "App Language",
        languageCardSubtitle = "Choose display language and text direction",
        btnChangeLanguage = "Change Language",

        oncePerDayBadge = "Once a day",
        oncePerDayNote = "Rowzeh plays automatically only once per eligible day within your configured time window.",
        playedTodayStatus = "Today's Rowzeh has played; next alarm is set for the next eligible day.",

        autoPlayTitle = "Daily Automatic Playback",
        autoPlaySubtitle = "Plays one random recitation per day in the set window",
        timeRangeCardTitle = "Playback Window (Start to End)",
        timeRangeCardSubtitle = "One surprise playback per day in this range",
        repeatTitle = "Repetition Schedule",
        repeatDaily = "Daily",
        repeatWeekly = "Weekly",
        selectedWeekdaysLabel = "Selected weekdays:",
        volumeTitle = "Playback Volume",
        percentSymbol = "%",
        btnOpenSettings = "Settings & Custom Time Intervals",
        btnRecordVoice = "Record Voice",
        btnUploadAudio = "Upload Audio",
        uploadFileShort = "Upload File",
        recordVoiceShort = "Record",
        trackListTitle = "Your Audio Tracks",
        ofWord = "of",
        inCycleSuffix = "in rotation",
        trackListEmptyTitle = "No audio tracks added yet",
        trackListEmptyDesc = "To enable daily surprise playback, please record or upload your first audio track using the buttons below.",
        emptyCategoryMessage = "No tracks found in this category.",
        filterAll = "All",
        filterRecorded = "Recorded",
        filterUploaded = "Uploaded",
        badgeDefault = "Default",
        badgeRecorded = "Recorded",
        badgeUploaded = "Audio File",
        includedInRandomLabel = "Included in random rotation",
        excludedFromRandomLabel = "Excluded from random rotation",
        nowPlayingBadge = "Playing",
        playNow = "Play",
        stopPlay = "Stop",
        deleteTrack = "Delete Track",
        confirmDeleteTitle = "Delete Track",
        confirmDeleteMessage = "Are you sure you want to remove this track?",
        deleteConfirmPermanentNote = "This audio file will be permanently removed from your list.",
        deleteConfirmBtn = "Delete",
        deleteCancelBtn = "Cancel",

        emptyAlertTitle = "Track List is Empty",
        emptyAlertBody = "To enable scheduled daily playback, please add at least one track using Record Voice or Upload Audio.",
        btnGotIt = "Got it",

        timeFromWord = "From",
        timeToWord = "to",
        timeUntilWord = "to",
        timePickerTitle = "Set Random Playback Window",
        timePickerStartLabel = "Start time:",
        timePickerEndLabel = "End time:",
        hourLabel = "Hour",
        minuteLabel = "Min",
        timePickerNote = "One random recitation will play per day after an alert during this window.",
        btnConfirmSave = "Save Window",

        daySaturday = "Sa",
        daySunday = "Su",
        dayMonday = "Mo",
        dayTuesday = "Tu",
        dayWednesday = "We",
        dayThursday = "Th",
        dayFriday = "Fr",
        weekdayChipNames = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri"),

        alertTitle = "Time for Rowzeh",
        alertSubtitle = "Spiritual audio track will play momentarily...",
        alertArrivedText = "The scheduled time for Rowzeh has arrived.",
        alertNowPlayingText = "Playing audio track now...",
        alertHeartPrep = "Ready for a peaceful moment of remembrance?",
        btnPlayRowzeh = "Play Rowzeh",
        btnAcceptContinue = "Continue Playing",
        btnStopPlayback = "Stop Playback",
        btnDismiss = "Dismiss",
        btnPauseLabel = "Pause",
        btnResumeLabel = "Resume",
        btnFullStopLabel = "Stop",

        recordDialogTitle = "Record Voice",
        recordDialogSubtitle = "Record recitation using your device microphone",
        recordingActiveText = "Recording audio...",
        btnStartRecord = "Start Recording",
        btnStopRecord = "Stop Recording",
        btnStopAndSave = "Stop & Save",
        saveRecordedTitle = "Save Recorded Audio",
        recordDurationPrefix = "Duration:",
        defaultRecordedTitle = "Personal Rowzeh",
        defaultRecordedSpeaker = "Recorded Voice",
        inputTrackTitle = "Track title",
        inputMaddah = "Reciter / Maddah",
        btnSaveRecord = "Save to List",
        btnAddToList = "Add to List",
        btnCancelRecord = "Cancel",

        toastRecordError = "Failed to start recording",
        toastMicPermissionRequired = "Microphone permission is required to record",
        toastTrackDeleted = "Track deleted successfully",
        toastTrackAdded = "Recorded track added to list",
        toastSettingsSaved = "Settings and intervals saved",
        toastIntervalDeleted = "Time interval deleted",
        toastIntervalUpdated = "Time interval updated",
        toastIntervalAdded = "New time interval added",

        settingsTitle = "Time Intervals & Settings",
        settingsSubtitle = "Manage schedule, language, and daily Rowzeh",
        settingsMasterTitle = "Daily Random Playback",
        settingsActiveSubtitle = "Active — once per day within configured windows",
        settingsInactiveSubtitle = "Disabled",
        nextSchedulePrefix = "Next scheduled Rowzeh:",
        settingsGuideBannerTitle = "Rowzeh Clock Guide & Poster",
        settingsGuideBannerDesc = "View visual poster and guide for 9 app features",
        customIntervalsTitle = "Custom Time Intervals",
        customIntervalsSubtitle = "Plays only once per day across active intervals",
        btnAddInterval = "Add New Interval",
        btnAddIntervalShort = "Add",
        noIntervalsMessage = "No time intervals configured yet",
        btnAddFirstInterval = "Add First Interval",
        repetitionPatternTitle = "Repetition Pattern",
        repeatDailyFull = "Daily (once a day)",
        repeatWeeklyFull = "Weekly (selected days)",
        selectActiveDaysLabel = "Select active days:",
        volumeSettingTitle = "Playback Volume",
        preAlertInfoBanner = "Before automatic playback, a 'Time for Rowzeh' alert with vibration and sound appears. Scheduled playback runs strictly once per day.",
        btnSaveAndReturn = "Save & Return Home",
        presetsTitle = "Quick Presets:",
        presetDawn = "Dawn & Early Morning",
        presetMorning = "Morning",
        presetNoon = "Noon & Afternoon",
        presetSunset = "Sunset & Evening",
        presetNight = "Late Night",
        dialogAddIntervalTitle = "Add Custom Interval",
        dialogEditIntervalTitle = "Edit Time Interval",
        defaultIntervalTitle = "Custom Interval",
        intervalLabelName = "Interval title",
        intervalStartTime = "Start time",
        intervalEndTime = "End time",
        btnSave = "Save",
        btnSaveInterval = "Save Interval",
        btnCancel = "Cancel",
        btnEditIntervalDesc = "Edit interval",
        btnDeleteIntervalDesc = "Delete interval",
        switchActive = "Active",
        switchInactive = "Inactive",

        guideScreenTitle = "Rowzeh Clock Guide & Poster",
        guidePosterTitle = "Comprehensive Introductory Poster",
        guidePosterBadge = "Visual Guide",
        guideZoomHint = "Tap to enlarge and view full poster",
        btnFullscreenPoster = "View Full Screen Poster",
        guideSpiritualSlogan = "A few minutes a day to enliven our hearts...",
        guideSpiritualDesc = "'Rowzeh Clock' features a serene turquoise blue design and helps you listen to one random recitation per day within your chosen hours to bring peace to your heart.",
        pillarHearing = "Listening",
        pillarPeace = "Tranquility",
        pillarRemembrance = "Remembrance",
        pillarAnytime = "Once a Day",
        guideFeaturesHeader = "Application Features & Overview",
        guidePrayer = "«O Allah, hasten the reappearance of Your Guardian»",
        guideFooterSlogan = "Rowzeh Clock — Constant Companion for Devoted Hearts",
        btnResetZoom = "Reset Zoom",
        zoomGestureHint = "Pinch with two fingers to zoom",
        guideSections = listOf(
            GuideSectionItem(
                "Turquoise Blue Traditional Design",
                listOf(
                    "Authentic Persian turquoise blue and gold palette",
                    "Serene Islamic geometric motifs and Shamseh dividers",
                    "Clean support for both light and dark modes",
                    "RTL support for Persian/Arabic and LTR for English",
                    "Custom launcher icon inspired by holy shrine and clock"
                )
            ),
            GuideSectionItem(
                "Daily Random Playback (Once per Day)",
                listOf(
                    "Choose custom start/end window or multiple intervals",
                    "Strictly enforces at most one scheduled playback per day",
                    "Surprise random timing without repeats on the same day"
                )
            ),
            GuideSectionItem(
                "Pre-Playback Alert Notice",
                listOf(
                    "High-priority notification with vibration and chime",
                    "In-app alert dialog for mindful preparation",
                    "Continue or Stop options right inside the dialog",
                    "Quick Test button without affecting the daily schedule"
                )
            ),
            GuideSectionItem(
                "Repetition & Volume Control",
                listOf(
                    "Daily or weekly repeat schedules",
                    "Select individual days from Saturday to Friday",
                    "Precise volume slider (5% to 100%)",
                    "Directly applied to the audio player"
                )
            ),
            GuideSectionItem(
                "Track List Management",
                listOf(
                    "Dedicated audio list with include/exclude checkboxes",
                    "Pick favorites to enter the random daily rotation",
                    "Filter by All, Recorded, or Uploaded tracks"
                )
            ),
            GuideSectionItem(
                "Voice Recording",
                listOf(
                    "Record recitations directly with your device microphone",
                    "Live timer display and duration tracking",
                    "Label each track with title and reciter name"
                )
            ),
            GuideSectionItem(
                "Audio File Upload",
                listOf(
                    "Import audio files from your device storage",
                    "Supports common formats: MP3, M4A, WAV, OGG",
                    "Safely copied into app private internal storage"
                )
            ),
            GuideSectionItem(
                "Home Screen Widget",
                listOf(
                    "View schedule status directly on your home screen",
                    "Shows active window and currently playing track",
                    "Toggle schedule on/off without opening the app",
                    "One-tap play or stop button"
                )
            ),
            GuideSectionItem(
                "Three Languages & Custom Intervals",
                listOf(
                    "Instant switching between Persian, Arabic, and English",
                    "Manage multiple custom intervals with quick presets",
                    "Add, edit, or delete intervals effortlessly",
                    "Persistent local storage powered by Room Database"
                )
            )
        )
    )
}
