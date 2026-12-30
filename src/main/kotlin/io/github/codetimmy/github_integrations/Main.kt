package io.github.codetimmy.github_integrations

import org.bukkit.plugin.java.JavaPlugin
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import io.papermc.paper.plugin.lifecycle.event.ReloadableRegistrarEvent
import io.papermc.paper.command.brigadier.Commands

class Main : JavaPlugin() {

    override fun onEnable() {
        logger.info("Minigames Plugin has been enabled!")
        this.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) {event -> registerCommands(event.registrar())}
    }

    override fun onDisable() {
        logger.info("Minigames Plugin has been disabled.")
    }
}
