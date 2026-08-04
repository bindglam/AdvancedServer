package io.github.bindglam.server.event

import org.bukkit.event.Event
import org.bukkit.event.HandlerList

class AnnounceEvent(val message: String) : Event() {
    companion object {
        private val handlers = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlers
    }

    override fun getHandlers(): HandlerList  = AnnounceEvent.handlers
}