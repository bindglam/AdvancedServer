package io.github.bindglam.server.event

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.time.LocalDateTime
import java.util.UUID

class PlayerBanEvent(val playerUUID: UUID, val reason: String, val expireAt: LocalDateTime?) : Event() {
    companion object {
        private val handlers = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlers
    }

    val player: OfflinePlayer
        get() = Bukkit.getOfflinePlayer(playerUUID)

    override fun getHandlers(): HandlerList  = PlayerBanEvent.handlers
}