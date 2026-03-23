package com.minelittlepony.common.client.gui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.apache.commons.lang3.ObjectUtils;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Utility for rendering objects such as ItemStacks, Entities, and BlockEntities, when there is no client world running.
 * <p>
 * This class performs all the neccessary setup to ensure the above objects render correctly.
 *
 * @author     Sollace
 *
 */
public class OutsideWorldRenderer {
    /**
     * Gets a pre-configured BlockEntityRenderDispatcher
     * for rendering BlockEntities outside of the world.
     * <p>
     *
     * @param world An optional World instance to configure the renderer against. May be null.
     *
     * @return a pre-configured BlockEntityRenderDispatcher
     */
    @Nullable
    public static Object configure(@Nullable Level world) {
        Minecraft mc = Minecraft.getInstance();
        Object dispatcher = invoke(mc, "getBlockEntityRenderDispatcher");
        if (dispatcher == null) {
            return null;
        }

        world = ObjectUtils.firstNonNull(readLevel(dispatcher), world, mc.level);

        Object gameRenderer = readField(mc, "gameRenderer");
        Object camera = gameRenderer == null ? null : invoke(gameRenderer, "getMainCamera", "getCamera");
        Object hitResult = readField(mc, "hitResult", "crosshairTarget");
        Object cameraEntity = invoke(mc, "getCameraEntity");

        invoke(dispatcher, new String[] {"prepare", "configure"}, world, camera, hitResult);
        Object entityDispatcher = invoke(mc, "getEntityRenderDispatcher");
        if (entityDispatcher != null) {
            invoke(entityDispatcher, new String[] {"prepare", "configure"}, world, camera, cameraEntity);
        }

        return dispatcher;
    }

    /**
     * Renders a ItemStack to the screen.
     *
     * @param stack The stack to render.
     * @param x The left-X position (in pixels)
     * @param y The top-Y position (in pixels)
     */
    public static void renderStack(GuiGraphics context, ItemStack stack, int x, int y) {
        try {
            configure(null);
        } catch (Throwable ignored) {}
        invoke(context, new String[] {"renderItem", "drawItem"}, stack, x, y);
    }

    @Nullable
    private static Level readLevel(Object target) {
        Object level = readField(target, "level", "world");
        return level instanceof Level l ? l : null;
    }

    @Nullable
    private static Object readField(Object target, String... fieldNames) {
        for (String fieldName : fieldNames) {
            Class<?> type = target.getClass();
            while (type != null) {
                try {
                    Field field = type.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return field.get(target);
                } catch (ReflectiveOperationException ignored) {
                    type = type.getSuperclass();
                }
            }
        }
        return null;
    }

    @Nullable
    private static Object invoke(Object target, String... methodNames) {
        return invoke(target, methodNames, new Object[0]);
    }

    @Nullable
    private static Object invoke(Object target, String[] methodNames, Object... args) {
        for (String methodName : methodNames) {
            for (Method method : target.getClass().getMethods()) {
                if (!method.getName().equals(methodName) || method.getParameterCount() != args.length) {
                    continue;
                }
                try {
                    return method.invoke(target, args);
                } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
                    // Try next overload.
                }
            }
        }
        return null;
    }
}
