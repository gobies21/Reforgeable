package net.gobies.reforgeable.config;

import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.util.Modifier;
import net.gobies.reforgeable.util.Quality;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QualityParser {

    public static List<Quality> parseConfigQualities(List<String> configLines) {
        if (configLines == null || configLines.isEmpty()) {
            return Collections.singletonList(new Quality("none", ChatFormatting.GRAY, new Modifier[0], 0));
        }

        List<Quality> qualities = new ArrayList<>();
        for (String line : configLines) {
            if (line == null || line.isEmpty()) continue;

            String[] parts = line.split(";");
            if (parts.length < 2) continue;

            String name = parts[0].trim().toLowerCase();
            if (name.equals("none") || name.equals("normal")) continue;

            String rawColor = parts[1].trim();
            TextColor color = TextColor.parseColor(rawColor.startsWith("#") ? rawColor : rawColor.toLowerCase()).result().orElse(TextColor.fromLegacyFormat(ChatFormatting.GRAY));
            if (color == null) color = TextColor.fromLegacyFormat(ChatFormatting.GRAY);

            List<Modifier> modifiers = new ArrayList<>();
            if (parts.length > 2 && !parts[2].isEmpty()) {
                for (String attributeEntry : parts[2].split(",")) {
                    String[] pair = attributeEntry.split("=");
                    if (pair.length < 2) continue;

                    ResourceLocation attributeId = ResourceLocation.tryParse(pair[0].trim());
                    if (attributeId == null) continue;

                    Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(attributeId);
                    if (attribute != null) {
                        try {
                            modifiers.add(new Modifier(attribute, Double.parseDouble(pair[1].trim())));
                        } catch (NumberFormatException e) {
                            Reforgeable.LOGGER.error("Invalid modifier value for attribute {}", attributeId, e);
                        }
                    }
                }
            }

            int weight = 11;
            if (parts.length > 3 && !parts[3].isEmpty()) {
                try {
                    weight = Integer.parseInt(parts[3].trim());
                } catch (NumberFormatException e) {
                    Reforgeable.LOGGER.error("Invalid quality weight: {}", parts[3], e);
                }
            }

            qualities.add(new Quality(name, color, modifiers.toArray(new Modifier[0]), weight));
        }
        return Collections.unmodifiableList(qualities);
    }
}