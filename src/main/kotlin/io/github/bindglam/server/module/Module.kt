package io.github.bindglam.server.module

import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import org.bukkit.configuration.ConfigurationSection

interface Module {
    val name: String

    fun start(plugin: AdvancedServer, config: ConfigurationSection, commands: CommandList)

    fun end(plugin: AdvancedServer, config: ConfigurationSection)

    fun reload(plugin: AdvancedServer, config: ConfigurationSection) {
    }
}