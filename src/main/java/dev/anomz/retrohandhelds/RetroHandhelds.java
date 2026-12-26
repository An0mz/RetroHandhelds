package dev.anomz.retrohandhelds;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.anomz.retrohandhelds.network.AssignRomPayload;
import dev.anomz.retrohandhelds.network.ShareStripPayload;
import net.minecraft.world.entity.player.Player;

/** What both loaders' entry points share. */
public final class RetroHandhelds {
    public static final String MODID = "retrohandhelds";
    public static final Logger LOGGER = LogUtils.getLogger();

    private RetroHandhelds() {
    }

    public static void init() {
        RetroRegistries.init();
    }

    /** Server side. */
    public static void onLoggedOut(Player player) {
        AssignRomPayload.forget(player);
        ShareStripPayload.forget(player);
    }
}
