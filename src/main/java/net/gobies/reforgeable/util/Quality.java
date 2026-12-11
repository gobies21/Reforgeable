package net.gobies.reforgeable.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;

public record Quality(String name, TextColor color, Modifier[] modifiers, int weight) {
    public Quality(String name, ChatFormatting color, Modifier[] modifiers, int weight) {
        this(name, TextColor.fromLegacyFormat(color), modifiers, weight);
    }
}