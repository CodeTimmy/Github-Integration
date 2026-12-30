package io.github.codetimmy.github_integrations

import org.bukkit.plugin.java.JavaPlugin
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import io.papermc.paper.command.brigadier.Commands

class Main : JavaPlugin() {

    override fun onEnable() {
        this.lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) {event -> registerCommands(event.registrar())}
        logger.info("Github Integrations has been loadet!")
    }

    override fun onDisable() {
        logger.info("Github Integrations has been unloadet!")
    }
}
