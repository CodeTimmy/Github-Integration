package io.github.codetimmy.github_integrations

import io.papermc.paper.command.brigadier.Commands
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import net.kyori.adventure.text.Component

internal fun registerCommands(commands: Commands) {
  commands.register(
    Commands.literal("githubintegrations")
      .then(Commands.literal("update")
        .executes{context -> update(context.source.sender)
          1
        }
      )
      .then(Commands.literal("info")
        .executes{context -> getStatus(context.source.sender)
          1
        }
      )
      .build(),
    "Main Command for Github Integrations",
    listOf("gi")
  )
}

internal fun getStatus(sender: CommandSender) {
  sender.sendMessage(Component.text("Not Implemented"))
}

internal fun update(sender: CommandSender) {
  if (getPlugin().getConfig().getBoolean("github-download.enabled")) {
    sender.sendMessage(Component.text("Not Implemented"))
  } else {
    sender.sendMessage(Component.text("Updater disabled in config!"))
  }
}
