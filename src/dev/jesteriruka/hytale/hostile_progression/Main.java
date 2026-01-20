package dev.jesteriruka.hytale.hostile_progression;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import dev.jesteriruka.hytale.hostile_progression.systems.ArmorRushSystem;
import dev.jesteriruka.hytale.hostile_progression.systems.BreakOreRushSystem;
import dev.jesteriruka.hytale.hostile_progression.systems.DamageOreRushSystem;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class Main extends JavaPlugin {

    public Main(@NonNullDecl JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void start() {
        getEntityStoreRegistry().registerSystem(new ArmorRushSystem());
        getEntityStoreRegistry().registerSystem(new BreakOreRushSystem());
        getEntityStoreRegistry().registerSystem(new DamageOreRushSystem());
    }
}
