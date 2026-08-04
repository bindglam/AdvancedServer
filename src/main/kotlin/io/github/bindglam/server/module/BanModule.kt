package io.github.bindglam.server.module

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.event.PlayerBanEvent
import io.github.bindglam.server.event.PlayerPardonEvent
import io.github.bindglam.server.util.getResourceAsync
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.command.brigadier.argument.ArgumentTypes.player
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.event.player.PlayerKickEvent
import java.sql.Timestamp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.use

class BanModule : Module, Listener {
    companion object {
        private const val TABLE_NAME = "advserver_banned_players"
    }

    override val name = "ban"

    private var messageTemplate = ""

    val bannedPlayers = ConcurrentHashMap<UUID, BannedPlayer>()

    private fun loadConfig(config: ConfigurationSection) {
        messageTemplate = config.getString("message-template")!!
    }

    override fun start(plugin: AdvancedServer, config: ConfigurationSection, commands: CommandList) {
        loadConfig(config)

        Bukkit.getPluginManager().registerEvents(this, plugin)

        commands.addCommand(Commands.literal("ban")
            .requires { source -> source.sender.hasPermission("advancedserver.admin") }
            .then(Commands.argument("player", ArgumentTypes.playerProfiles())
                .then(Commands.argument("reason", StringArgumentType.string())
                    .then(Commands.argument("duration_days", IntegerArgumentType.integer(0))
                        .then(Commands.argument("duration_hours", IntegerArgumentType.integer(0, 24))
                            .then(Commands.argument("duration_minutes", IntegerArgumentType.integer(0, 60))
                                .executes { ctx ->
                                    val playerResolver = ctx.getArgument("player", PlayerProfileListResolver::class.java)
                                    val player = playerResolver.resolve(ctx.source).first()
                                    val reason = ctx.getArgument("reason", String::class.java)
                                    val durationDays = ctx.getArgument("duration_days", Int::class.java)
                                    val durationHours = ctx.getArgument("duration_hours", Int::class.java)
                                    val durationMinutes = ctx.getArgument("duration_minutes", Int::class.java)

                                    val expireAt = LocalDateTime.now()
                                        .plusDays(durationDays.toLong())
                                        .plusHours(durationHours.toLong())
                                        .plusMinutes(durationMinutes.toLong())
                                    ban(player.id!!, reason, expireAt)

                                    ctx.source.sender.sendMessage(Component.text("Successfully banned the player (Expires At: ${expireAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))})").color(NamedTextColor.YELLOW))

                                    return@executes Command.SINGLE_SUCCESS
                                })))
                    .executes { ctx ->
                        val playerResolver = ctx.getArgument("player", PlayerProfileListResolver::class.java)
                        val player = playerResolver.resolve(ctx.source).first()
                        val reason = ctx.getArgument("reason", String::class.java)

                        ban(player.id!!, reason, null)

                        ctx.source.sender.sendMessage(Component.text("Successfully banned the player permanently").color(NamedTextColor.YELLOW))

                        return@executes Command.SINGLE_SUCCESS
                    }))
            .build()
        )
        commands.addCommand(Commands.literal("pardon")
            .requires { source -> source.sender.hasPermission("advancedserver.admin") }
            .then(Commands.argument("player", ArgumentTypes.playerProfiles())
                .executes { ctx ->
                    val playerResolver = ctx.getArgument("player", PlayerProfileListResolver::class.java)
                    val player = playerResolver.resolve(ctx.source).first()

                    pardon(player.id!!)

                    ctx.source.sender.sendMessage(Component.text("Successfully pardoned the player").color(NamedTextColor.GREEN))

                    return@executes Command.SINGLE_SUCCESS
                })
            .build()
        )

        plugin.database.getResourceAsync { connection ->
            connection.createStatement().use { stmt ->
                stmt.execute("""CREATE TABLE IF NOT EXISTS $TABLE_NAME (uuid varchar(36) PRIMARY KEY NOT NULL, reason TEXT NOT NULL, expireAt DATETIME NULL)""")
            }

            connection.prepareStatement("""SELECT * FROM $TABLE_NAME""").use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        val uuid: UUID = UUID.fromString(rs.getString("uuid"))
                        val reason: String = rs.getString("reason")
                        val expireAt: LocalDateTime? = rs.getTimestamp("expireAt").toLocalDateTime()

                        bannedPlayers[uuid] = BannedPlayer(uuid, reason, expireAt)
                    }
                }
            }
        }
    }

    override fun end(plugin: AdvancedServer, config: ConfigurationSection) {
    }

    override fun reload(plugin: AdvancedServer, config: ConfigurationSection) {
        loadConfig(config)
    }

    fun ban(playerUUID: UUID, reason: String, expireAt: LocalDateTime?) {
        if(bannedPlayers.containsKey(playerUUID)) return

        val banned = BannedPlayer(playerUUID, reason, expireAt)

        bannedPlayers[playerUUID] = banned

        Bukkit.getPlayer(playerUUID)?.kick(banned.message, PlayerKickEvent.Cause.BANNED)

        AdvancedServer.instance.database.getResourceAsync { connection ->
            connection.prepareStatement("""INSERT INTO $TABLE_NAME (uuid, reason, expireAt) VALUES (?, ?, ?)""").use { stmt ->
                stmt.setString(1, playerUUID.toString())
                stmt.setString(2, reason)
                stmt.setTimestamp(3, expireAt?.let { Timestamp.valueOf(it) })
                stmt.executeUpdate()
            }
        }

        PlayerBanEvent(playerUUID, reason, expireAt).callEvent()
    }

    fun pardon(playerUUID: UUID) {
        if(!bannedPlayers.containsKey(playerUUID)) return

        bannedPlayers.remove(playerUUID)

        AdvancedServer.instance.database.getResourceAsync { connection ->
            connection.prepareStatement("""DELETE FROM $TABLE_NAME WHERE uuid = ?""").use { stmt ->
                stmt.setString(1, playerUUID.toString())
                stmt.executeUpdate()
            }
        }

        Bukkit.getGlobalRegionScheduler().execute(AdvancedServer.instance) {
            PlayerPardonEvent(playerUUID).callEvent()
        }
    }

    @EventHandler
    fun AsyncPlayerPreLoginEvent.banPlayer() {
        val banned = bannedPlayers[playerProfile.id!!] ?: return

        if(banned.expireAt == null || LocalDateTime.now() < banned.expireAt) {
            disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, banned.message)
        } else {
            pardon(banned.uuid)
        }
    }

    inner class BannedPlayer(val uuid: UUID, val reason: String, val expireAt: LocalDateTime?) {
        val player: OfflinePlayer
            get() = Bukkit.getOfflinePlayer(uuid)

        val message: Component
            get() = MiniMessage.miniMessage().deserialize(
                messageTemplate
                    .replace("{reason}", reason)
                    .replace("{expire_at}", expireAt?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) ?: "X")
            )
    }
}