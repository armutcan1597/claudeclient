package com.claudeclient.modules;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;

/**
 * Access to the texture fields of NetworkPlayerInfo without hard coded
 * (obfuscated) field names. Each candidate is verified through the public getter.
 */
final class PlayerTextures {
    enum Slot { SKIN, CAPE, MODEL }

    /** One writable texture value: a plain field, or one key of a map field. */
    static final class Handle {
        private final Field field;
        private final Object mapKey;

        private Handle(Field field, Object mapKey) {
            this.field = field;
            this.mapKey = mapKey;
        }

        Object get(NetworkPlayerInfo info) throws IllegalAccessException {
            Object value = field.get(info);
            return mapKey == null ? value : ((Map<?, ?>) value).get(mapKey);
        }

        @SuppressWarnings("unchecked")
        void set(NetworkPlayerInfo info, Object value) throws IllegalAccessException {
            if (mapKey == null) {
                field.set(info, value);
                return;
            }
            Map<Object, Object> map = (Map<Object, Object>) field.get(info);
            if (value == null) map.remove(mapKey);
            else map.put(mapKey, value);
        }
    }

    private static Object read(NetworkPlayerInfo info, Slot slot) {
        if (slot == Slot.SKIN) return info.getLocationSkin();
        if (slot == Slot.CAPE) return info.getLocationCape();
        return info.getSkinType();
    }

    static Handle find(NetworkPlayerInfo info, Slot slot) throws IllegalAccessException {
        Object probe = slot == Slot.MODEL ? "claude_probe" : new ResourceLocation("claudeclient", "probe");
        Class<?> type = slot == Slot.MODEL ? String.class : ResourceLocation.class;
        for (Field f : NetworkPlayerInfo.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            if (f.getType() == type) {
                Handle h = new Handle(f, null);
                if (matches(info, slot, h, probe)) return h;
            } else if (slot != Slot.MODEL && Map.class.isAssignableFrom(f.getType())) {
                Class<?> keys = com.mojang.authlib.minecraft.MinecraftProfileTexture.Type.class;
                for (Object key : keys.getEnumConstants()) {
                    Handle h = new Handle(f, key);
                    if (matches(info, slot, h, probe)) return h;
                }
            }
        }
        return null;
    }

    private static boolean matches(NetworkPlayerInfo info, Slot slot, Handle h, Object probe) throws IllegalAccessException {
        Object old = h.get(info);
        h.set(info, probe);
        try {
            return probe.equals(read(info, slot));
        } finally {
            h.set(info, old);
        }
    }

    private PlayerTextures() {}
}
