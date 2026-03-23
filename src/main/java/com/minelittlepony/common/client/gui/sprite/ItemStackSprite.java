package com.minelittlepony.common.client.gui.sprite;

import com.minelittlepony.common.client.gui.OutsideWorldRenderer;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ItemStackSprite implements ISprite {

    private ItemStack stack = ItemStack.EMPTY;

    private int tint = 0xFFFFFFFF;

    private boolean renderFailed;
    private boolean needsWorld;

    public ItemStackSprite setStack(ItemLike iitem) {
        return setStack(new ItemStack(iitem));
    }

    public ItemStackSprite setStack(ItemStack stack) {
        this.stack = stack;
        renderFailed = false;
        needsWorld = false;

        return setTint(tint);
    }

    public ItemStackSprite setTint(int tint) {
        this.tint = tint;
        return this;
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int mouseX, int mouseY, float partialTicks) {
        if (renderFailed) {
            return;
        }

        if (!needsWorld) {
            try {
                context.renderItem(stack, x + 2, y + 2);
                RenderSystem.disableDepthTest();
                return;
            } catch (Throwable ignored) {
                needsWorld = true;
            }
        }

        try {
            OutsideWorldRenderer.configure(null);
            context.renderItem(stack, x + 2, y + 2);
            RenderSystem.disableDepthTest();
        } catch (Throwable ignored) {
            renderFailed = true;
        }
    }
}
