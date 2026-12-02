package me.spartacus04.stackablecuring.config

import com.google.gson.annotations.SerializedName
import me.spartacus04.colosseum.config.ConfigField
import me.spartacus04.colosseum.config.FileBind
import me.spartacus04.stackablecuring.StackableCuring.Companion.INSTANCE

/**
 * Represents the settings for the plugin.
 *
 * @property VILLAGER_BLACKLIST The list of blacklisted villagers.
 * @property UNINSTALL_MODE Indicates if the uninstall mode is enabled.
 * @property CHECK_UPDATE Indicates if checking for updates is enabled.
 * @property ALLOW_METRICS Indicates if metrics are allowed.
 */
@Suppress("propertyName")
data class Config(
    @ConfigField(
        "villagerBlacklist",
        "The list of blacklisted villagers",
        "[]"
    )
    var VILLAGER_BLACKLIST: ArrayList<String> = ArrayList(),
    
    @ConfigField(
        "disablePricePenalty",
        "Indicates if the price penalty should be disabled",
        "true"
    )
    var DISABLE_PRICE_PENALTY: Boolean = true,


    @ConfigField(
        "uninstallMode",
        "If enabled, the plugin will revert all it's changes",
        "false"
    )
    var UNINSTALL_MODE: Boolean = false,

    @ConfigField(
        "updateCheck",
        "Allows the plugin to check for updates",
        "true"
    )
    var CHECK_UPDATE: Boolean = true,

    @ConfigField(
        "allowMetrics",
        "Allows the plugin to send metrics data",
        "true"
    )
    var ALLOW_METRICS: Boolean = true
) : FileBind("config.json", Config::class.java, INSTANCE) {
    @Suppress("unused")
    @SerializedName($$"$schema")
    private val schema = "https://raw.githubusercontent.com/spartacus04/StackableCuring/master/configSchema.json"
}
