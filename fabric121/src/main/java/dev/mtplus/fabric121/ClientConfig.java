package dev.mtplus.fabric121;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Small startup-loaded config; input callbacks only read immutable booleans. */
final class ClientConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("mtplus");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mtplus.json");

    static final ClientConfig INSTANCE = load();
    final boolean leftDrag;
    final boolean rightDrag;
    final boolean shiftDrag;

    private ClientConfig(boolean leftDrag, boolean rightDrag, boolean shiftDrag) {
        this.leftDrag = leftDrag;
        this.rightDrag = rightDrag;
        this.shiftDrag = shiftDrag;
    }

    private static ClientConfig load() {
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                Values values = GSON.fromJson(reader, Values.class);
                if (values != null) return new ClientConfig(values.leftDrag, values.rightDrag, values.shiftDrag);
            } catch (IOException | RuntimeException exception) {
                LOGGER.warn("Could not read {}; using MT+ defaults", FILE, exception);
            }
        }
        ClientConfig defaults = new ClientConfig(true, true, true);
        defaults.save();
        return defaults;
    }

    private void save() {
        try {
            Path parent = FILE.getParent();
            if (parent != null) Files.createDirectories(parent);
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(new Values(leftDrag, rightDrag, shiftDrag), writer);
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not write {}; MT+ will use in-memory defaults", FILE, exception);
        }
    }

    private static final class Values {
        boolean leftDrag = true;
        boolean rightDrag = true;
        boolean shiftDrag = true;
        Values() { }
        Values(boolean leftDrag, boolean rightDrag, boolean shiftDrag) {
            this.leftDrag = leftDrag;
            this.rightDrag = rightDrag;
            this.shiftDrag = shiftDrag;
        }
    }
}
