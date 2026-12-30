package net.fabricmc.loader.api.metadata;

import net.fabricmc.loader.api.Version;

public interface ModMetadata {
    String getId();

    Version getVersion();

    boolean containsCustomValue(String key);

    CustomValue getCustomValue(String key);
}
