package dev.blockexception.bexceptmod;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;

@Mod.EventBusSubscriber(modid = BExceptMod.MOD_ID, value = Dist.CLIENT)
final class BExceptModForgeClient {
	private static final int PADDING = 5;
	private static final int LINE_HEIGHT = 10;
	private static final KeyMapping TOGGLE_GAMMA = new KeyMapping(
			"key.bexceptmod.toggle_gamma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.bexceptmod"
	);
	private static final KeyMapping TOGGLE_PERFORMANCE = new KeyMapping(
			"key.bexceptmod.toggle_performance", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.bexceptmod"
	);

	static {
		BExceptModForgeState.initialize();
	}

	private BExceptModForgeClient() {
	}

	@SubscribeEvent
	static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			BExceptModForgeState.tick(Minecraft.getInstance());
		}
	}

	@SubscribeEvent
	static void onRenderGui(RenderGuiEvent.Post event) {
		renderStats(event.getGuiGraphics());
	}

	static KeyMapping getGammaKeyMapping() {
		return TOGGLE_GAMMA;
	}

	static KeyMapping getPerformanceKeyMapping() {
		return TOGGLE_PERFORMANCE;
	}

	static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(TOGGLE_GAMMA);
		event.register(TOGGLE_PERFORMANCE);
	}

	static void registerConfigScreen() {
		ModLoadingContext.get().registerExtensionPoint(
				ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> createConfigScreen(parent))
		);
	}

	private static Screen createConfigScreen(Screen parent) {
		if (ModList.get().isLoaded("cloth_config")) {
			return BExceptModForgeConfigScreen.create(parent);
		}
		return new MissingConfigDependencyScreen(parent);
	}

	private static void renderStats(GuiGraphics graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		List<String> lines = BExceptModForgeState.getHudLines();
		if (lines.isEmpty()) {
			return;
		}

		int widestLine = 0;
		for (String line : lines) {
			widestLine = Math.max(widestLine, minecraft.font.width(line));
		}

		int right = graphics.guiWidth() - 6;
		int left = right - widestLine - PADDING * 2;
		int top = 6;
		graphics.fill(left, top, right, top + LINE_HEIGHT * lines.size() + PADDING * 2, 0x90000000);
		for (int i = 0; i < lines.size(); i++) {
			graphics.drawString(minecraft.font, lines.get(i), left + PADDING, top + PADDING + i * LINE_HEIGHT, 0xFFFFFFFF);
		}
	}

	private static final class MissingConfigDependencyScreen extends Screen {
		private final Screen parent;

		private MissingConfigDependencyScreen(Screen parent) {
			super(BExceptModTranslations.text("bexceptmod.config.title"));
			this.parent = parent;
		}

		@Override
		protected void init() {
			addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
					BExceptModTranslations.text("bexceptmod.config.back"),
					button -> Minecraft.getInstance().setScreen(parent)
			).bounds(width / 2 - 100, height / 2 + 20, 200, 20).build());
		}

		@Override
		public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
			super.render(graphics, mouseX, mouseY, delta);
			Component message = BExceptModTranslations.text("bexceptmod.config.missing_cloth");
			graphics.drawString(font, message, width / 2 - font.width(message) / 2, height / 2 - 12, 0xFFFFFFFF);
		}
	}
}
