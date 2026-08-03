package io.github.bindglam.server.command

import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin

class CommandList(private val plugin: JavaPlugin) {
    private val list = arrayListOf<LiteralCommandNode<CommandSourceStack>>()

    private var registered = false

    fun addCommand(command: LiteralCommandNode<CommandSourceStack>) {
        list.add(command)
    }

    fun registerAll() {
        if(registered)
            error("Already registered!")

        registered = true

        plugin.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { commands ->
            list.forEach { command -> commands.registrar().register(command) }
        }
    }
}