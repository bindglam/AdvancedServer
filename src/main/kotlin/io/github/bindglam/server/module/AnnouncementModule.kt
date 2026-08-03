package io.github.bindglam.server.module

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.compatibility.setPlaceholders
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection
import java.util.concurrent.TimeUnit

class AnnouncementModule : Module {
    override val name = "announcement"

    private var template = ""
    private var alarmSoundKey = Key.key(Key.MINECRAFT_NAMESPACE, "block.note_block.bell")
    private var alarmSoundVolume = 1.0f
    private var alarmSoundPitch = 1.0f
    private var bossBarEnabled = false
    private var bossBarTitleTemplate = ""
    private var bossBarColor = BossBar.Color.PINK
    private var bossBarOverlay = BossBar.Overlay.NOTCHED_10
    private var bossBarDuration = 10f

    private fun loadConfig(config: ConfigurationSection) {
        template = config.getString("template")!!
        alarmSoundKey = Key.key(config.getString("alarm-sound.key")!!)
        alarmSoundVolume = config.getDouble("alarm-sound.volume").toFloat()
        alarmSoundPitch = config.getDouble("alarm-sound.pitch").toFloat()
        bossBarEnabled = config.getBoolean("bossbar.enabled")
        bossBarTitleTemplate = config.getString("bossbar.title-template")!!
        bossBarColor = BossBar.Color.valueOf(config.getString("bossbar.color")!!.uppercase())
        bossBarOverlay = BossBar.Overlay.valueOf(config.getString("bossbar.overlay")!!.uppercase())
        bossBarDuration = config.getDouble("bossbar.duration").toFloat()
    }

    override fun start(plugin: AdvancedServer, config: ConfigurationSection, commands: CommandList) {
        loadConfig(config)

        commands.addCommand(Commands.literal("announce")
            .requires { source -> source.sender.hasPermission("advancedserver.admin") }
            .then(Commands.argument("message", StringArgumentType.greedyString())
                .executes { ctx ->
                    val message = ctx.getArgument("message", String::class.java)
                        .replace("\\n", "\n")

                    announce(message)

                    return@executes Command.SINGLE_SUCCESS
                })
            .build()
        )
    }

    override fun end(plugin: AdvancedServer, config: ConfigurationSection) {
    }

    override fun reload(plugin: AdvancedServer, config: ConfigurationSection) {
        loadConfig(config)
    }

    fun announce(message: String) {
        if(bossBarEnabled)
            AnnounceBar(message)

        Bukkit.broadcast(MiniMessage.miniMessage().deserialize(template.replace("{message}", message).setPlaceholders(null)))
        Bukkit.getOnlinePlayers().forEach { player ->
            player.playSound(Sound.sound(alarmSoundKey, Sound.Source.MASTER, alarmSoundVolume, alarmSoundPitch))
        }
    }

    private inner class AnnounceBar(message: String) {
        private val bossBar = BossBar.bossBar(
            MiniMessage.miniMessage().deserialize(bossBarTitleTemplate.replace("{message}", message.split('\n').first()).setPlaceholders(null)),
            BossBar.MAX_PROGRESS, bossBarColor, bossBarOverlay
        )

        init {
            Bukkit.getOnlinePlayers().forEach { player -> bossBar.addViewer(player) }

            Bukkit.getAsyncScheduler().runAtFixedRate(AdvancedServer.instance, { task ->
                if(bossBar.progress() <= 0f) {
                    Bukkit.getOnlinePlayers().forEach { player -> bossBar.removeViewer(player) }

                    task.cancel()
                    return@runAtFixedRate
                }

                bossBar.progress((bossBar.progress() - BossBar.MAX_PROGRESS / (bossBarDuration / (50L * 2 / 1000f))).coerceAtLeast(BossBar.MIN_PROGRESS))
            }, 1L, 50L*2, TimeUnit.MILLISECONDS)
        }
    }
}