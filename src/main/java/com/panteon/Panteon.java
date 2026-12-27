package com.panteon;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Rarity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

@Mod(Panteon.MODID)
public class Panteon {
    public static final String MODID = "panteon";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final Map<God, RegistryObject<EntityType<GodBoss>>> BOSSES = new EnumMap<>(God.class);
    public static final Map<God, RegistryObject<Item>> WEAPONS = new EnumMap<>(God.class);
    private static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MODID);
    public static final Map<God, RegistryObject<Enchantment>> ENCHANTS = new EnumMap<>(God.class);
    public static final Map<God, RegistryObject<Item>> HEADS = new EnumMap<>(God.class);
    private static final Map<God, RegistryObject<Item>> ALTARS = new EnumMap<>(God.class);
    private static final Map<God, RegistryObject<Item>> EGGS = new EnumMap<>(God.class);

    static {
        for (God god : God.values()) {
            RegistryObject<EntityType<GodBoss>> boss = ENTITIES.register(god.id, () -> {
                EntityType.Builder<GodBoss> builder = EntityType.Builder
                        .<GodBoss>of((type, level) -> new GodBoss(type, level, god), MobCategory.MONSTER)
                        .sized(0.9F, 2.9F)
                        .clientTrackingRange(10);
                if (god == God.HUITZILOPOCHTLI) builder.fireImmune();
                return builder.build(MODID + ":" + god.id);
            });
            BOSSES.put(god, boss);

            RegistryObject<Block> altar = BLOCKS.register("altar_" + god.id, () -> new AltarBlock(god,
                    BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.STONE).lightLevel(s -> 10)));
            ALTARS.put(god, ITEMS.register("altar_" + god.id, () -> new BlockItem(altar.get(), new Item.Properties())));

            RegistryObject<Block> head = BLOCKS.register("cabeza_" + god.id, () -> new HeadBlock(
                    BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.BONE_BLOCK).noOcclusion()));
            HEADS.put(god, ITEMS.register("cabeza_" + god.id,
                    () -> new BlockItem(head.get(), new Item.Properties().rarity(Rarity.EPIC).fireResistant()) {
                        @Override
                        public EquipmentSlot getEquipmentSlot(ItemStack stack) {
                            return EquipmentSlot.HEAD;
                        }
                    }));

            ENCHANTS.put(god, ENCHANTMENTS.register(god.enchantId(), () -> new GodEnchantment(god)));

            WEAPONS.put(god, ITEMS.register("arma_" + god.id, () -> new GodWeapon(god)));
            EGGS.put(god, ITEMS.register("huevo_" + god.id,
                    () -> new ForgeSpawnEggItem(boss, god.color1, god.color2, new Item.Properties())));
        }

        TABS.register("panteon", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.panteon"))
                .icon(() -> new ItemStack(WEAPONS.get(God.KUKULKAN).get()))
                .displayItems((params, output) -> {
                    for (God god : God.values()) {
                        output.accept(ALTARS.get(god).get());
                        output.accept(GodWeapon.enchanted(god));
                        output.accept(EGGS.get(god).get());
                        output.accept(HEADS.get(god).get());
                    }
                })
                .build());
    }

    public Panteon() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        ENCHANTMENTS.register(bus);
        bus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        for (God god : God.values()) {
            event.put(BOSSES.get(god).get(), GodBoss.attributes(god).build());
        }
    }
}
