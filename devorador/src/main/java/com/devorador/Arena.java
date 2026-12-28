package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** La arena flotante de la dimension Abismo. Se construye la primera vez que alguien entra. */
public final class Arena {
    public static final int Y = 100;
    public static final int RADIUS = 34;
    public static final BlockPos ALTAR = new BlockPos(0, Y + 3, 0);
    public static final BlockPos RETURN = new BlockPos(0, Y + 1, 30);
    /** Cimas de los cuatro pilares donde aparecen los cristales. */
    public static final BlockPos[] CRYSTALS = {
            new BlockPos(16, Y + 11, 16), new BlockPos(-16, Y + 11, 16),
            new BlockPos(16, Y + 11, -16), new BlockPos(-16, Y + 11, -16)};

    private Arena() {}

    public static void enter(ServerPlayer player, ServerLevel abyss) {
        if (!abyss.getBlockState(ALTAR).is(Devorador.ALTAR.get())) build(abyss);
        player.teleportTo(abyss, 0.5D, Y + 1, 26.5D, 180.0F, 0.0F);
    }

    private static void build(ServerLevel level) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                double r = Math.sqrt(x * x + z * z);
                if (r > RADIUS) continue;
                Block top = Blocks.OBSIDIAN;
                if ((int) r % 9 == 8 || x == 0 || z == 0) top = Blocks.CRYING_OBSIDIAN;
                if (r > RADIUS - 2) top = Blocks.PURPUR_BLOCK;
                set(level, x, Y, z, top.defaultBlockState());
                // parte de abajo en forma de isla
                int depth = (int) ((RADIUS - r) / 3);
                for (int d = 1; d <= depth; d++) set(level, x, Y - d, z, Blocks.END_STONE.defaultBlockState());
            }
        }
        for (BlockPos top : CRYSTALS) {
            for (int y = Y + 1; y < top.getY(); y++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        set(level, top.getX() + dx, y, top.getZ() + dz,
                                (y % 4 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN).defaultBlockState());
                    }
                }
            }
        }
        for (int i = 0; i < 12; i++) { // obeliscos del borde
            double a = i * Math.PI / 6 + Math.PI / 12;
            int x = (int) Math.round(Math.cos(a) * (RADIUS - 3));
            int z = (int) Math.round(Math.sin(a) * (RADIUS - 3));
            for (int y = 1; y <= 6; y++) set(level, x, Y + y, z, Blocks.PURPUR_PILLAR.defaultBlockState());
            set(level, x, Y + 7, z, Blocks.SEA_LANTERN.defaultBlockState());
        }
        for (int x = -3; x <= 3; x++) { // tarima del altar
            for (int z = -3; z <= 3; z++) {
                set(level, x, Y + 1, z, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                if (Math.abs(x) < 2 && Math.abs(z) < 2) set(level, x, Y + 2, z, Blocks.OBSIDIAN.defaultBlockState());
            }
        }
        set(level, RETURN.getX(), RETURN.getY(), RETURN.getZ(), Devorador.PORTAL.get().defaultBlockState());
        set(level, ALTAR.getX(), ALTAR.getY(), ALTAR.getZ(), Devorador.ALTAR.get().defaultBlockState());
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }
}
