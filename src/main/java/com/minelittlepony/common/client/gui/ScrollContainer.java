package com.minelittlepony.common.client.gui;

import java.util.ArrayDeque;
import java.util.Deque;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;

import com.minelittlepony.common.client.gui.dimension.Bounds;
import com.minelittlepony.common.client.gui.dimension.Padding;
import com.minelittlepony.common.client.gui.element.Scrollbar;
import com.minelittlepony.common.client.gui.scrollable.ScrollOrientation;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;

/**
 * A container implementing proper overflow mechanics and smooth scrolling.
 * Scroll amounts are determined dynamically by the bounds of the elements
 * placed inside of it and the outer dimensions of the screen and/or this container.
 * <p>
 * Can serve as your root screen or as an element inside a screen.
 *
 * @author     Sollace
 *
 */
public class ScrollContainer extends GameGui {
    /**
     * The scrollbar for this container.
     */
    public final Scrollbar verticalScrollbar = new Scrollbar(this, ScrollOrientation.VERTICAL);
    @Deprecated
    public final Scrollbar scrollbar = verticalScrollbar;

    public final Scrollbar horizontalScrollbar = new Scrollbar(this, ScrollOrientation.HORIZONTAL);

    /**
     * The external padding around this container. (default: [0,0,0,0])
     */
    public final Padding margin = new Padding(0, 0, 0, 0);

    /**
     * The ARGB colour of the background
     */
    public int backgroundColor = 0x66000000;
    /**
     * The ARGB colour of the fade at the top and bottom of this container.
     */
    public int decorationColor = 0xEE000000;

    private final Deque<Runnable> delayedCalls = new ArrayDeque<>();

    public ScrollContainer() {
        super(CommonComponents.EMPTY);
        horizontalScrollbar.layoutToEnd = true;

        init(Minecraft.getInstance(), 0, 0);
    }

    @Override
    public void init() {
        init(() -> {});
    }

    /**
     * Initialises this container.
     * Called on init to recalculate the flow of elements and append its contents.
     *
     * @param contentInitializer A method to call to initialise this element's contents.
     */
    public void init(Runnable contentInitializer) {
        clearWidgets();

        Window window = Minecraft.getInstance().getWindow();
        getBounds().width = window.getGuiScaledWidth() - margin.left - margin.right;
        getBounds().height = window.getGuiScaledHeight() - margin.top - margin.bottom;
        getBounds().top = margin.top;
        getBounds().left = margin.left;

        contentInitializer.run();

        verticalScrollbar.reposition();
        horizontalScrollbar.reposition();
        ((java.util.List)getChildElements()).add(verticalScrollbar);
        ((java.util.List)getChildElements()).add(horizontalScrollbar);
    }

    @Override
    public final void render(GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        context.enableScissor(margin.left, margin.top, margin.left + getBounds().width, margin.top + getBounds().height);

        PoseStack matrices = context.pose();
        matrices.pushPose();
        matrices.translate(getBounds().left, getBounds().top, 0);

        drawBackground(context, mouseX, mouseY, tickDelta);

        Padding padding = getContentPadding();

        matrices.pushPose();
        matrices.translate(
                getScrollX() + padding.left,
                getScrollY() + padding.top, 0);

        renderContents(context,
                mouseX < margin.left || mouseX > margin.left + getBounds().width ? -1000 : mouseX + getMouseXOffset(),
                mouseY < margin.top || mouseY > margin.top + getBounds().height ? -1000 : mouseY + getMouseYOffset(),
                tickDelta);

        matrices.popPose();

        renderScrollbar(verticalScrollbar, context,
                mouseX - margin.left,
                mouseY - margin.top,
                tickDelta
        );
        renderScrollbar(horizontalScrollbar, context,
                mouseX - margin.left,
                mouseY - margin.top,
                tickDelta
        );

        drawDecorations(context, mouseX, mouseY, tickDelta);

        matrices.popPose();

        context.disableScissor();

        drawOverlays(context, mouseX, mouseY, tickDelta);
    }

    protected void renderContents(GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        super.render(context, mouseX, mouseY, tickDelta);
    }

    @Deprecated
    @Override
    public final void renderBackground(GuiGraphics context, int mouseX, int mouseY, float tickDelta) { }

    protected void drawBackground(GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        context.fill(0, 0, getBounds().width, getBounds().height, backgroundColor);
    }

    protected void drawDecorations(GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        context.fillGradient(0, -3, getBounds().width, 5, decorationColor, 0);
        context.fillGradient(0, getBounds().height - 6, getBounds().width, getBounds().height + 3, 0, decorationColor);
    }

    protected void drawOverlays(GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        Runnable task;
        Window window = Minecraft.getInstance().getWindow();
        context.enableScissor(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight());

        while ((task = delayedCalls.poll()) != null) {
            task.run();
        }

        context.disableScissor();
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (isMouseOver(mouseX, mouseY)) {
            super.mouseDragged(mouseX + getMouseXOffset(), mouseY + getMouseYOffset(), 0, 0, 0);
        }
    }

    public int getMouseYOffset() {
        return -getBounds().top - getScrollY() - getContentPadding().top;
    }

    public int getMouseXOffset() {
        return -getBounds().left - getScrollX() - getContentPadding().left;
    }

    @Override
    public int getScrollX() {
        return -horizontalScrollbar.getScrubber().getPosition();
    }

    @Override
    public int getScrollY() {
        return -verticalScrollbar.getScrubber().getPosition();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return isMouseOver(mouseX, mouseY) && super.mouseClicked(mouseX + getMouseXOffset(), mouseY + getMouseYOffset(), button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return isMouseOver(mouseX, mouseY) && super.mouseReleased(mouseX + getMouseXOffset(), mouseY + getMouseYOffset(), button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double differX, double differY) {
        return super.mouseDragged(mouseX + getMouseXOffset(), mouseY + getMouseYOffset(), button, differX, differY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double xScroll, double yScroll) {
        verticalScrollbar.scrollBy((float)Math.signum(yScroll) * 12);
        horizontalScrollbar.scrollBy((float)Math.signum(xScroll) * 12);

        return isMouseOver(mouseX, mouseY) && super.mouseScrolled(mouseX + getMouseXOffset(), mouseY + getMouseYOffset(), xScroll, yScroll);
    }

    protected void renderOutside(GuiGraphics context, int mouseX, int mouseY, BiConsumer<Integer, Integer> renderCall) {
        delayedCalls.add(() -> {
            context.pose().pushPose();
            renderCall.accept(mouseX - getMouseXOffset(), mouseY - getMouseYOffset());
            context.pose().popPose();
        });
    }

    private static void renderScrollbar(Scrollbar scrollbar, GuiGraphics context, int mouseX, int mouseY, float tickDelta) {
        try {
            for (Method method : scrollbar.getClass().getMethods()) {
                if (method.getName().equals("render") && method.getParameterCount() == 4) {
                    method.invoke(scrollbar, context, mouseX, mouseY, tickDelta);
                    return;
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to render scrollbar", e);
        }
        throw new IllegalStateException("No compatible render method found on scrollbar");
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return getBounds().contains(mouseX, mouseY);
    }

    @Override
    public void setBounds(Bounds bounds) {
        margin.top = bounds.top;
        margin.left = bounds.left;
    }

    @Override
    protected boolean isUnFixedPosition(Bounds bound) {
        return bound != verticalScrollbar.getBounds() && bound != horizontalScrollbar.getBounds();
    }
}
