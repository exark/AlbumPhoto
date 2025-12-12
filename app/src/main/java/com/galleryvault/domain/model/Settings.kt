package com.galleryvault.domain.model

data class Settings(
    val trashFolderUri: String? = null,
    val trashAutoCleanupEnabled: Boolean = true,
    val trashCleanupDays: Int = 30,
    val gridColumnCount: Int = 3,
    val showMediaInfo: Boolean = true,
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val biometricEnabled: Boolean = true
)

enum class DarkMode {
    LIGHT,
    DARK,
    SYSTEM
}

enum class SortOrder {
    DATE_DESC,
    DATE_ASC,
    NAME_ASC,
    NAME_DESC,
    SIZE_DESC,
    SIZE_ASC
}
