package com.minelittlepony.common.util.registry;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.Function;

import com.mojang.serialization.Lifecycle;

import net.minecraft.resources.ResourceLocation;

public interface Registries {
    /**
     * Creates a new registry with the specified id and default value.
     * Values registered to this registry become usable immediately.
     * @param <T> The type of entries this registry will contain
     * @param id The id of the registry
     * @param defaultIdFactory Factory to get the id of the supplied default value
     * @param defaultValue The default value
     * @return A new registry.
     */
    static <T> Object createDefaulted(ResourceLocation id, Function<T, ResourceLocation> defaultIdFactory, T defaultValue) {
        try {
            Object key = createRegistryKey(id);
            String defaultId = String.valueOf(defaultIdFactory.apply(defaultValue));

            Object registry = constructDefaultedRegistry(defaultId, key);
            registerDefault(registry, defaultId, defaultValue);
            return registry;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to construct defaulted registry for " + id, e);
        }
    }

    private static Object createRegistryKey(ResourceLocation id) throws ReflectiveOperationException {
        try {
            Class<?> resourceKeyClass = Class.forName("net.minecraft.resources.ResourceKey");
            Method createRegistryKey = resourceKeyClass.getMethod("createRegistryKey", ResourceLocation.class);
            return createRegistryKey.invoke(null, id);
        } catch (ClassNotFoundException e) {
            Class<?> registryKeyClass = Class.forName("net.minecraft.registry.RegistryKey");
            Method ofRegistry = registryKeyClass.getMethod("ofRegistry", id.getClass());
            return ofRegistry.invoke(null, id);
        }
    }

    private static Object constructDefaultedRegistry(String defaultId, Object key) throws ReflectiveOperationException {
        for (String className : new String[] {
                "net.minecraft.core.DefaultedMappedRegistry",
                "net.minecraft.core.DefaultedRegistry",
                "net.minecraft.registry.SimpleDefaultedRegistry"
        }) {
            try {
                Class<?> type = Class.forName(className);
                for (Constructor<?> ctor : type.getConstructors()) {
                    Class<?>[] args = ctor.getParameterTypes();
                    if (args.length == 4
                            && args[0] == String.class
                            && args[2].getName().equals("com.mojang.serialization.Lifecycle")
                            && args[3] == boolean.class) {
                        return ctor.newInstance(defaultId, key, Lifecycle.stable(), true);
                    }
                }
            } catch (ClassNotFoundException ignored) {
            }
        }
        throw new ClassNotFoundException("No compatible defaulted registry implementation found");
    }

    private static <T> void registerDefault(Object registry, String defaultId, T defaultValue) throws ReflectiveOperationException {
        ResourceLocation parsedDefault = ResourceLocation.parse(defaultId);
        for (String registryClassName : new String[] {"net.minecraft.core.Registry", "net.minecraft.registry.Registry"}) {
            try {
                Class<?> registryClass = Class.forName(registryClassName);
                for (Method method : registryClass.getMethods()) {
                    if (!method.getName().equals("register") || method.getParameterCount() != 3) {
                        continue;
                    }
                    try {
                        method.invoke(null, registry, parsedDefault, defaultValue);
                        return;
                    } catch (IllegalArgumentException ignored) {
                        // Try next overload
                    }
                }
            } catch (ClassNotFoundException ignored) {
            }
        }
        throw new NoSuchMethodException("No compatible Registry.register overload found");
    }
}
