package dev.blockexception.bexceptmod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = BExceptMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class BExceptModForgeModEvents {
	private BExceptModForgeModEvents() {
	}

	@SubscribeEvent
	static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		BExceptModForgeClient.registerKeyMappings(event);
	}

	@SubscribeEvent
	static void setupClient(FMLClientSetupEvent event) {
		event.enqueueWork(BExceptModForgeClient::registerConfigScreen);
	}
}
