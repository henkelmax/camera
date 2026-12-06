package de.maxhenkel.camera;

import com.mojang.blaze3d.platform.NativeImage;
import de.maxhenkel.camera.net.MessageRequestImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TextureCache {

    private Map<UUID, CameraTextureObject> clientImageCache;
    private Map<UUID, Identifier> clientResourceCache;
    private Map<UUID, Long> awaitingImages;

    public static TextureCache instance;

    public TextureCache() {
        clientImageCache = new HashMap<>();
        clientResourceCache = new HashMap<>();
        awaitingImages = new HashMap<>();
    }

    public void addImage(UUID uuid, BufferedImage image) {
        if (awaitingImages.containsKey(uuid)) {
            awaitingImages.remove(uuid);
        }

        Identifier resourceLocation = Identifier.fromNamespaceAndPath(CameraMod.MODID, "texures/camera/" + uuid.toString());
        NativeImage nativeImage = ImageTools.toNativeImage(image);
        CameraTextureObject cameraTextureObject = new CameraTextureObject(nativeImage, TextureResources.from2dImage(resourceLocation::toString, nativeImage));
        CameraTextureObject previous = clientImageCache.put(uuid, cameraTextureObject);
        if (previous != null) {
            previous.close();
        }
        clientResourceCache.put(uuid, resourceLocation);
        Minecraft.getInstance().getTextureManager().registerProvider(resourceLocation, new ExternalTextureProvider(cameraTextureObject.texture()));
    }

    public Identifier getImage(UUID uuid) {
        CameraTextureObject cameraTextureObject = clientImageCache.get(uuid);

        if (checkImage(uuid, cameraTextureObject)) {
            return null;
        }
        return clientResourceCache.get(uuid);
    }

    private boolean checkImage(UUID uuid, CameraTextureObject cameraTextureObject) {
        if (cameraTextureObject == null) {
            if (awaitingImages.containsKey(uuid)) {
                if (awaitingImages.get(uuid).longValue() + 10_000 > System.currentTimeMillis()) {
                    return true;
                }
            }
            awaitingImages.put(uuid, System.currentTimeMillis());
            ClientPacketDistributor.sendToServer(new MessageRequestImage(uuid));

            return true;
        }
        return false;
    }

    public NativeImage getNativeImage(UUID uuid) {
        CameraTextureObject cameraTextureObject = clientImageCache.get(uuid);

        if (checkImage(uuid, cameraTextureObject)) {
            return null;
        }
        return cameraTextureObject.image();
    }

    private record CameraTextureObject(NativeImage image, TextureResources texture) {
        public void close() {
            image.close();
            texture.close();
        }
    }

    public static TextureCache instance() {
        if (instance == null) {
            instance = new TextureCache();
        }
        return instance;
    }

}
