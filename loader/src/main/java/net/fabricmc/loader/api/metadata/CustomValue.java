package net.fabricmc.loader.api.metadata;

import java.util.Map;

public interface CustomValue {
    CvType getType();

    CvObject getAsObject();

    boolean getAsBoolean();

    enum CvType {OBJECT, ARRAY, STRING, NUMBER, BOOLEAN, NULL}

    interface CvObject extends Iterable<Map.Entry<String, CustomValue>> {
    }
}
