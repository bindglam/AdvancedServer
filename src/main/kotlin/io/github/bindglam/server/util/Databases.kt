package io.github.bindglam.server.util

import io.github.bindglam.database.Database
import io.github.bindglam.database.ResourceConsumer
import io.github.bindglam.server.AdvancedServer
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

fun <R, E : Exception> Database<R, E>.getResourceAsync(plugin: JavaPlugin, consumer: ResourceConsumer<R, E>) {
    Bukkit.getAsyncScheduler().runNow(plugin) { getResource(consumer) }
}

fun <R, E : Exception> Database<R, E>.getResourceAsync(consumer: ResourceConsumer<R, E>) {
    getResourceAsync(AdvancedServer.instance, consumer)
}