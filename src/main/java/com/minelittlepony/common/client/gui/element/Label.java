package com.minelittlepony.common.client.gui.element;

import com.minelittlepony.common.client.gui.dimension.Bounds;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A simple label for drawing text to a gui screen.
 *
 * @author Sollace
 *
 */
public class Label extends Button {

    private boolean center;

    public Label(int x, int y) {
        super(x, y);
    }

    public Label setCentered() {
        this.center = true;

        return this;
    }

    @Override
    public Bounds getBounds() {
        Bounds bounds = super.getBounds();

        Font font = Minecraft.getInstance().font;

        bounds.width = font.width(getStyle().getText());
        if (this.center) {
            bounds.left = super.getBounds().left - bounds.width / 2;
        }

        return bounds;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float partialTicks) {
        Bounds bounds = getBounds();
        int textY = (int)(bounds.top + Minecraft.getInstance().font.lineHeight / 1.5F);

        if (center) {
            drawCenteredLabel(context, getStyle().getText(), bounds.left + bounds.width / 2, textY, getStyle().getColor(), 0);
        } else {
            drawLabel(context, getStyle().getText(), bounds.left, textY, getStyle().getColor(), 0);
        }
    }
}
