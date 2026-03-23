package com.minelittlepony.common.client.gui.element;

import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;

/**
 * Also a slider, but conveniently works with Enum values.
 *
 * @author Sollace
 */
public class EnumSlider<T extends Enum<T>> extends AbstractSlider<T> {

    private final T[] values;
    private boolean focused;

    public EnumSlider(int x, int y, Supplier<T> value) {
        this(x, y, Objects.requireNonNull(value.get(), "value was null"));
    }

    @SuppressWarnings("unchecked")
    public EnumSlider(int x, int y, T value) {
        super(x, y, 0, value.getClass().getEnumConstants().length - 1, value);
        values = (T[])value.getClass().getEnumConstants();

        // Keep label text in sync without relying on legacy Text-typed formatter.
        onUpdate(s -> s.getStyle().setText(Component.literal(getValue().name())));
    }

    @Override
    protected float valueToFloat(T value) {
        return value.ordinal();
    }

    @Override
    protected T floatToValue(float value) {
        value = Math.round(value);

        while (value < 0) {
            value += values.length;
        }

        return values[(int)value % values.length];
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }
}
