package io.github.bindglam.server.manager

import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList

interface Managerial {
    fun start(plugin: AdvancedServer, commands: CommandList)

    fun end(plugin: AdvancedServer)

    fun reload(plugin: AdvancedServer) {
    }
}