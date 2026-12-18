package de.maxhenkel.camera;

import de.maxhenkel.camera.entities.ImageRenderer;
import de.maxhenkel.camera.gui.*;
import de.maxhenkel.camera.items.render.ImageSpecialRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.lwjgl.sdl.SDLScancode;

import java.util.List;
import java.util.UUID;

@Mod(value = CameraMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CameraMod.MODID, value = Dist.CLIENT)
public class CameraClientMod {

    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(CameraMod.MODID);
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(CameraMod.MODID);
    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERERS = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, CameraMod.MODID);

    public static KeyMapping KEY_NEXT;
    public static KeyMapping KEY_PREVIOUS;

    public CameraClientMod(IEventBus eventBus) {
        ENTITY_RENDERERS.register(eventBus);
        MENU_SCREENS.register(eventBus);
        SPECIAL_MODEL_RENDERERS.register(eventBus);

        ENTITY_RENDERERS.registerRenderer(CameraMod.IMAGE_ENTITY_TYPE, ImageRenderer::new);

        MENU_SCREENS.<AlbumInventoryContainer, AlbumInventoryScreen>registerScreen(CameraMod.ALBUM_INVENTORY_CONTAINER, AlbumInventoryScreen::new);
        MENU_SCREENS.<AlbumContainer, LecternAlbumScreen>registerScreen(CameraMod.ALBUM_CONTAINER, LecternAlbumScreen::new);

        SPECIAL_MODEL_RENDERERS.register("image", () -> ImageSpecialRenderer.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    static void clientSetup(FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.register(new ClientEvents());
    }

    @SubscribeEvent
    static void registerKeyBinds(RegisterKeyMappingsEvent event) {
        KEY_NEXT = new KeyMapping("key.next_image", SDLScancode.SDL_SCANCODE_DOWN, KeyMapping.Category.MISC);
        KEY_PREVIOUS = new KeyMapping("key.previous_image", SDLScancode.SDL_SCANCODE_UP, KeyMapping.Category.MISC);
        event.register(KEY_NEXT);
        event.register(KEY_PREVIOUS);
    }

    public static void openImageScreen(ItemStack stack) {
        Minecraft.getInstance().gui.setScreen(new ImageScreen(stack));
    }

    public static void openAlbumScreen(List<UUID> images) {
        Minecraft.getInstance().gui.setScreen(new AlbumScreen(images));
    }

    public static void openResizeFrameScreen(UUID id) {
        Minecraft.getInstance().gui.setScreen(new ResizeFrameScreen(id));
    }

    public static void openCameraScreen(String currentShader) {
        Minecraft.getInstance().gui.setScreen(new CameraScreen(currentShader));
    }

}
