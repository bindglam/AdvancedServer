package io.github.bindglam.server.event

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.util.UUID

class PlayerPardonEvent(val playerUUID: UUID) : Event() {
    companion object {
        private val handlers = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlers
    }

    val player: OfflinePlayer
        get() = Bukkit.getOfflinePlayer(playerUUID)

    override fun getHandlers(): HandlerList  = PlayerPardonEvent.handlers
}