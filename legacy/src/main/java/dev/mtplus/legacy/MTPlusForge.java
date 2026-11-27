package dev.mtplus.legacy;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = MTPlusForge.MOD_ID, name = "MT+", version = "1.0.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public final class MTPlusForge {
    public static final String MOD_ID = "mtplus";
    private final LegacyInputHandler input = new LegacyInputHandler();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LegacyConfig.load();
        MinecraftForge.EVENT_BUS.register(input);
        FMLCommonHandler.instance().bus().register(input);
    }

}
