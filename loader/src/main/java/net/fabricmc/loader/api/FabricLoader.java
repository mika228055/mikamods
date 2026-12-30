package net.fabricmc.loader.api;

import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.mika.mikamods.api.Util;
import net.mika.mikamods.loader.ModLoader;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

/** Only the parts of Fabric Loader that converted mods (Sodium) call. */
public interface FabricLoader {
    static FabricLoader getInstance() {
        return new FabricLoader() {
        };
    }

    default Path getConfigDir() {
        return Util.configDir;
    }

    /** Used for per-mod option overrides, which MikaMods doesn't have. */
    default Collection<ModContainer> getAllMods() {
        return Collections.emptyList();
    }

    default Optional<ModContainer> getModContainer(String id) {
        return ModLoader.getMods().stream()
                .filter(mod -> mod.id.equals(id))
                .findFirst()
                .map(mod -> () -> new ModMetadata() {
                    public String getId() {
                        return mod.id;
                    }

                    public Version getVersion() {
                        return () -> mod.version;
                    }

                    public boolean containsCustomValue(String key) {
                        return false;
                    }

                    public CustomValue getCustomValue(String key) {
                        return null;
                    }
                });
    }
}
