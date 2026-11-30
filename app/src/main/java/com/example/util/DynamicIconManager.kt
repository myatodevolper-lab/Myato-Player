package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.example.R

data class AppIconOption(
    val id: String,
    val name: String,
    val character: String,
    val aliasName: String?, // null means standard MainActivity
    val iconMipmapRes: Int,
    val primaryColorHex: String
)

object DynamicIconManager {
    private const val TAG = "DynamicIconManager"
    private const val PREFS_NAME = "myatomusic_icon_prefs"
    private const val KEY_ACTIVE_ICON_ID = "active_icon_id"
    private const val KEY_AUTO_SYNC_THEME = "auto_sync_theme"

    val ALL_ICONS: List<AppIconOption> = listOf(
        AppIconOption("default", "Padrão MyatoMusic", "Logo Clássica", null, R.mipmap.ic_launcher, "#E50914"),
        AppIconOption("the_boxer", "The Boxer", "Yu", "com.example.MainActivityAlias_TheBoxer", R.mipmap.ic_launcher_the_boxer, "#E50914"),
        AppIconOption("solo_leveling", "Solo Leveling", "Sung Jin-Woo", "com.example.MainActivityAlias_SoloLeveling", R.mipmap.ic_launcher_solo_leveling, "#4D7CFF"),
        AppIconOption("jujutsu_kaisen", "Jujutsu Kaisen", "Gojo & Sukuna", "com.example.MainActivityAlias_JujutsuKaisen", R.mipmap.ic_launcher_jujutsu_kaisen, "#8A2BE2"),
        AppIconOption("demon_slayer", "Demon Slayer", "Tanjiro", "com.example.MainActivityAlias_DemonSlayer", R.mipmap.ic_launcher_demon_slayer, "#00C853"),
        AppIconOption("attack_on_titan", "Attack on Titan", "Eren Yeager", "com.example.MainActivityAlias_AttackOnTitan", R.mipmap.ic_launcher_attack_on_titan, "#2E7D32"),
        AppIconOption("naruto", "Naruto", "Naruto Uzumaki", "com.example.MainActivityAlias_Naruto", R.mipmap.ic_launcher_naruto, "#FF6D00"),
        AppIconOption("one_piece", "One Piece", "Monkey D. Luffy", "com.example.MainActivityAlias_OnePiece", R.mipmap.ic_launcher_one_piece, "#D50000"),
        AppIconOption("bleach", "Bleach", "Ichigo Kurosaki", "com.example.MainActivityAlias_Bleach", R.mipmap.ic_launcher_bleach, "#FF5722"),
        AppIconOption("chainsaw_man", "Chainsaw Man", "Denji", "com.example.MainActivityAlias_ChainsawMan", R.mipmap.ic_launcher_chainsaw_man, "#FF3D00"),
        AppIconOption("dragon_ball", "Dragon Ball", "Son Goku", "com.example.MainActivityAlias_DragonBall", R.mipmap.ic_launcher_dragon_ball, "#FF9100"),
        AppIconOption("death_note", "Death Note", "Light Yagami", "com.example.MainActivityAlias_DeathNote", R.mipmap.ic_launcher_death_note, "#B71C1C"),
        AppIconOption("hunter_x_hunter", "Hunter x Hunter", "Gon & Killua", "com.example.MainActivityAlias_HunterXHunter", R.mipmap.ic_launcher_hunter_x_hunter, "#2E7D32"),
        AppIconOption("frieren", "Frieren", "Frieren", "com.example.MainActivityAlias_Frieren", R.mipmap.ic_launcher_frieren, "#009688"),
        AppIconOption("my_hero_academia", "My Hero Academia", "Deku", "com.example.MainActivityAlias_MyHeroAcademia", R.mipmap.ic_launcher_my_hero_academia, "#00897B"),
        AppIconOption("tokyo_ghoul", "Tokyo Ghoul", "Ken Kaneki", "com.example.MainActivityAlias_TokyoGhoul", R.mipmap.ic_launcher_tokyo_ghoul, "#C2185B"),
        AppIconOption("one_punch_man", "One Punch Man", "Saitama", "com.example.MainActivityAlias_OnePunchMan", R.mipmap.ic_launcher_one_punch_man, "#FFB300"),
        AppIconOption("blue_lock", "Blue Lock", "Yoichi Isagi", "com.example.MainActivityAlias_BlueLock", R.mipmap.ic_launcher_blue_lock, "#00B0FF"),
        AppIconOption("black_clover", "Black Clover", "Asta", "com.example.MainActivityAlias_BlackClover", R.mipmap.ic_launcher_black_clover, "#C62828"),
        AppIconOption("ranma_half", "Ranma ½", "Ranma Saotome", "com.example.MainActivityAlias_Ranma", R.mipmap.ic_launcher_ranma, "#E91E63"),
        AppIconOption("apothecary_diaries", "Apothecary Diaries", "Maomao", "com.example.MainActivityAlias_ApothecaryDiaries", R.mipmap.ic_launcher_apothecary_diaries, "#43A047")
    )

    fun getCurrentActiveIconId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACTIVE_ICON_ID, "the_boxer") ?: "the_boxer"
    }

    fun isAutoSyncEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_SYNC_THEME, true)
    }

    fun setAutoSyncEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_AUTO_SYNC_THEME, enabled).apply()
    }

    /**
     * Applies the requested icon dynamically by enabling its Activity-Alias
     * and disabling all other aliases with PackageManager.DONT_KILL_APP
     */
    fun applyAppIcon(context: Context, targetIconId: String): Boolean {
        val targetOption = ALL_ICONS.find { it.id == targetIconId } ?: ALL_ICONS.first()
        val pm = context.packageManager
        val packageName = context.packageName

        try {
            val mainActivityComponent = ComponentName(packageName, "com.example.MainActivity")

            if (targetOption.aliasName == null) {
                // Enable default MainActivity, disable all aliases
                pm.setComponentEnabledSetting(
                    mainActivityComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
                for (icon in ALL_ICONS) {
                    if (icon.aliasName != null) {
                        pm.setComponentEnabledSetting(
                            ComponentName(packageName, icon.aliasName),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                        )
                    }
                }
            } else {
                // Enable target alias
                val targetAliasComponent = ComponentName(packageName, targetOption.aliasName)
                pm.setComponentEnabledSetting(
                    targetAliasComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )

                // Disable MainActivity
                pm.setComponentEnabledSetting(
                    mainActivityComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )

                // Disable all other aliases
                for (icon in ALL_ICONS) {
                    if (icon.aliasName != null && icon.aliasName != targetOption.aliasName) {
                        pm.setComponentEnabledSetting(
                            ComponentName(packageName, icon.aliasName),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                        )
                    }
                }
            }

            // Save preference
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_ACTIVE_ICON_ID, targetOption.id).apply()
            Log.i(TAG, "Successfully activated app icon: ${targetOption.name}")
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply dynamic icon for ${targetOption.name}", e)
            return false
        }
    }

    fun getIconOptionById(id: String): AppIconOption {
        return ALL_ICONS.find { it.id == id } ?: ALL_ICONS.first()
    }
}
