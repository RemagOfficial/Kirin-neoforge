package com.minelittlepony.common.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;

@FunctionalInterface
public interface ScreenInitCallback {
    Event EVENT = new Event();

    void init(Screen screen, ButtonList buttons);

    interface ButtonList {
        /**
         * Adds a button to this screen.
         * <p>
         * Made public to help with mod development.
         */
        <T extends GuiEventListener & Renderable & NarratableEntry> T addButton(T button);
    }

    final class Event {
        private final List<ScreenInitCallback> listeners = new CopyOnWriteArrayList<>();

        public void register(ScreenInitCallback callback) {
            listeners.add(callback);
        }

        public ScreenInitCallback invoker() {
            return (screen, buttons) -> {
                for (ScreenInitCallback event : listeners) {
                    event.init(screen, buttons);
                }
            };
        }
    }
}
