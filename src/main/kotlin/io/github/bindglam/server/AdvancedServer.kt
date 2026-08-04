package io.github.bindglam.server

import com.mojang.brigadier.Command
import io.github.bindglam.database.SQLDatabase
import io.github.bindglam.database.SQLiteDatabase
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.manager.ModuleManager
import io.github.bindglam.server.util.BSTATS_PLUGIN_ID
import io.papermc.paper.command.brigadier.Commands
import net.kyori.adventure.text.Component
import org.bstats.bukkit.Metrics
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

class AdvancedServer : JavaPlugin() {
    companion object {
        private var _instance: AdvancedServer? = null
        @JvmStatic
        val instance: AdvancedServer
            get() = _instance ?: error("AdvancedServer instance is not ready!")
    }

    private val managers = listOf(ModuleManager)

    private var _database: SQLDatabase? = null
    val database: SQLDatabase
        get() = _database ?: error("Database is not initialized!")

    private var metrics: Metrics? = null

    override fun onEnable() {
        saveDefaultConfig()

        _instance = this

        _database = SQLiteDatabase(File(dataFolder, "database.db"), true, 1000)
            .also { it.start() }

        val commands = CommandList(this)
        registerCommands(commands)
        managers.forEach { manager -> manager.start(this, commands) }
        commands.registerAll()

        metrics = Metrics(this, BSTATS_PLUGIN_ID)
    }

    override fun onDisable() {
        managers.forEach { manager -> manager.end(this) }

        _database?.stop()
        _database = null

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