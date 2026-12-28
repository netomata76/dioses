package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** La arena flotante de la dimension Abismo. Se construye la primera vez que alguien entra. */
public final class Arena {
    public static final int Y = 100;
    public static final int RADIUS = 46;
    public static final BlockPos ALTAR = new BlockPos(0, Y + 3, 0);
    public static final BlockPos RETURN = new BlockPos(0, Y + 1, 42);
    /** Cimas de los cuatro pilares donde aparecen los cristales. */
    public static final BlockPos[] CRYSTALS = {
            new BlockPos(22, Y + 15, 22), new BlockPos(-22, Y + 15, 22),
            new BlockPos(22, Y + 15, -22), new BlockPos(-22, Y + 15, -22)};
    /** Primer escalon de la bajada hacia las islas. */
    private static final BlockPos STAIRS = new BlockPos(0, Y, RADIUS + 1);

    private Arena() {}

    public static void enter(ServerPlayer player, ServerLevel abyss) {
        if (!abyss.getBlockState(ALTAR).is(Devorador.ALTAR.get())) build(abyss);
        if (!abyss.getBlockState(STAIRS).is(Blocks.PURPUR_STAIRS)) buildStairs(abyss);
        player.teleportTo(abyss, 0.5D, Y + 1, 38.5D, 180.0F, 0.0F);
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
            for (int y = 1; y <= 11; y++) set(level, x, Y + y, z, Blocks.PURPUR_PILLAR.defaultBlockState());
            set(level, x, Y + 12, z, Blocks.SEA_LANTERN.defaultBlockState());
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

    /** Escalinata de 40 peldanos y un mirador desde donde empezar a explorar. */
    private static void buildStairs(ServerLevel level) {
        BlockState step = Blocks.PURPUR_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH);
        for (int i = 0; i < 40; i++) {
            int y = Y - i, z = STAIRS.getZ() + i;
            for (int x = -2; x <= 2; x++) {
                set(level, x, y, z, Math.abs(x) == 2 ? Blocks.PURPUR_BLOCK.defaultBlockState() : step);
                for (int up = 1; up <= 4; up++) set(level, x, y + up, z, Blocks.AIR.defaultBlockState());
            }
            if (i % 8 == 0) {
                set(level, -2, y + 1, z, Blocks.END_ROD.defaultBlockState());
                set(level, 2, y + 1, z, Blocks.END_ROD.defaultBlockState());
            }
        }
        int cz = STAIRS.getZ() + 49;
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                if (x * x + z * z > 100) continue;
                set(level, x, Y - 40, cz + z, Blocks.PURPUR_BLOCK.defaultBlockState());
                set(level, x, Y - 41, cz + z, Blocks.END_STONE.defaultBlockState());
            }
        }
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }
}
