package dev.freakingrpg.magic;

import dev.freakingrpg.FreakingRpgPlugin;
import dev.freakingrpg.magic.spells.archer.PiercingShotSpell;
import dev.freakingrpg.magic.spells.archer.VolleySpell;
import dev.freakingrpg.magic.spells.assassin.PoisonBladeSpell;
import dev.freakingrpg.magic.spells.assassin.ShadowStepSpell;
import dev.freakingrpg.magic.spells.mage.ArcaneBoltSpell;
import dev.freakingrpg.magic.spells.mage.FireballSpell;
import dev.freakingrpg.magic.spells.mage.FrostNovaSpell;
import dev.freakingrpg.magic.spells.mage.MeteorSpell;
import dev.freakingrpg.magic.spells.warrior.ShieldBashSpell;
import dev.freakingrpg.magic.spells.warrior.WarCrySpell;
import dev.freakingrpg.player.PlayerProfile;
import dev.freakingrpg.player.PlayerProfileManager;
import dev.freakingrpg.player.RpgClass;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

public final class SpellRegistry {

    private final Map<String, Spell> spells = new LinkedHashMap<>();

    public SpellRegistry() {
        register(new FireballSpell());
        register(new FrostNovaSpell());
        register(new ArcaneBoltSpell());
        register(new MeteorSpell());
        register(new ShieldBashSpell());
        register(new WarCrySpell());
        register(new VolleySpell());
        register(new PiercingShotSpell());
        register(new ShadowStepSpell());
        register(new PoisonBladeSpell());
    }

    public void register(Spell spell) {
        spells.put(spell.id(), spell);
    }

    public Optional<Spell> find(String id) {
        return Optional.ofNullable(spells.get(id));
    }

    public Collection<Spell> all() {
        return spells.values();
    }

    public List<Spell> forClass(RpgClass rpgClass) {
        List<Spell> result = new ArrayList<>();
        for (Spell spell : spells.values()) {
            if (spell.requiredClass() == rpgClass) {
                result.add(spell);
            }
        }
        return result;
    }
}
