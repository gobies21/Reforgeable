package net.gobies.reforgeable.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.compat.overgeared.OvergearedCompat;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
@SuppressWarnings("unused")
public class JeiCompat implements IModPlugin {

    private final ReforgeableJeiPlugin plugin = new ReforgeableJeiPlugin();

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return plugin.getPluginUid();
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        if (!CommonConfig.JEI_COMPAT.get()) return;
        plugin.setupCategory(registration);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        if (!CommonConfig.JEI_COMPAT.get()) return;
        registration.addRecipeCatalyst(ReforgeableJeiPlugin.getStationBlock(), ReforgeableJeiPlugin.getRecipeTypeInstance());
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        if (!CommonConfig.JEI_COMPAT.get()) return;
        plugin.loadRecipes(registration);

        if (!CommonConfig.MODIFIER_BOOKS_CREATIVE_TAB.get()) return;
        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        List<IJeiAnvilRecipe> anvilRecipes = new ArrayList<>();

        for (QualityType type : QualityType.values()) {
            if (type == QualityType.NONE) continue;

            List<Quality> qualityTypes = QualityConfig.QUALITY_HOLDER.getOrDefault(type.key, List.of());
            if (qualityTypes.isEmpty()) continue;

            List<ItemStack> inputs = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (!QualityUtil.isValidQualityItem(stack) || QualityUtil.isBlacklisted(stack)) continue;

                ItemStack preview = stack.copy();
                if (OvergearedCompat.isLoaded()) {
                    CustomData.update(DataComponents.CUSTOM_DATA, preview, tag -> tag.putBoolean("reforgeable_jei", true));
                }

                if (QualityUtil.getQualities(preview) == qualityTypes) {
                    inputs.add(stack);
                }
            }
            if (inputs.isEmpty()) continue;

            for (Quality quality : qualityTypes) {
                ItemStack book = ModifierBookItem.create(type, quality);
                List<ItemStack> outputs = new ArrayList<>(inputs.size());
                String flawlessQuality = "flawless";
                boolean isFlawless = OvergearedCompat.isLoaded() && flawlessQuality.equalsIgnoreCase(quality.name());

                for (ItemStack input : inputs) {
                    ItemStack output = input.copy();
                    if (isFlawless) {
                        CustomData.update(DataComponents.CUSTOM_DATA, output, tag -> tag.putBoolean("reforgeable_jei", true));
                    }
                    QualityUtil.setQuality(output, quality);
                    outputs.add(output);
                }

                ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(Reforgeable.MOD_ID, "anvil/" + type.key + "_" + quality.name().toLowerCase());
                anvilRecipes.add(factory.createAnvilRecipe(inputs, List.of(book), outputs, recipeId));
            }
        }

        registration.addRecipes(RecipeTypes.ANVIL, anvilRecipes);
    }

    @Override
    public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(RFItems.ModifierBook.get(), (stack, context) -> {
            if (!CommonConfig.JEI_COMPAT.get() || !CommonConfig.MODIFIER_BOOKS_CREATIVE_TAB.get()) {
                return IIngredientSubtypeInterpreter.NONE;
            }
            String type = ModifierBookItem.getTypeKey(stack);
            String quality = QualityUtil.getQuality(stack);
            if (type == null || quality.isEmpty()) {
                return IIngredientSubtypeInterpreter.NONE;
            }
            return type + ":" + quality;
        });
    }
}