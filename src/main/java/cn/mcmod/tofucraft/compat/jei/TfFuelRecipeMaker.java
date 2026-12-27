package cn.mcmod.tofucraft.compat.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import cn.mcmod.tofucraft.api.recipes.TofuEnergyMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public final class TfFuelRecipeMaker {
    private TfFuelRecipeMaker() {
    }

    public static List<TfFuelRecipe> getRecipes() {
        List<TfFuelRecipe> recipes = new ArrayList<TfFuelRecipe>();

        for (Map.Entry<ItemStack, Integer> entry : TofuEnergyMap.getRecipes().entrySet()) {
            if (entry.getKey() != null && !entry.getKey().isEmpty()
                    && entry.getValue() != null && entry.getValue() > 0) {
                recipes.add(new TfFuelRecipe(entry.getKey().copy(), null, entry.getValue()));
            }
        }

        for (Map.Entry<FluidStack, Integer> entry : TofuEnergyMap.getFluidRecipes().entrySet()) {
            FluidStack fluid = entry.getKey();
            if (fluid != null && fluid.getFluid() != null && fluid.amount > 0
                    && entry.getValue() != null && entry.getValue() > 0) {
                recipes.add(new TfFuelRecipe(null, fluid.copy(), entry.getValue()));
            }
        }

        Collections.sort(recipes, new Comparator<TfFuelRecipe>() {
            @Override
            public int compare(TfFuelRecipe left, TfFuelRecipe right) {
                return Integer.compare(right.getEnergy(), left.getEnergy());
            }
        });
        return recipes;
    }
}
