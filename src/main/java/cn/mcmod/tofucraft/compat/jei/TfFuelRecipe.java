package cn.mcmod.tofucraft.compat.jei;

import java.util.List;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/**
 * One Tofu Energy fuel entry read from TofuEnergyMap.
 */
public class TfFuelRecipe implements IRecipeWrapper {
    private final ItemStack itemFuel;
    private final FluidStack fluidFuel;
    private final int energy;

    public TfFuelRecipe(ItemStack itemFuel, FluidStack fluidFuel, int energy) {
        this.itemFuel = itemFuel;
        this.fluidFuel = fluidFuel;
        this.energy = energy;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        if (itemFuel != null) {
            ingredients.setInput(VanillaTypes.ITEM, itemFuel);
        }
        if (fluidFuel != null) {
            ingredients.setInput(VanillaTypes.FLUID, fluidFuel);
        }
    }

    @Override
    public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
        String text;
        if (itemFuel != null) {
            text = I18n.format("jei.tofucraft.tf_fuel.item", energy);
        } else {
            text = I18n.format("jei.tofucraft.tf_fuel.fluid", fluidFuel.amount, energy);
        }
        List<String> lines = minecraft.fontRenderer.listFormattedStringToWidth(text, recipeWidth - 30);
        int y = 5;
        for (String line : lines) {
            minecraft.fontRenderer.drawString(line, 26, y, 0x404040);
            y += 10;
        }
    }

    public ItemStack getItemFuel() {
        return itemFuel;
    }

    public FluidStack getFluidFuel() {
        return fluidFuel;
    }

    public int getEnergy() {
        return energy;
    }
}
