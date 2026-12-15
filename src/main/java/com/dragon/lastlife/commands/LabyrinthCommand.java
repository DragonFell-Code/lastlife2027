package com.dragon.lastlife.commands;

import com.dragon.lastlife.LabyrinthStorage;
import com.dragon.lastlife.LastLife;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import live.qsmc.quipt.core.Quipt;
import live.qsmc.quipt.core.config.files.QuiptConfig;
import live.qsmc.quipt.core.utils.net.HttpConfig;
import live.qsmc.quipt.core.utils.net.HttpHeaders;
import live.qsmc.quipt.core.utils.net.NetworkUtils;
import live.qsmc.quipt.paper.assembler.AssemblerService;
import live.qsmc.quipt.paper.assembler.model.AssemblyResult;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import live.qsmc.quipt.paper.world.VoidChunkGenerator;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

import static net.kyori.adventure.text.Component.text;

public class LabyrinthCommand extends PaperCommandExecutor {
    public LabyrinthCommand(LastLife plugin) {
        super(plugin, "labyrinth");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> arguments() {
        return literal(name()).executes(this::showUsage)
                .then(literal("generate")
                        .requires(source -> source.getSender().hasPermission("lastlife.labyrinth.generate"))
                        .executes(this::generate)
                        .then(argument("budget", IntegerArgumentType.integer())
                                .executes(this::generate)))
                .then(literal("open")
                        .requires(source -> source.getSender().hasPermission("lastlife.labyrinth.open"))
                        .executes(this::open));
    }

    private int open(CommandContext<CommandSourceStack> context) {
        if (LabyrinthStorage.result == null)
            return logError(context, "No labyrinth has been generated yet. Use /labyrinth generate to generate one.");
        WorldCreator creator = new WorldCreator("labyrinth");
        creator.generator(new VoidChunkGenerator());
        creator.generateStructures(false);
        World world = Bukkit.createWorld(creator);
        AssemblerService.place(LabyrinthStorage.result, world.getSpawnLocation(),
                (result) -> {
                    LabyrinthStorage.result = null;
                    context.getSource().sendSuccess(text("Labyrinth generated successfully with " + result.getPieceCount() + " pieces (cost: " + result.getTotalCost() + ")"));
                },
                (_, error) -> {
                    context.getSource().sendFailure(text("Generation failed: " + error.getMessage()));
                });
        return 1;
    }

    private int generate(CommandContext<CommandSourceStack> context) {
        int budget = IntegerArgumentType.getInteger(context, "budget");
        CompletableFuture<AssemblyResult> future = AssemblerService.generate("lastlife:labyrinth", budget, new Random().nextLong(System.currentTimeMillis()));
        try {
            File file = AssemblerService.render(future.getNow(null));
            QuiptConfig config = Quipt.INSTANCE.configs().config(QuiptConfig.class);
            String path = "/lastlife/labyrinth/";
            try {
                HttpResponse<String> res = NetworkUtils.upload(HttpConfig.defaults(HttpHeaders.AUTHORIZATION_BEARER(config.access_token)), config.api_url + "/files/upload?path=" + path, file);
                if (res.statusCode() == 200)
                    context.getSource().sendSuccess(text("Labyrinth is ready for review. Click this message to open the renderer in your browser.", NamedTextColor.GREEN).clickEvent(ClickEvent.openUrl(config.api_url + "/deepslate/render?path=" + path + file.getName().substring(0, file.getName().lastIndexOf(".")))));
                else {
                    integration().logger().error("Labyrinth", "Failed to upload (" + res.statusCode() + "): " + res.body() + "\n" + res.statusCode());
                    context.getSource().sendFailure(text("Could not upload the labyrinth preview; generating it in the world anyway.", NamedTextColor.YELLOW));
                }
            } catch (RuntimeException e) {
                integration().logger().error("Labyrinth", "Could not connect to the preview API at " + config.api_url + ": " + e.getMessage());
                context.getSource().sendFailure(text("Could not reach the preview API; generating the labyrinth in the world anyway.", NamedTextColor.YELLOW));
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        LabyrinthStorage.result = future;

        return 0;
    }

}
