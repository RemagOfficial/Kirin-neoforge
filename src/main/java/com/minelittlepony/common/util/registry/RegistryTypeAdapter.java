package com.minelittlepony.common.util.registry;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiFunction;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import net.minecraft.resources.ResourceLocation;

public class RegistryTypeAdapter<T> extends TypeAdapter<T> {

    private final Object registry;

    public static <T> TypeAdapter<T> of(Object registry) {
        return new RegistryTypeAdapter<>(registry);
    }

    public static <T> TypeAdapter<T> of(Object registry, BiFunction<String, Object, T> defaultValue) {
        return new RegistryTypeAdapter<>(registry) {
            @Override
            public T read(JsonReader in) throws IOException {
                String s = in.nextString();
                if (s == null) {
                    return null;
                }
                String ls = s.toLowerCase(Locale.ROOT);
                return RegistryTypeAdapter.<T>getOptional(registry, ResourceLocation.parse(ls))
                        .orElseGet(() -> defaultValue.apply(ls, registry));
            }
        };
    }

    protected RegistryTypeAdapter(Object registry) {
        this.registry = registry;
    }

    @Override
    public void write(JsonWriter out, T value) throws IOException {
        if (value != null) {
            ResourceLocation id = getKey(registry, value);
            if (id != null) {
                out.value(String.valueOf(id));
                return;
            }
        }
        out.nullValue();
    }

    @Override
    public T read(JsonReader in) throws IOException {
        String s = in.nextString();
        return s == null ? null
                : RegistryTypeAdapter.<T>getOptional(registry, ResourceLocation.parse(s.toLowerCase(Locale.ROOT))).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<T> getOptional(Object registry, ResourceLocation id) {
        try {
            Method method = registry.getClass().getMethod("getOptional", ResourceLocation.class);
            Object result = method.invoke(registry, id);
            return result instanceof Optional<?> optional ? (Optional<T>)optional : Optional.empty();
        } catch (ReflectiveOperationException ignored) {
            return Optional.empty();
        }
    }

    private static ResourceLocation getKey(Object registry, Object value) {
        try {
            Method method = registry.getClass().getMethod("getKey", Object.class);
            Object result = method.invoke(registry, value);
            return result instanceof ResourceLocation location ? location : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
