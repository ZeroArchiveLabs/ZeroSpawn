package mino.dx.curseletcraft.zerospawn.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

@SuppressWarnings("unused")
public final class ComponentUtils {
    private ComponentUtils() {}
    private static final MiniMessage mm = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer plainText = PlainTextComponentSerializer.plainText();

    public static Component deserialize(String ctx) {
        if (ctx == null || ctx.isEmpty()) {
            return Component.empty();
        }
        return mm.deserialize(ctx);
    }

    public static String serialize(Component component) {
        if (component == null) {
            return "";
        }
        return mm.serialize(component);
    }

    public static String toPlain(Component component) {
        if (component == null) {
            return "";
        }
        return plainText.serialize(component);
    }

    public static Component concat(Component component1, Component component2) {
        if (component1 == null) return component2;
        if (component2 == null) return component1;
        return component1.append(component2);
    }
}