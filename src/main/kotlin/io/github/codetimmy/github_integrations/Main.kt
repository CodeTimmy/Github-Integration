package io.github.codetimmy.github_integrations

import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import net.kyori.adventure.text.Component

class Main : JavaPlugin() {

    override fun onEnable() {
        this.saveResource("config.yml", false)
        this.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) {event -> registerCommands(event.registrar())}
        logger.info("Github Integrations has been loadet!")
    }

    override fun onDisable() {
        logger.info("Github Integrations has been unloadet!")
    }
}

internal fun getPlugin() :Main {
    return Bukkit.getPluginManager().getPlugin("Github-Integrations") as Main
}

internal fun mm(text: String) :Component {
    return MiniMessage.miniMessage().deserialize(text)
}
