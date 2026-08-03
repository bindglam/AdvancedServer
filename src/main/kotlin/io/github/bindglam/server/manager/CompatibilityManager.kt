package io.github.bindglam.server.manager

import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.compatibility.Compatibility
import io.github.bindglam.server.compatibility.placeholderapi.PlaceholderAPICompatibility
import org.bukkit.Bukkit

object CompatibilityManager : Managerial {
    private val compatibilityList = listOf(PlaceholderAPICompatibility())
    private val enabledCompatibilityList = arrayListOf<Compatibility>()

    override fun start(plugin: AdvancedServer, commands: CommandList) {
        compatibilityList.forEach { compat ->
            if(Bukkit.getPluginManager().isPluginEnabled(compat.pluginName)) {
                plugin.logger.info("Hooked ${compat.pluginName}")

                compat.start(plugin)

                enabledCompatibilityList += compat
            }
        }
    }

    override fun end(plugin: AdvancedServer) {
        enabledCompatibilityList.forEach { compat -> compat.end(plugin) }
    }

    fun <T : Compatibility> getCompatibility(type: Class<T>): Compatibility?
        = enabledCompatibilityList.filterIsInstance(type).firstOrNull()
}