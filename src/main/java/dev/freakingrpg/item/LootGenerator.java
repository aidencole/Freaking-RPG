package dev.freakingrpg.item;

import dev.freakingrpg.core.RpgKeys;
import dev.freakingrpg.player.RpgClass;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class LootGenerator {

    private static final String[] WEAPON_PREFIXES = {
        "Ancient", "Cursed", "Radiant", "Shadow", "Storm", "Ember", "Frost", "Void"
    };
    private static final String[] WEAPON_TYPES = {
        "Blade", "Scepter", "Bow", "Dagger", "Hammer", "Staff", "Edge", "Lance"
    };

    private LootGenerator() {
    }

    public static ItemStack generateWeapon(RpgKeys keys, int level, double luck, RpgClass preferredClass) {
        ItemRarity rarity = ItemRarity.roll(luck);
        Material material = weaponMaterial(preferredClass, rarity);
        String name = WEAPON_PREFIXES[ThreadLocalRandom.current().nextInt(WEAPON_PREFIXES.length)]
            + " "
            + WEAPON_TYPES[ThreadLocalRandom.current().nextInt(WEAPON_TYPES.length)];

        double damage = (4 + level * 1.5) * rarity.statMult();
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(rarity.tag().append(Component.text(" " + name, rarity.color(), TextDecoration.BOLD)));
        meta.getPersistentDataContainer().set(keys.customItemId(), PersistentDataType.STRING, "generated_weapon");
        meta.getPersistentDataContainer().set(keys.weaponAbilityId(), PersistentDataType.STRING, abilityForClass(preferredClass));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Level " + level + " Weapon", NamedTextColor.GRAY));
        lore.add(Component.text("Damage: " + String.format("%.1f", damage), NamedTextColor.RED));
        if (preferredClass != null) {
            lore.add(Component.text(preferredClass.displayName() + " synergy", preferredClass.color()));
            lore.add(Component.empty());
            lore.add(Component.text("Right-click: Class ability", NamedTextColor.YELLOW));
        }
        lore.add(Component.empty());
        lore.add(Component.text("A relic from the depths.", NamedTextColor.DARK_GRAY, TextDecoration.ITALIC));
        meta.lore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.addAttributeModifier(
            Attribute.ATTACK_DAMAGE,
            new AttributeModifier(
                java.util.UUID.randomUUID(),
                "frpg_damage",
                damage,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlot.HAND
            )
        );
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack starterWeapon(RpgKeys keys, RpgClass rpgClass) {
        return generateWeapon(keys, 1, 20, rpgClass);
    }

    private static Material weaponMaterial(RpgClass rpgClass, ItemRarity rarity) {
        if (rpgClass == null) {
            return Material.IRON_SWORD;
        }
        return switch (rpgClass) {
            case WARRIOR -> rarity.ordinal() >= ItemRarity.EPIC.ordinal() ? Material.NETHERITE_SWORD : Material.IRON_SWORD;
            case MAGE -> rarity.ordinal() >= ItemRarity.EPIC.ordinal() ? Material.BLAZE_ROD : Material.GOLDEN_HOE;
            case ARCHER -> Material.BOW;
            case ASSASSIN -> rarity.ordinal() >= ItemRarity.RARE.ordinal() ? Material.GOLDEN_SWORD : Material.STONE_SWORD;
        };
    }

    private static String abilityForClass(RpgClass rpgClass) {
        if (rpgClass == null) {
            return "none";
        }
        return switch (rpgClass) {
            case WARRIOR -> "shield_bash";
            case MAGE -> "fireball";
            case ARCHER -> "piercing_shot";
            case ASSASSIN -> "shadow_step";
        };
    }
}
