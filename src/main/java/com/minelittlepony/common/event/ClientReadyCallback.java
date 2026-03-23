package com.minelittlepony.common.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.client.Minecraft;

/**
 * Callback for the first tick on the client. Call {@link Handler#register()} to register
 */
@Deprecated
public interface ClientReadyCallback {

    Event EVENT = new Event();

    void onClientPostInit(Minecraft client);

    class Handler {

        private static Handler instance;

        private boolean firstTick = true;

        private Handler() {
        }

        /**
         * Call this at least once to register the base event.
         */
        public static void register() {
            // make sure to only register once
            if (instance == null) {
                instance = new Handler();
            }
        }

        /**
         * Should be called from a client tick hook.
         */
        public static void onClientTick(Minecraft client) {
            if (instance != null && instance.firstTick) {
                ClientReadyCallback.EVENT.invoker().onClientPostInit(client);
                instance.firstTick = false;
            }
        }
    }

    final class Event {
        private final List<ClientReadyCallback> listeners = new CopyOnWriteArrayList<>();

        public void register(ClientReadyCallback callback) {
            listeners.add(callback);
        }

        public ClientReadyCallback invoker() {
            return client -> {
                for (ClientReadyCallback event : listeners) {
                    event.onClientPostInit(client);
                }
            };
        }
    }
}
