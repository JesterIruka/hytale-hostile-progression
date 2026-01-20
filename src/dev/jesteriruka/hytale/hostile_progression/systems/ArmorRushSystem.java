package dev.jesteriruka.hytale.hostile_progression.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.effect.ActiveEntityEffect;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.jesteriruka.hytale.hostile_progression.config.ArmorRegistry;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public class ArmorRushSystem extends DamageEventSystem {

    private int getRequiredLevel(String regionName) {
        if (regionName.startsWith("Zone2_")) {
            return 1;
        }
        if (regionName.startsWith("Zone3_")) {
            return 2;
        }
        if (regionName.startsWith("Zone4_")) {
            return 3;
        }
        return 0;
    }

    @Override
    public void handle(int i, @NonNullDecl ArchetypeChunk<EntityStore> archetypeChunk, @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer, @NonNullDecl Damage damage) {
        var source = damage.getSource();
        var ref = archetypeChunk.getReferenceTo(i);
        var player = store.getComponent(ref, Player.getComponentType());
        assert player != null;

        if (source == Damage.NULL_SOURCE || source instanceof Damage.EnvironmentSource) {
            return;
        } else if (source instanceof ActiveEntityEffect) {
            return;
        } else if (source instanceof Damage.CommandSource) {
            return;
        }

        if (source instanceof Damage.EntitySource entitySource) {
            var attacker = entitySource.getRef();

            if (store.getComponent(attacker, Player.getComponentType()) != null) {
                // if attacker is a player,
                return;
            }
        }

        var tracker = player.getWorldMapTracker();
        var zone = tracker.getCurrentZone();
        if (zone == null) {
            return;
        }

        var inventory = player.getInventory();
        var armor = inventory.getArmor();

        var tierHelmet = ArmorRegistry.getArmorLevel(armor.getItemStack((short) 0));
        var tierChest = ArmorRegistry.getArmorLevel(armor.getItemStack((short) 1));
        var tierGloves = ArmorRegistry.getArmorLevel(armor.getItemStack((short) 2));
        var tierLegs = ArmorRegistry.getArmorLevel(armor.getItemStack((short) 3));

        var desiredTier = getRequiredLevel(zone.regionName());
        float damageMultiplier = 1f;

        if (tierHelmet < desiredTier) {
            damageMultiplier += 0.30f;
        }
        if (tierChest < desiredTier) {
            damageMultiplier += 0.5f;
        }
        if (tierGloves < desiredTier) {
            damageMultiplier += 0.20f;
        }
        if (tierLegs < desiredTier) {
            damageMultiplier += 0.5f;
        }

        damage.setAmount(damage.getAmount() * damageMultiplier);
    }

    @Override
    public SystemGroup<EntityStore> getGroup() {
        return DamageModule.get().getGatherDamageGroup();
    }

    @NullableDecl
    @Override
    public Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }
}
