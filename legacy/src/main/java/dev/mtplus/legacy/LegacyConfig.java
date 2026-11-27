package dev.mtplus.legacy;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

final class LegacyConfig {
    private static final Configuration CONFIG = new Configuration(new File("config/mtplus.cfg"));
    static boolean leftDrag;
    static boolean rightDrag;
    static boolean shiftDrag;

    static void load() {
        try {
            CONFIG.load();
            leftDrag = CONFIG.get("general", "leftDrag", true, "Enable left-button drag merge; hold Shift to quick-move.").getBoolean(true);
            rightDrag = CONFIG.get("general", "rightDrag", true, "Enable right-button one-item drag placement.").getBoolean(true);
            shiftDrag = CONFIG.get("general", "shiftDrag", true, "Enable Shift-left-drag quick-move.").getBoolean(true);
        } finally {
            if (CONFIG.hasChanged()) CONFIG.save();
        }
    }

    private LegacyConfig() { }
}
