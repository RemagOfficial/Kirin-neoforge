package com.minelittlepony.common.client.gui.element;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * A slider for sliding.
 *
 * @author Sollace
 */
public class Slider extends AbstractSlider<Float> {
    private boolean focused;

    public Slider(int x, int y, float min, float max, Supplier<? extends Number> value) {
        this(x, y, min, max, Objects.requireNonNull(value.get(), "value was null").floatValue());
    }

    public Slider(int x, int y, float min, float max, float value) {
        super(x, y, min, max, value);
    }

    @Override
    protected float valueToFloat(Float value) {
        return value;
    }

    @Override
    protected Float floatToValue(float value) {
        return value;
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
