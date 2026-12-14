package com.bluvo.azora

/**
 * ملف الإعدادات الوحيد للهوية وحقوق الملكية.
 * غيّر DEVELOPER_NAME هنا فقط وسيتحدث الاسم في كل الشاشات والإشعارات.
 */
object AppConfig {
    const val APP_NAME = "AZORA"
    const val DEVELOPER_NAME = "Ali"          // <-- اسم المطوّر القابل للتعديل
    const val COMPANY = "BLUVO"
    const val COPYRIGHT_YEAR = 2026

    const val DEVELOPED_BY = "Developed by $DEVELOPER_NAME"
    const val COPYRIGHT = "© $COPYRIGHT_YEAR $COMPANY. All Rights Reserved."

    /** مستويات تنبيه الحد اليومي (٪). */
    val LIMIT_LEVELS = listOf(50, 80, 90, 100)

    /** تطبيق «مرتفع الاستهلاك»: لا يقل عن هذا الحجم من بيانات الهاتف اليوم... */
    const val HEAVY_APP_MIN_BYTES = 100L * 1024 * 1024
    /** ...وأن تكون حصته من إجمالي بيانات الهاتف اليوم بهذه النسبة على الأقل. */
    const val HEAVY_APP_SHARE = 0.4

    const val DEFAULT_LIMIT_BYTES = 1024L * 1024 * 1024
    const val BACKGROUND_CHECK_MINUTES = 15L
}
