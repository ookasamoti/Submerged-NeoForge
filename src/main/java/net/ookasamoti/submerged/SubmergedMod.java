package net.ookasamoti.submerged;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.ookasamoti.submerged.statement.api.SubmergedStateRefresher;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(SubmergedMod.MOD_ID)
public class SubmergedMod {
    public static final String MOD_ID = "submerged";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SubmergedMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
//        NeoForge.EVENT_BUS.register(this);
//
//        // Register the item to a creative tab
//        modEventBus.addListener(this::addCreative);
//
//        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
//        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("Submerged test: adding WATERLOGGED to target blocks");

            for (Block block : SubmergedTargetBlocks.blocks()) {
                SubmergedStateRefresher.INSTANCE.addBlockProperty(
                        block,
                        BlockStateProperties.WATERLOGGED,
                        false
                );
            }
            SubmergedStateRefresher.INSTANCE.reorderBlockStates();
        });
    }

//    // Add the example block item to the building blocks tab
//    private void addCreative(BuildCreativeModeTabContentsEvent event) {
//    }
//
//    // You can use SubscribeEvent and let the Event Bus discover methods to call
//    @SubscribeEvent
//    public void onServerStarting(ServerStartingEvent event) {
//    }
}
