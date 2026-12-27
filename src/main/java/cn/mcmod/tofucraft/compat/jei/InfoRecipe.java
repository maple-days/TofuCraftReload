package cn.mcmod.tofucraft.compat.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;

/**
 * Shared JEI entry for non-machine recipes that only need item ingredients
 * and a short explanation (fermentation, salt making, world interactions...).
 */
public class InfoRecipe implements IRecipeWrapper {
    private final List<List<ItemStack>> inputs;
    private final List<ItemStack> outputs;
    private final List<String> infoKeys;

    public InfoRecipe(List<List<ItemStack>> inputs, List<ItemStack> outputs, String... infoKeys) {
        this.inputs = new ArrayList<List<ItemStack>>();
        for (List<ItemStack> input : inputs) {
            this.inputs.add(Collections.unmodifiableList(new ArrayList<ItemStack>(input)));
        }
        this.outputs = Collections.unmodifiableList(new ArrayList<ItemStack>(outputs));
        List<String> keys = new ArrayList<String>();
        Collections.addAll(keys, infoKeys);
        this.infoKeys = Collections.unmodifiableList(keys);
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, inputs);
        ingredients.setOutputs(VanillaTypes.ITEM, outputs);
    }

    @Override
    public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        FontRenderer font = minecraft.fontRenderer;
        int y = InfoCategory.TEXT_Y;
        int maxWidth = recipeWidth - 8;
        for (String key : infoKeys) {
            List<String> lines = font.listFormattedStringToWidth(I18n.format(key), maxWidth);
            for (String line : lines) {
                font.drawString(line, 4, y, 0x404040);
                y += 10;
            }
        }
    }

    public List<List<ItemStack>> getInputs() {
        return inputs;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }
}
