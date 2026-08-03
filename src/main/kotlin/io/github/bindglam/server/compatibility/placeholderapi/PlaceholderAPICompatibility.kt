package io.github.bindglam.server.compatibility.placeholderapi

import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.compatibility.Compatibility
import io.github.bindglam.server.manager.CompatibilityManager
import me.clip.placeholderapi.PlaceholderAPI
import org.bukkit.entity.Player

class PlaceholderAPICompatibility : Compatibility {
    override val pluginName = "PlaceholderAPI"

    override fun start(plugin: AdvancedServer) {
    }

    override fun end(plugin: AdvancedServer) {
    }
}

fun String.setPlaceholders(player: Player?): String
    = if(CompatibilityManager.getCompatibility(PlaceholderAPICompatibility::class.java) != null)
        PlaceholderAPI.setPlaceholders(player, this)
    else
        this