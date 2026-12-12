package ru.rpmrp.assistant;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RpmRpAssistant.MOD_ID)
public class RpmRpAssistant {
    public static final String MOD_ID = "rpm_rp_assistant";
    public RpmRpAssistant() {
        ClientEvents.register();
    }
}
