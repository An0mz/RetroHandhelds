package dev.anomz.retrohandhelds.client.command;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroSystem;
import dev.anomz.retrohandhelds.client.RetroPaths;
import dev.anomz.retrohandhelds.client.RomLibrary;
import dev.anomz.retrohandhelds.client.emu.CoreOptions;
import dev.anomz.retrohandhelds.client.emu.EmulatorSession;
import dev.anomz.retrohandhelds.client.libretro.NativeLoader;
import dev.anomz.retrohandhelds.client.screen.EmulatorScreen;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/**
 * Client commands:
 * {@code /retrohandhelds play <rom>} opens the emulator screen without a console block;
 * {@code /retrohandhelds test <rom>} runs headless and dumps the last frame to PNG.
 */
public final class RetroHandheldsCommand {
    private RetroHandheldsCommand() {
    }

    /** How a loader's client command source shows a message. */
    public interface Feedback<S> {
        void success(S source, Component message);

        void failure(S source, Component message);
    }

    public static <S> void register(CommandDispatcher<S> dispatcher, Feedback<S> feedback) {
        dispatcher.register(LiteralArgumentBuilder.<S>literal(RetroHandhelds.MODID)
                .then(LiteralArgumentBuilder.<S>literal("play")
                        .then(RequiredArgumentBuilder.<S, String>argument("rom", StringArgumentType.greedyString())
                                .suggests(RetroHandheldsCommand::suggestRoms)
                                .executes(ctx -> play(ctx, feedback))))
                .then(LiteralArgumentBuilder.<S>literal("test")
                        .then(RequiredArgumentBuilder.<S, String>argument("rom", StringArgumentType.greedyString())
                                .suggests(RetroHandheldsCommand::suggestRoms)
                                .executes(ctx -> test(ctx, feedback)))));
    }

    private static <S> int play(CommandContext<S> ctx, Feedback<S> feedback) {
        String name = StringArgumentType.getString(ctx, "rom");
        Optional<ConsoleSessions.Active> session = ConsoleSessions.startStandalone(name, message -> feedback.failure(ctx.getSource(), message));
        session.ifPresent(s -> Minecraft.getInstance().setScreen(new EmulatorScreen(s, true)));
        return session.isPresent() ? 1 : 0;
    }

    private static <S> int test(CommandContext<S> ctx, Feedback<S> feedback) {
        S source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "rom");
        Optional<Path> rom = RomLibrary.resolve(name);
        if (rom.isEmpty()) {
            feedback.failure(source, Component.translatable("message.retrohandhelds.rom_missing", name));
            return 0;
        }
        RetroSystem system = RetroSystem.forFileName(name).orElseThrow();
        Optional<NativeLoader.LoadedCore> core = NativeLoader.loadForSession(system);
        if (core.isEmpty()) {
            feedback.failure(source, ConsoleSessions.coreMissing(system));
            return 0;
        }
        EmulatorSession session;
        try {
            session = EmulatorSession.start(core.get().api(), system, rom.get(), RetroPaths.system(), RetroPaths.saves(), null, false,
                    new CoreOptions(false, false, system.coreOptions()), false);
        } catch (IllegalStateException e) {
            feedback.failure(source, Component.translatable("message.retrohandhelds.busy"));
            return 0;
        }
        feedback.success(source, Component.literal("Running " + name + " for " + DebugFrameTest.RUN_SECONDS + " seconds..."));
        DebugFrameTest.scheduleFinish(session);
        return 1;
    }

    private static <S> CompletableFuture<Suggestions> suggestRoms(CommandContext<S> ctx, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(RomLibrary.list(), builder);
    }
}
