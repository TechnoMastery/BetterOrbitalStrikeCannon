package net.minheur.betterosc.mafia;

import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minheur.betterosc.CommandRegister;
import org.jspecify.annotations.NonNull;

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

    private static boolean isLeader(@NonNull ServerCommandSource source) {
        if (!(source.getEntity() instanceof ServerPlayerEntity player)) return false;
        MinecraftServer server = player.getEntityWorld().getServer();
        if (server == null) return false;
        MafiaPlayersState state = MafiaPlayersState.get(server);
        return state.isMafiaLeader(player.getUuid());
    }
}
