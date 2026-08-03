package io.github.bindglam.server.compatibility

import io.github.bindglam.server.AdvancedServer

interface Compatibility {
    val pluginName: String

    fun start(plugin: AdvancedServer)

    fun end(plugin: AdvancedServer)
}