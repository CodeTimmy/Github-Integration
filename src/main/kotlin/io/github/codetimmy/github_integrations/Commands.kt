package io.github.codetimmy.github_integrations

import com.google.gson.Gson
import com.google.gson.JsonObject
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput
import io.papermc.paper.registry.data.dialog.input.TextDialogInput
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickCallback
import net.kyori.adventure.text.format.TextColor
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val issue_cooldown = HashMap<Player, Long>()

internal val owner = getPlugin().getConfig().getString("issue-tracker.repo-owner")
internal val repo = getPlugin().getConfig().getString("issue-tracker.repo-name")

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
  if (getPlugin().getConfig().getBoolean("issue-tracker.enabled")) {
    commands.register(
      Commands.literal("feedback")
        .executes{context -> newIssue(context.source.sender); 1}
      .build(),
      "You found a bug or have ideas for improvements? Let us know!",
      listOf("bug","bugreport","report","improvement", "suggest")
    )
  }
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

internal fun newIssue(sender: CommandSender) {
  if (sender !is Player) {sender.sendMessage(mm("This Command can only be executed by a player!")); return}
  if (System.currentTimeMillis() - (issue_cooldown[sender] ?: 0L) < getPlugin().getConfig().getInt("issue-tracker.cooldown") * 60000) {
    val remaining = (getPlugin().getConfig().getInt("issue-tracker.cooldown") - (System.currentTimeMillis() - (issue_cooldown[sender] ?: 0L)) / 60000.0)
    sender.sendMessage(mm("<red>You must wait another ${"%.1f".format(remaining)} minutes to create another issue."))
    return
  }
  sender.showDialog(Dialog.create{builder -> // looks good enough on bedrock to not implement command only version
    builder.empty()
      .base(DialogBase.builder(mm("<aqua><b><u>Feature/Bug report"))
        .inputs(
          mutableListOf(
            DialogInput.singleOption(
              "type", mm("<yellow>Issue Type"), mutableListOf(
                SingleOptionDialogInput.OptionEntry.create("bug", mm("<red>Bug <gray>(click to cycle)"), true), // TODO: Make configurable
                SingleOptionDialogInput.OptionEntry.create("feature", mm("<aqua>Feature or Improvement"), false),
                SingleOptionDialogInput.OptionEntry.create("player", mm("<green>Player (bad Behavior)"), false)
              ),
            ).width(512).build(),
            DialogInput.text("title", mm("Title (brief description)")).width(512).maxLength(128).build(),
            DialogInput.text("description", mm("Description (may use Markdown formatting)")).width(512).maxLength(2056).multiline(TextDialogInput.MultilineOptions.create(32, 256)).build(),
          )
        )
        .body(mutableListOf(
          DialogBody.plainMessage(mm("<yellow>False reports/spamming may result in a ban!"), 512)
        ))
      .build()
      )
      .type(DialogType.confirmation(
        ActionButton.create(
          Component.text("Confirm", TextColor.color(0xAEFFC1)),
          Component.text("Submitt Form"),
          100,
          DialogAction.customClick(
            {view, audience ->
              val player = audience as? Player ?: return@customClick
              val type = view.getText("type")!!
              val title = view.getText("title")
              if (title!!.length < 4) {player.sendMessage(mm("<red>Title too short!")); return@customClick}
              var description = view.getText("description")
              if (description!!.length == 0) {description = title}
              description = description + "\n> " + player.name + " (" + player.uniqueId + ") " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss yyyy-MM-dd")) // CodeTimmy (83dec401-abfc-4289-8f66-6401fa8f0635) 01:28:51 2027-01-02
              val result = issueToGithub(title, description, type)
              if (result.isSuccess) {
                val result_value = result.getOrNull()
                player.sendMessage(mm("<green>Successfully created Issue <blue><u><click:open_url:'https://github.com/$owner/$repo/issues/$result_value'>#$result_value</click>"))
                issue_cooldown[sender] = System.currentTimeMillis()
              } else {
                val result_value = result.exceptionOrNull().toString()
                player.sendMessage(mm("<red>API Error, see console for more details!"))
                getPlugin().getSLF4JLogger().error("API Error while creating Issue:\n" + result_value)
              }
            },
            ClickCallback.Options.builder()
              .uses(1)
              .lifetime(ClickCallback.DEFAULT_LIFETIME)
            .build()
          )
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

internal fun issueToGithub(title_old: String, description: String, type: String) :Result<String> {
  val payload = JsonObject().apply {
    var title = title_old
    addProperty("body", description)
    if ((type == "bug") or (type == "feature")) {
      addProperty("type", type)
    } else {
      title = "[$type] " + title_old
    }
    addProperty("title", title)
  }.toString()

  val pat = getPlugin().getConfig().getString("issue-tracker.access-tooken")

  val request = HttpRequest.newBuilder()
    .uri(URI.create("https://api.github.com/repos/$owner/$repo/issues"))
    .header("Authorization", "Bearer $pat")
    .header("Accept", "application/vnd.github+json")
    .header("X-GitHub-Api-Version", "2022-11-28")
    .header("Content-Type", "application/json")
    .POST(HttpRequest.BodyPublishers.ofString(payload))
  .build()

  val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
  if (response.statusCode() == 201) {
    val issue_number = Gson().fromJson(response.body(), JsonObject::class.java).get("number").asString
    return Result.success(issue_number)
  } else {
    return when (response.statusCode()) {
      401 -> Result.failure(IllegalStateException("Bad or expired token"))
      403 -> Result.failure(IllegalStateException("Token missing Issues: write on this repo"))
      404 -> Result.failure(IllegalStateException("Repo not found or token has no access"))
      else -> Result.failure(IllegalStateException("GitHub returned ${response.statusCode()}: ${response.body()}"))
    }
  }
}