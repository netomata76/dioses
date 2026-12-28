package com.duende;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Duende.MODID)
public class Duende {
    public static final String MODID = "duende";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<Enchantment> ENCHANTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<EntityType<Goblin>> GOBLIN = ENTITIES.register("duende",
            () -> EntityType.Builder.of(Goblin::new, MobCategory.MISC).sized(0.6F, 1.2F).build(MODID + ":duende"));
    public static final RegistryObject<EntityType<Warrior>> WARRIOR = ENTITIES.register("guerrero_negro",
            () -> EntityType.Builder.of(Warrior::new, MobCategory.MONSTER).sized(1.8F, 5.8F).fireImmune()
                    .clientTrackingRange(10).build(MODID + ":guerrero_negro"));

    // Encantamientos unicos de la espada y el escudo
    public static final RegistryObject<Enchantment> SHADOW = ENCHANTS.register("hoja_sombria",
            () -> new UniqueEnchantment(EnchantmentCategory.WEAPON, 3, true));
    public static final RegistryObject<Enchantment> SLASH = ENCHANTS.register("tajo_oscuro",
            () -> new UniqueEnchantment(EnchantmentCategory.WEAPON, 3, true));
    public static final RegistryObject<Enchantment> REPRISAL = ENCHANTS.register("represalia",
            () -> new UniqueEnchantment(EnchantmentCategory.BREAKABLE, 3, false));
    public static final RegistryObject<Enchantment> BULWARK = ENCHANTS.register("baluarte",
            () -> new UniqueEnchantment(EnchantmentCategory.BREAKABLE, 2, false));

    public static final RegistryObject<Item> SWORD = ITEMS.register("espada_negra", BlackSword::new);
    public static final RegistryObject<Item> SHIELD = ITEMS.register("escudo_negro", BlackShield::new);

    // Recompensas del duende
    public static final RegistryObject<Item> BOOTS = ITEMS.register("botas_viento",
            () -> new ArmorItem(Gear.BOOTS, ArmorItem.Type.BOOTS, epic()));
    public static final RegistryObject<Item> HOOK = ITEMS.register("gancho_duende", () -> new Gadget(Gadget.Kind.HOOK));
    public static final RegistryObject<Item> FLUTE = ITEMS.register("flauta_curativa", () -> new Gadget(Gadget.Kind.FLUTE));
    public static final RegistryObject<Item> CLOCK = ITEMS.register("reloj_retorno", () -> new Gadget(Gadget.Kind.CLOCK));
    public static final RegistryObject<Item> CROWN = ITEMS.register("corona_duende",
            () -> new ArmorItem(Gear.CROWN, ArmorItem.Type.HELMET, epic()));

    public static final RegistryObject<Item> HORN = ITEMS.register("cuerno_desafio", () -> new Gadget(Gadget.Kind.HORN));
    public static final RegistryObject<Item> COIN = ITEMS.register("moneda_duende", () -> new Gadget(Gadget.Kind.COIN));

    private static final RegistryObject<Item> GOBLIN_EGG = ITEMS.register("huevo_duende",
            () -> new ForgeSpawnEggItem(GOBLIN, 0x4C9A3A, 0xC83232, new Item.Properties()));
    private static final RegistryObject<Item> WARRIOR_EGG = ITEMS.register("huevo_guerrero_negro",
            () -> new ForgeSpawnEggItem(WARRIOR, 0x101014, 0x8A0C0C, new Item.Properties()));

    static {
        TABS.register("duende", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.duende"))
                .icon(() -> new ItemStack(COIN.get()))
                .displayItems((params, out) -> {
                    out.accept(COIN.get());
                    out.accept(HORN.get());
                    out.accept(GOBLIN_EGG.get());
                    out.accept(WARRIOR_EGG.get());
                    out.accept(BOOTS.get());
                    out.accept(HOOK.get());
                    out.accept(FLUTE.get());
                    out.accept(CLOCK.get());
                    out.accept(CROWN.get());
                    out.accept(BlackSword.enchanted());
                    out.accept(BlackShield.enchanted());
                })
                .build());
    }

    private static Item.Properties epic() {
        return new Item.Properties().rarity(Rarity.EPIC).fireResistant();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    public Duende() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        ENCHANTS.register(bus);
        TABS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(GOBLIN.get(), Goblin.attributes().build());
            e.put(WARRIOR.get(), Warrior.attributes().build());
        });
    }
}
