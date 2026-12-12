package net.minheur.betterosc.mafia;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Uuids;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MafiaPlayersState extends PersistentState {
    private static final String DATA_ID = "betterosc_mafia_players";

    // DATA
    private final List<UUID> mafiaPlayers;

    private static final Codec<MafiaPlayersState> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.list(Uuids.CODEC)
                            .fieldOf("mafia_players")
                            .forGetter(state -> state.mafiaPlayers)
            ).apply(instance, MafiaPlayersState::new));

    private static final PersistentStateType<MafiaPlayersState> TYPE =
            new PersistentStateType<>(DATA_ID, MafiaPlayersState::new, CODEC, null);

    public MafiaPlayersState() {
        this(new ArrayList<>());
    }
    public MafiaPlayersState(List<UUID> mafiaPlayers) {
        this.mafiaPlayers = new ArrayList<>(mafiaPlayers);
    }

    public static MafiaPlayersState get(@NonNull MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        if (overworld == null) throw new IllegalStateException("Overworld unavailable");
        return overworld.getPersistentStateManager().getOrCreate(TYPE);
    }

    // modifiers
    public boolean addMafiaPlayer(UUID uuid) {
        if (!mafiaPlayers.contains(uuid)) {
            mafiaPlayers.add(uuid);
            markDirty();
            return true;
        } else return false;
    }
    public boolean removeMafiaPlayer(UUID uuid) {
        if (mafiaPlayers.remove(uuid)) {
            markDirty();
            return true;
        } else return false;
    }
    public boolean isMafiaPlayer(UUID uuid) {
        return mafiaPlayers.contains(uuid);
    }

    // full getters
    @Contract(pure = true)
    public @NonNull @Unmodifiable List<UUID> getMafiaPlayers() {
        return List.copyOf(mafiaPlayers);
    }

}
