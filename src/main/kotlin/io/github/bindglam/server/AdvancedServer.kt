package io.github.bindglam.server

import com.mojang.brigadier.Command
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.manager.ModuleManager
import io.papermc.paper.command.brigadier.Commands
import net.kyori.adventure.text.Component
import org.bukkit.plugin.java.JavaPlugin

class AdvancedServer : JavaPlugin() {
    companion object {
        private var _instance: AdvancedServer? = null
        @JvmStatic
        val instance: AdvancedServer
            get() = _instance ?: error("AdvancedServer instance is not ready!")
    }

    private val managers = listOf(ModuleManager)

    override fun onEnable() {
        saveDefaultConfig()

        _instance = this

        val commands = CommandList(this)
        registerCommands(commands)
        managers.forEach { manager -> manager.start(this, commands) }
        commands.registerAll()
    }

    override fun onDisable() {
        managers.forEach { manager -> manager.end(this) }

        _instance = null
    }

    private fun registerCommands(commands: CommandList) {
        commands.addCommand(Commands.literal("advancedserver")
            .then(Commands.literal("reload")
                .executes { ctx ->
                    val sender = ctx.source.sender

                    sender.sendMessage(Component.text("Reloading..."))
                    reloadConfig()
                    managers.forEach { manager -> manager.reload(this) }
                    sender.sendMessage(Component.text("Successfully reloaded"))

                    return@executes Command.SINGLE_SUCCESS
                })
            .build())
    }
}