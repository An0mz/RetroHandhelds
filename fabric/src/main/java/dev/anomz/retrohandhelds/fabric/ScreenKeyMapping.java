package dev.anomz.retrohandhelds.fabric;

import net.minecraft.client.KeyMapping;

/**
 * A key only the emulator screen reads. Vanilla lets one mapping own each key in the world, so these
 * are kept out of that lookup (KeyMappingMixin); otherwise F5 and Tab would stop working there.
 */
public final class ScreenKeyMapping extends KeyMapping {
    public ScreenKeyMapping(String name, int key, String category) {
        super(name, key, category);
    }
}
