package com.devorador;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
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

@Mod(Devorador.MODID)
public class Devorador {
    public static final String MODID = "devorador";
    public static final ResourceKey<Level> ABISMO =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(MODID, "abismo"));

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<Enchantment> ENCHANTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<EntityType<Boss>> BOSS = ENTITIES.register("devorador",
            () -> EntityType.Builder.of(Boss::new, MobCategory.MONSTER)
                    .sized(2.4F, 7.0F).fireImmune().clientTrackingRange(12).build(MODID + ":devorador"));

    public static final Map<Minion.Kind, RegistryObject<EntityType<Minion>>> MINIONS = new EnumMap<>(Minion.Kind.class);
    private static final Map<Minion.Kind, RegistryObject<Item>> MINION_EGGS = new EnumMap<>(Minion.Kind.class);

    public static final RegistryObject<Block> PORTAL = BLOCKS.register("portal_abismo", () -> new PortalBlock(unbreakable()));
    public static final RegistryObject<Block> ALTAR = BLOCKS.register("altar_devorador", () -> new AltarBlock(unbreakable()));
    public static final RegistryObject<Block> HEAD = BLOCKS.register("cabeza_devorador", () -> new HeadBlock(
            BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.BONE_BLOCK).noOcclusion()));

    public static final RegistryObject<Enchantment> CORTE = ENCHANTS.register("corte_dimensional", () -> new VoidEnchantment(3));
    public static final RegistryObject<Enchantment> SED = ENCHANTS.register("sed_del_vacio", () -> new VoidEnchantment(3));
    public static final RegistryObject<Enchantment> SINGULARIDAD = ENCHANTS.register("singularidad", () -> new VoidEnchantment(3));
    public static final RegistryObject<Enchantment> PASO = ENCHANTS.register("paso_astral", () -> new VoidEnchantment(2));

    public static final RegistryObject<Item> WEAPON = ITEMS.register("filo_del_fin", VoidBlade::new);
    public static final RegistryObject<Item> FRAG_BLADE = ITEMS.register("fragmento_hoja", Devorador::fragment);
    public static final RegistryObject<Item> FRAG_HILT = ITEMS.register("fragmento_empunadura", Devorador::fragment);
    public static final RegistryObject<Item> FRAG_CORE = ITEMS.register("nucleo_del_vacio", Devorador::fragment);
    public static final RegistryObject<Item> KEY = ITEMS.register("llave_abismo",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    private static final RegistryObject<Item> PORTAL_ITEM = ITEMS.register("portal_abismo",
            () -> new BlockItem(PORTAL.get(), new Item.Properties()));
    private static final RegistryObject<Item> ALTAR_ITEM = ITEMS.register("altar_devorador",
            () -> new BlockItem(ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> HEAD_ITEM = ITEMS.register("cabeza_devorador",
            () -> new BlockItem(HEAD.get(), new Item.Properties().rarity(Rarity.EPIC).fireResistant()) {
                @Override
                public EquipmentSlot getEquipmentSlot(ItemStack stack) {
                    return EquipmentSlot.HEAD;
                }
            });
    private static final RegistryObject<Item> EGG = ITEMS.register("huevo_devorador",
            () -> new ForgeSpawnEggItem(BOSS, 0x140A28, 0xC040FF, new Item.Properties()));

    public static final RegistryObject<Item> ESSENCE = ITEMS.register("esencia_vacio", Devorador::material);
    public static final RegistryObject<Item> PLATE = ITEMS.register("placa_guardian", Devorador::material);
    public static final RegistryObject<Item> FANG = ITEMS.register("colmillo_acechador", Devorador::material);
    public static final RegistryObject<Item> CRYSTAL = ITEMS.register("cristal_abismo", Devorador::material);
    private static final RegistryObject<Item> FRUIT = ITEMS.register("fruto_abismo", () -> new Item(new Item.Properties()
            .rarity(Rarity.RARE).food(new FoodProperties.Builder().nutrition(8).saturationMod(1.2F).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1), 1.0F)
                    .build())));
    private static final Map<ArmorItem.Type, RegistryObject<Item>> ARMOR = new EnumMap<>(ArmorItem.Type.class);

    static {
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            ARMOR.put(type, ITEMS.register("vacio_" + type.getName(), () -> new ArmorItem(VoidArmor.INSTANCE, type,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant())));
        }
        for (Minion.Kind kind : Minion.Kind.values()) {
            RegistryObject<EntityType<Minion>> entity = ENTITIES.register(kind.id, () -> EntityType.Builder
                    .<Minion>of((t, level) -> new Minion(t, level, kind), MobCategory.MONSTER)
                    .sized(kind.width, kind.height).fireImmune().build(MODID + ":" + kind.id));
            MINIONS.put(kind, entity);
            MINION_EGGS.put(kind, ITEMS.register("huevo_" + kind.id,
                    () -> new ForgeSpawnEggItem(entity, 0x1E1230, 0x8030C0, new Item.Properties())));
        }

        TABS.register("devorador", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.devorador"))
                .icon(() -> new ItemStack(WEAPON.get()))
                .displayItems((params, out) -> {
                    out.accept(KEY.get());
                    out.accept(PORTAL_ITEM.get());
                    out.accept(ALTAR_ITEM.get());
                    out.accept(VoidBlade.enchanted());
                    out.accept(FRAG_BLADE.get());
                    out.accept(FRAG_HILT.get());
                    out.accept(FRAG_CORE.get());
                    out.accept(HEAD_ITEM.get());
                    out.accept(EGG.get());
                    MINION_EGGS.values().forEach(egg -> out.accept(egg.get()));
                    ARMOR.values().forEach(piece -> out.accept(piece.get()));
                    out.accept(ESSENCE.get());
                    out.accept(PLATE.get());
                    out.accept(FANG.get());
                    out.accept(CRYSTAL.get());
                    out.accept(FRUIT.get());
                })
                .build());
    }

    private static Item fragment() {
        return new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    private static Item material() {
        return new Item(new Item.Properties().rarity(Rarity.UNCOMMON));
    }

    private static BlockBehaviour.Properties unbreakable() {
        return BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.STONE).lightLevel(s -> 12);
    }

    public Devorador() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        ENCHANTS.register(bus);
        TABS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(BOSS.get(), Boss.attributes().build());
            MINIONS.forEach((kind, type) -> e.put(type.get(), Minion.attributes(kind).build()));
        });
        bus.addListener((SpawnPlacementRegisterEvent e) -> MINIONS.values().forEach(type ->
                e.register(type.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Minion::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE)));
    }
}
