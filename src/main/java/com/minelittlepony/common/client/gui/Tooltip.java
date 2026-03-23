package com.minelittlepony.common.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.minelittlepony.common.client.gui.style.IStyled;
import com.minelittlepony.common.mixin.MixinTooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public interface Tooltip extends NarratableEntry {
    Splitter LINE_SPLITTER = Splitter.onPattern("\r?\n|\\\\n");

    List<Component> getLines();

    @Override
    default void updateNarration(NarrationElementOutput narrationMsg) {
        getLines().forEach(line -> narrationMsg.add(NarratedElementType.HINT, line));
    }

    @Override
    default NarrationPriority narrationPriority() {
        return NarrationPriority.HOVERED;
    }

    @Override
    default boolean isActive() {
        return true;
    }

    default CharSequence getString() {
        return String.valueOf(getText());
    }

    default Component getText() {
        return MoreObjects.firstNonNull(stream().reduce(null, (a, b) -> a == null ? b : b == null ? a : a.copy().append("\n").append(b)), CommonComponents.EMPTY);
    }

    default Stream<Component> stream() {
        return getLines().stream();
    }

    default net.minecraft.client.gui.components.Tooltip toTooltip(IStyled<?> element) {
        var tooltip = net.minecraft.client.gui.components.Tooltip.create(getText(), getText());
        ((MixinTooltip)tooltip).setLines((List)stream().map(Component::getVisualOrderText).toList());
        return tooltip;
    }

    static Tooltip of(List<Component> lines) {
        List<Component> flines = lines.stream()
                .map(Tooltip::of)
                .flatMap(Tooltip::stream)
                .collect(Collectors.toList());
        return () -> flines;
    }

    static Tooltip of(List<FormattedText> lines, Style style) {
        List<Component> flines = lines.stream()
                .map(line -> of(line, style))
                .flatMap(Tooltip::stream)
                .collect(Collectors.toList());
        return () -> flines;
    }

    static Tooltip of(String text) {
        return of(Component.translatable(text));
    }

    static Tooltip of(Component text) {
        return of((FormattedText)text, Style.EMPTY);
    }

    static Tooltip of(FormattedText text, Style styl) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.empty());

        List<Component> parts = LINE_SPLITTER.splitToList(String.valueOf(text))
                .stream()
                .map(i -> Component.literal(i).withStyle(styl))
                .collect(Collectors.toList());

        lines.add(((MutableComponent)lines.remove(lines.size() - 1)).append(parts.remove(0)));
        lines.addAll(parts);

        return () -> lines;
    }

    static Tooltip of(String text, int maxWidth) {
        return of(Component.translatable(text), maxWidth);
    }

    static Tooltip of(Component text, int maxWidth) {
        return of((FormattedText)text, Style.EMPTY, maxWidth);
    }

    static Tooltip of(FormattedText text, Style style, int maxWidth) {
        return of(Minecraft.getInstance().font.getSplitter().splitLines(text, maxWidth, style), style);
    }
}
