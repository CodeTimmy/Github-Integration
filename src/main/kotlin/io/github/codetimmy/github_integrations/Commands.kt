package io.github.codetimmy.github_integrations

import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import java.io.File
import java.net.URI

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
  commands.register(
    Commands.literal("feedback")
      .executes{context -> newIssue(context.source.sender)
        1
      }
    .build()
  )
}

internal fun getStatus(sender: CommandSender) {
  sender.sendMessage(Component.text("Not Implemented"))
}

internal fun update(sender: CommandSender) {
  if (getPlugin().getConfig().getBoolean("github-download.enabled")) {
    try {
      val file = File(getPlugin().server.pluginsFolder, getPlugin().getConfig().getString("github-download.jarfile"))
      if (file.exists()) {
        file.delete()
      }
      sender.sendMessage(Component.text("Downloading, server may freeze for a few seconds..."))
      URI.create("https://github.com/" + getPlugin().getConfig().getString("github-download.repo-owner") + "/" + getPlugin().getConfig().getString("github-download.repo-name") + "/releases/latest/download/" + getPlugin().getConfig().getString("github-download.jarfile")).toURL().openStream().use { inputStream ->
        file.outputStream().use { outputStream -> inputStream.copyTo(outputStream) }
      }
      getPlugin().server.onlinePlayers.forEach() {player -> player.sendMessage(Component.text("Update complete, restart in 30 seconds"))}
      getPlugin().getSLF4JLogger().info("Update complete, restart in 30 seconds")
      Bukkit.getScheduler().runTaskLater(getPlugin(), Runnable {
        getPlugin().server.shutdown()
      }, 600L)
    } catch(e: Exception) {
      getPlugin().getSLF4JLogger().error(e.stackTraceToString())
      sender.sendMessage(Component.text("Error while updating, see console for more information!").color(TextColor.color(0xff4444)))
      sender.sendMessage(mm("<yellow>Troubleshooting help: <aqua><u><click:open_url:'https://github.com/CodeTimmy/Github-Integration#troubleshooting'>https://github.com/CodeTimmy/Github-Integration#troubleshooting</click>"))
    }
  } else {
    sender.sendMessage(Component.text("Updater disabled in config!"))
  }
}

internal fun newIssue(sender: CommandSender) { // TODO: Make this thing not explode, when console executes it
  sender.showDialog(Dialog.create{builder ->
    builder.empty()
      .base(DialogBase.builder(mm("<blue>Feature/Bug report"))
        .inputs(
          mutableListOf(
            DialogInput.singleOption(
              "issue_type", mm("<yellow>Issue Type"), mutableListOf(
                SingleOptionDialogInput.OptionEntry.create("bug", mm("<red>Bug"), true),
                SingleOptionDialogInput.OptionEntry.create("feature", mm("<aqua>Feature/Improvement"), false),
                SingleOptionDialogInput.OptionEntry.create("minigame", mm("<gold>Minigame/Gamemode"), false),
                SingleOptionDialogInput.OptionEntry.create("player", mm("<green>Player/Behavior"), false)
              ),
            ).build(),
            DialogInput.text("title", mm("Title (brief description)").appendNewline()).build(),
            DialogInput.text("descr1", mm("Description")).build(),
            DialogInput.text("descr2", mm("")).build(),
            DialogInput.text("descr3", mm("")).build(),
            DialogInput.text("descr4", mm("")).build(),
            DialogInput.text("descr5", mm("")).build(),
            DialogInput.text("descr6", mm("")).build(),
            DialogInput.text("descr7", mm("")).build(),
            DialogInput.text("descr8", mm("")).build(),
            DialogInput.text("descr9", mm("")).build()
          )
        )
        .body(mutableListOf(
          DialogBody.plainMessage(mm("<br><br><br><yellow>False reports/spamming<br>may result in a ban!"))
        ))
      .build()
      )
      .type(DialogType.confirmation(
        ActionButton.create(
          Component.text("Confirm", TextColor.color(0xAEFFC1)),
          Component.text("Submitt Form"),
          100,
          DialogAction.customClick(Key.key("papermc:issue/confirm"), null)
        ),
        ActionButton.create(
          Component.text("Discard", TextColor.color(0xFFA0B1)),
          Component.text("Discard Changes and close Window"),
          100,
          null
        )
      ))
  })
}