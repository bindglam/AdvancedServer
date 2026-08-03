package io.github.bindglam.server.module

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import io.github.bindglam.server.AdvancedServer
import io.github.bindglam.server.command.CommandList
import io.github.bindglam.server.compatibility.setPlaceholders
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection

class AnnouncementModule : Module {
    override val name = "announcement"

    private var template = ""
    private var alarmSoundKey = Key.key(Key.MINECRAFT_NAMESPACE, "block.note_block.bell")
    private var alarmSoundVolume = 1.0f
    private var alarmSoundPitch = 1.0f

    private fun loadConfig(config: ConfigurationSection) {
        template = config.getString("template")!!
        alarmSoundKey = Key.key(config.getString("alarm-sound.key")!!)
        alarmSoundVolume = config.getDouble("alarm-sound.volume").toFloat()
        alarmSoundPitch = config.getDouble("alarm-sound.pitch").toFloat()
    }

    override fun start(plugin: AdvancedServer, config: ConfigurationSection, commands: CommandList) {
        loadConfig(config)

        commands.addCommand(Commands.literal("announce")
            .then(Commands.argument("message", ArgumentTypes.component())
                .executes { ctx ->
                    val message = ctx.getArgument("message", Component::class.java)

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

    fun announce(message: Component) {
        Bukkit.broadcast(MiniMessage.miniMessage().deserialize(template.setPlaceholders(null))
            .replaceText(TextReplacementConfig.builder().matchLiteral("{message}").replacement(message).build()))
        Bukkit.getOnlinePlayers().forEach { player ->
            player.playSound(Sound.sound(alarmSoundKey, Sound.Source.MASTER, alarmSoundVolume, alarmSoundPitch))
        }
    }
}