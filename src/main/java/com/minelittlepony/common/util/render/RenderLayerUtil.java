package com.minelittlepony.common.util.render;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public interface RenderLayerUtil {
    static Optional<ResourceLocation> getTexture(RenderType layer) {
        return findTexture(layer)
                .or(() -> findTexture(readField(layer, "renderSetup").orElse(null)))
                .or(() -> findTexture(readField(layer, "state").orElse(null)));
    }

    private static Optional<ResourceLocation> findTexture(Object value) {
        switch (value) {
            case null -> {
                return Optional.empty();
            }
            case ResourceLocation location -> {
                return Optional.of(location);
            }
            case Optional<?> optional -> {
                return optional.flatMap(RenderLayerUtil::findTexture);
            }
            case Map<?, ?> map -> {
                Object sampler = map.containsKey("Sampler0") ? map.get("Sampler0") : map.values().stream().findFirst().orElse(null);
                return findTexture(sampler);
            }
            default -> {
            }
        }

        for (String methodName : new String[] {"location", "getId", "texture", "getTexture"}) {
            Optional<ResourceLocation> location = invoke(value, methodName).flatMap(RenderLayerUtil::findTexture);
            if (location.isPresent()) {
                return location;
            }
        }

        for (String fieldName : new String[] {"textures", "texture", "textureState", "cutoutTexture"}) {
            Optional<ResourceLocation> location = readField(value, fieldName).flatMap(RenderLayerUtil::findTexture);
            if (location.isPresent()) {
                return location;
            }
        }

        return Optional.empty();
    }

    private static Optional<Object> invoke(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName);
            method.setAccessible(true);
            return Optional.ofNullable(method.invoke(target));
        } catch (ReflectiveOperationException ignored) {
            return Optional.empty();
        }
    }

    private static Optional<Object> readField(Object target, String fieldName) {
        if (target == null) {
            return Optional.empty();
        }
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return Optional.ofNullable(field.get(target));
            } catch (ReflectiveOperationException ignored) {
                type = type.getSuperclass();
            }
        }
        return Optional.empty();
    }
}
