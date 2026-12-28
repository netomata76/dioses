package com.devorador;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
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
                    .sized(1.6F, 4.4F).fireImmune().clientTrackingRange(12).build(MODID + ":devorador"));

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

    static {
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
                })
                .build());
    }

    private static Item fragment() {
        return new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant());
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
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(BOSS.get(), Boss.attributes().build()));
    }
}
