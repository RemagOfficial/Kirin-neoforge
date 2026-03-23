package com.minelittlepony.common.client.gui.sprite;

import java.lang.reflect.Method;

import com.minelittlepony.common.client.gui.dimension.Bounds;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class TextureSprite implements ISprite {

    private ResourceLocation texture = ResourceLocation.withDefaultNamespace("widget/button");

    private final Bounds bounds = new Bounds(0, 0, 0, 0);
    private final Bounds textureBounds = new Bounds(0, 0, 256, 256);

    public TextureSprite setPosition(int x, int y) {
        bounds.left = x;
        bounds.top = y;

        return this;
    }

    public TextureSprite setSize(int width, int height) {
        bounds.width = width;
        bounds.height = height;

        return this;
    }

    public TextureSprite setTexture(ResourceLocation texture) {
        this.texture = texture;

        return this;
    }

    public TextureSprite setTextureOffset(int x, int y) {
        textureBounds.left = x;
        textureBounds.top = y;

        return this;
    }

    public TextureSprite setTextureSize(int width, int height) {
        textureBounds.width = width;
        textureBounds.height = height;

        return this;
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float partialTicks) {
        int drawX = x + bounds.left;
        int drawY = y + bounds.top;

        // Try common Mojmap GUI texture methods without hard-coding one mapping-specific signature.
        if (invoke(context, "blit", texture, drawX, drawY,
                textureBounds.left, textureBounds.top,
                bounds.width, bounds.height,
                textureBounds.width, textureBounds.height)) {
            return;
        }

        invoke(context, "drawTexture", texture, drawX, drawY,
                0,
                textureBounds.left, textureBounds.top,
                bounds.width, bounds.height,
                textureBounds.width, textureBounds.height);
    }

    private static boolean invoke(Object target, String methodName, Object... args) {
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(methodName) || method.getParameterCount() != args.length) {
                continue;
            }
            try {
                method.invoke(target, args);
                return true;
            } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
                // Try next overload.
            }
        }
        return false;
    }

    @Override
    public Bounds getBounds() {
        return bounds;
    }

    @Override
    public void setBounds(Bounds bounds) {
        setPosition(bounds.left, bounds.top);
    }
}
