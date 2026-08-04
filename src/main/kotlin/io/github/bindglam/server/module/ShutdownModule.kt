package io.github.bindglam.server.module

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.compatibility.placeholderapi.setPlaceholders
import io.github.bindglam.server.event.ShutdownScheduledEvent
import io.github.bindglam.server.manager.ModuleManager
import io.github.bindglam.server.util.logger
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.title.Title
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import org.bukkit.event.server.ServerCommandEvent
import java.time.Duration

class ShutdownModule : Module, Listener {
    override val name = "shutdown"

    private var defaultDelay = 60L
    private var titleScheduledTitle = ""
    private var titleScheduledSubtitle = ""
    private var titleCancelledTitle = ""
    private var titleCancelledSubtitle = ""
    private var messageAnnounceScheduled = ""
    private var messageAnnounceCancelled = ""
    private var messageKick = ""

    private var shutdownScheduled = false
    private var shutdownTask: ScheduledTask? = null

    private fun loadConfig(config: ConfigurationSection) {
        defaultDelay = config.getLong("default-delay")
        titleScheduledTitle = config.getString("title.scheduled.title")!!
        titleScheduledSubtitle = config.getString("title.scheduled.subtitle")!!
        titleCancelledTitle = config.getString("title.cancelled.title")!!
        titleCancelledSubtitle = config.getString("title.cancelled.subtitle")!!
        messageAnnounceScheduled = config.getString("message.announce.scheduled")!!
        messageAnnounceCancelled = config.getString("message.announce.cancelled")!!
        messageKick = config.getString("message.kick")!!
    }

    override fun start(plugin: AdvancedServer, config: ConfigurationSection, commands: CommandList) {
        loadConfig(config)

        Bukkit.getPluginManager().registerEvents(this, plugin)

        commands.addCommand(Commands.literal("shutdown")
            .requires { source -> source.sender.hasPermission("advancedserver.admin") }
            .then(Commands.argument("time", IntegerArgumentType.integer(1))
                .executes { ctx ->
                    val time = IntegerArgumentType.getInteger(ctx, "time")

                    if(shutdownScheduled)
                        cancelShutdown()
                    else
                        shutdown(time.toLong())

                    return@executes Command.SINGLE_SUCCESS
                })
            .executes { _ ->
                if(shutdownScheduled)
                    cancelShutdown()
                else
                    shutdown(defaultDelay)

                return@executes Command.SINGLE_SUCCESS
            }
            .build()
        )
    }

    override fun end(plugin: AdvancedServer, config: ConfigurationSection) {
    }

    override fun reload(plugin: AdvancedServer, config: ConfigurationSection) {
        loadConfig(config)
    }

    @EventHandler
    fun PlayerCommandPreprocessEvent.onStopCommand() {
        if(message == "/stop" && player.hasPermission("advancedserver.admin")) {
            isCancelled = true

            if(shutdownScheduled)
                cancelShutdown()
            else
                shutdown(defaultDelay)
        }
    }

    @EventHandler
    fun ServerCommandEvent.onStopCommand() {
        if(command == "stop") {
            isCancelled = true

            if(shutdownScheduled)
                cancelShutdown()
            else
                shutdown(defaultDelay)
        }
    }

    fun shutdown(time: Long) {
        if(shutdownScheduled)
            return
        if(time <= 0)
            error("Time should be greater than zero")

        shutdownScheduled = true

        logger.warning("The server is scheduled to shut down in $time seconds.")

        ModuleManager.getModule(AnnouncementModule::class.java)
            ?.announce(messageAnnounceScheduled.replace("{time}", time.toString()))

        Bukkit.getOnlinePlayers().forEach { player ->
            player.showTitle(Title.title(
                MiniMessage.miniMessage().deserialize(titleScheduledTitle.replace("{time}", time.toString()).setPlaceholders(player)),
                MiniMessage.miniMessage().deserialize(titleScheduledSubtitle.replace("{time}", time.toString()).setPlaceholders(player)),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(5), Duration.ofMillis(500))
            ))
        }

        shutdownTask?.cancel()
        shutdownTask = Bukkit.getGlobalRegionScheduler().runDelayed(AdvancedServer.instance, { _ ->
            if(!shutdownScheduled)
                return@runDelayed

            Bukkit.getOnlinePlayers().forEach { player ->
                player.kick(MiniMessage.miniMessage().deserialize(messageKick.setPlaceholders(player)))
            }

            Bukkit.getServer().shutdown()
        }, time*20L)

        ShutdownScheduledEvent(time).callEvent()
    }

    fun cancelShutdown() {
        if(!shutdownScheduled)
            return

        shutdownScheduled = false

        logger.info("The scheduled shutdown has been cancelled.")

        shutdownTask?.cancel()

        ModuleManager.getModule(AnnouncementModule::class.java)
            ?.announce(messageAnnounceCancelled)

        Bukkit.getOnlinePlayers().forEach { player ->
            player.showTitle(Title.title(
                MiniMessage.miniMessage().deserialize(titleCancelledTitle.setPlaceholders(player)),
                MiniMessage.miniMessage().deserialize(titleCancelledSubtitle.setPlaceholders(player)),
                Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(5), Duration.ofMillis(500))
            ))
        }
    }
}