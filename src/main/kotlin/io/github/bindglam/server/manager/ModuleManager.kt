package io.github.bindglam.server.manager

import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.module.*
import org.bukkit.configuration.ConfigurationSection
import java.io.File

object ModuleManager : Managerial {
    private val modules = listOf(AnnouncementModule(), ShutdownModule(), BanModule())
    private val enabledModules = arrayListOf<Module>()

    override fun start(plugin: AdvancedServer, commands: CommandList) {
        plugin.logger.info("Loading modules...")

        modules.forEach { module ->
            val moduleConfig = module.getConfig(plugin)

            if(moduleConfig.getBoolean("enabled")){
                module.start(
                    plugin,
                    module.getConfig(plugin),
                    commands
                )

                enabledModules += module
            }
        }

        plugin.logger.info("${enabledModules.size} modules loaded")
    }

    override fun end(plugin: AdvancedServer) {
        plugin.logger.info("Disposing modules...")

        enabledModules.forEach { module -> module.end(
            plugin,
            module.getConfig(plugin)
        ) }
        enabledModules.clear()
    }

    override fun reload(plugin: AdvancedServer) {
        plugin.logger.info("Reloading modules...")

        enabledModules.forEach { module -> module.reload(
            plugin,
            module.getConfig(plugin)
        ) }

        plugin.logger.info("Successfully reloaded modules")
    }

    fun <T : Module> getModule(clazz: Class<T>): T?
        = enabledModules.filterIsInstance(clazz).firstOrNull()

    private fun Module.getConfig(plugin: AdvancedServer): ConfigurationSection
        = plugin.config.getConfigurationSection(name) ?: error("Module configuration not found!")
}