package ru.rpmrp.assistant;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = RpmRpAssistant.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public class ClientEvents {
    private static KeyMapping openKey;
    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientEvents::registerKeys);
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
    }
    private static void registerKeys(RegisterKeyMappingsEvent event) {
        openKey = new KeyMapping("key.rpm_rp_assistant.open", GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.rpm_rp_assistant");
        event.register(openKey);
    }
    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (openKey != null && openKey.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null) mc.setScreen(new RpMenuScreen());
        }
    }
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) SequenceRunner.tick();
    }
}
