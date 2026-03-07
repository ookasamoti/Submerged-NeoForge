package net.ookasamoti.submerged;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = SubmergedMod.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SubmergedMod.MOD_ID, value = Dist.CLIENT)
public class SubmergedModClient {
//    public SubmergedModClient(ModContainer container) {
//        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
//    }
//
//    @SubscribeEvent
//    static void onClientSetup(FMLClientSetupEvent event) {
//    }
}
