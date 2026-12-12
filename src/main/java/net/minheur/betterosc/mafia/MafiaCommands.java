package net.minheur.betterosc.mafia;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minheur.betterosc.CommandRegister;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class MafiaCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            LiteralCommandNode<ServerCommandSource> main = dispatcher.register(literal("invisMafia"));
            LiteralCommandNode<ServerCommandSource> admin = literal("admin").requires(CommandRegister::isOpped).build();
            LiteralCommandNode<ServerCommandSource> leader = literal("leader").requires(MafiaCommands::isLeader).build();
            main.addChild(admin);
            main.addChild(leader);

        });
    }

    private static void registerAdmin(@NonNull LiteralCommandNode<ServerCommandSource> adminNode) {
        // add / remove mafia players
        adminNode.addChild(literal("add").then(argument("player", EntityArgumentType.players()).executes(source -> {
            MinecraftServer server = getServer(source);
            if (server == null) return 0;
            Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(source, "player");
            MafiaPlayersState state = MafiaPlayersState.get(server);
            int passed = 0, failed = 0;
            for (ServerPlayerEntity target : targets) if (state.addMafiaPlayer(target.getUuid())) {
                target.sendMessage(Text.literal("You have been added to the Invis Mafia. Here is 15 mins of free invis."));
                target.addStatusEffect(MafiaInvisHandler.getStartupInvisEffect());
                passed++;
            } else failed++;
            final int finalPassed = passed, finalFailed = failed;
            source.getSource().sendFeedback(() -> Text.literal("Operation completed ! ")
                            .append(Text.literal(finalPassed + " players added to the Mafia").formatted(Formatting.GREEN))
                            .append(Text.literal(" and "))
                            .append(Text.literal(finalFailed + " players already in the Mafia.").formatted(Formatting.RED)),
                    passed > 0);
            return 1;
        })).build());
        adminNode.addChild(literal("remove").then(argument("player", EntityArgumentType.players()).executes(source -> {
            MinecraftServer server = getServer(source);
            if (server == null) return 0;
            Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(source, "player");
            MafiaPlayersState state = MafiaPlayersState.get(server);
            int passed = 0, already = 0, leaders = 0;
            for (ServerPlayerEntity target : targets) switch (state.removeMafiaPlayer(target.getUuid())) {
                case SUCCESS -> passed++;
                case ALREADY -> already++;
                case LEADER -> leaders++;
            }
            final int finalPassed = passed, finalAlready = already, finalLeaders = leaders;
            source.getSource().sendFeedback(() -> Text.literal("Operation completed ! ")
                            .append(Text.literal(finalPassed + " players removed from the Mafia").formatted(Formatting.GREEN))
                            .append(Text.literal(", "))
                            .append(Text.literal(finalAlready + " players not in the Mafia").formatted(Formatting.RED))
                            .append(Text.literal(" and "))
                            .append(Text.literal(finalLeaders + " leaders of the Mafia (cannot remove).").formatted(Formatting.RED)),
                    passed > 0);
            return 1;
        })).build());
        // add / remove leaders
        adminNode.addChild(literal("unmarkLeader").then(argument("player", EntityArgumentType.players()).executes(source -> {
            MinecraftServer server = getServer(source);
            if (server == null) return 0;
            Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(source, "player");
            MafiaPlayersState state = MafiaPlayersState.get(server);
            int passed = 0, failed = 0;
            for (ServerPlayerEntity target : targets) if (state.removeMafiaLeader(target.getUuid())) passed++; else failed++;
            final int finalPassed = passed, finalFailed = failed;
            source.getSource().sendFeedback(() -> Text.literal("Operation completed ! ")
                            .append(Text.literal(finalPassed + " players unmarked as leaders of the Mafia").formatted(Formatting.GREEN))
                            .append(Text.literal(" and "))
                            .append(Text.literal(finalFailed + " players were not leaders of the Mafia.").formatted(Formatting.RED)),
                    passed > 0);
            return 1;
        })).build());
        adminNode.addChild(literal("markLeader").then(argument("player", EntityArgumentType.players()).executes(source -> {
            MinecraftServer server = getServer(source);
            if (server == null) return 0;
            Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(source, "player");
            MafiaPlayersState state = MafiaPlayersState.get(server);
            int passed = 0, already = 0, notMafia = 0;
            for (ServerPlayerEntity target : targets) switch (state.addMafiaLeader(target.getUuid())) {
                case SUCCESS -> passed++;
                case ALREADY -> already++;
                case NOT_MAFIA -> notMafia++;
            }
            final int finalPassed = passed, finalAlready = already, finalNotMafia = notMafia;
            source.getSource().sendFeedback(() -> Text.literal("Operation completed ! ")
                            .append(Text.literal(finalPassed + " players marked as leader of the Mafia").formatted(Formatting.GREEN))
                            .append(Text.literal(", "))
                            .append(Text.literal(finalAlready + " players were already leaders of the Mafia").formatted(Formatting.RED))
                            .append(Text.literal(" and "))
                            .append(Text.literal(finalNotMafia + " players were not in the Mafia (cannot add).").formatted(Formatting.RED)),
                    passed > 0);
            return 1;
        })).build());
    }

    private static boolean isLeader(@NonNull ServerCommandSource source) {
        if (!(source.getEntity() instanceof ServerPlayerEntity player)) return false;
        MinecraftServer server = player.getEntityWorld().getServer();
        if (server == null) return false;
        MafiaPlayersState state = MafiaPlayersState.get(server);
        return state.isMafiaLeader(player.getUuid());
    }
    private static @Nullable MinecraftServer getServer(@NonNull CommandContext<ServerCommandSource> source) {
        if (!(source.getSource().getEntity() instanceof ServerPlayerEntity player)) return null;
        return player.getEntityWorld().getServer();
    }
}
