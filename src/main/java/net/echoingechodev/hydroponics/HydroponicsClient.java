package net.echoingechodev.hydroponics;

import net.createmod.ponder.foundation.PonderIndex;
import net.echoingechodev.hydroponics.fluids.ModFluids;
import net.echoingechodev.hydroponics.ponders.ModPonders;
import net.echoingechodev.hydroponics.ponders.PonderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import static net.echoingechodev.hydroponics.Hydroponics.isCreateLoaded;
import static net.echoingechodev.hydroponics.Hydroponics.isPonderLoaded;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Hydroponics.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Hydroponics.MODID, value = Dist.CLIENT)
public class HydroponicsClient {
    public HydroponicsClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        Hydroponics.LOGGER.info("HELLO FROM CLIENT SETUP");
        Hydroponics.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

        ItemBlockRenderTypes.setRenderLayer(ModFluids.NUTRIENT_WATER.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModFluids.NUTRIENT_WATER_FLOWING.get(), RenderType.translucent());

        if (isPonderLoaded || isCreateLoaded) {
            PonderCompat.register();
        }
    }
}
