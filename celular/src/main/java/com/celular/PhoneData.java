package com.celular;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Todo lo que se guarda con el mundo: usuarios, mensajes, publicaciones, fotos y notas. */
public class PhoneData extends SavedData {
    public CompoundTag root = new CompoundTag();

    public static PhoneData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(tag -> {
            PhoneData data = new PhoneData();
            data.root = tag.getCompound("celular");
            return data;
        }, PhoneData::new, "celular");
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("celular", root);
        return tag;
    }

    public ListTag list(String name) {
        ListTag list = root.getList(name, Tag.TAG_COMPOUND);
        root.put(name, list);
        return list;
    }

    public CompoundTag map(String name) {
        CompoundTag map = root.getCompound(name);
        root.put(name, map);
        return map;
    }

    public int nextId() {
        int id = root.getInt("id") + 1;
        root.putInt("id", id);
        return id;
    }
}
