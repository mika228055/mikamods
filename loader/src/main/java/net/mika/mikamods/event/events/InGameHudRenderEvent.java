package net.mika.mikamods.event.events;

import net.mika.mikamods.event.Event;
import net.minecraft.client.util.math.MatrixStack;

public class InGameHudRenderEvent extends Event {
    public MatrixStack stack;
    public float tickDelta;
}
