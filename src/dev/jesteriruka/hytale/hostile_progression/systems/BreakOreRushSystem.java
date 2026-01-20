package dev.jesteriruka.hytale.hostile_progression.systems;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.systems.BlackboardSystems;
import dev.jesteriruka.hytale.hostile_progression.config.OreRegistry;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class BreakOreRushSystem extends BlackboardSystems.BreakBlockEventSystem {

    @Override
    public void handle(int index, @NonNullDecl ArchetypeChunk<EntityStore> archetypeChunk, @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer, @NonNullDecl BreakBlockEvent event) {
        super.handle(index, archetypeChunk, store, commandBuffer, event);

        var ref = archetypeChunk.getReferenceTo(index);
        var player = store.getComponent(ref, Player.getComponentType());

        if (player == null || player.getGameMode() == GameMode.Creative) {
            return;
        }

        int requiredLevel = OreRegistry.getOreLevel(event.getBlockType().getId());
        int handLevel = OreRegistry.getPickaxeLevel(event.getItemInHand());

        if (handLevel >= requiredLevel) {
            return;
        }

        var cds = event.getTargetBlock();
        var slices = event.getBlockType().getId().split("_");
        var rockType = slices[slices.length - 1];

        event.setCancelled(true);

        player.getWorld().setBlock(cds.x, cds.y, cds.z, "Empty");

        ItemStack rockItem = new ItemStack("Rock_"+rockType, 1);

        player.getWorld().execute(() -> {
            var holder = ItemComponent.generateItemDrop(store, rockItem, cds.toVector3d(), Vector3f.ZERO, 0, 1, 0);
            if (holder != null) {
                store.addEntity(holder, AddReason.SPAWN);
            }
        });
    }
}
