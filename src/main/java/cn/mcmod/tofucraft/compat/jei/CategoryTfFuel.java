package cn.mcmod.tofucraft.compat.jei;

import cn.mcmod.tofucraft.TofuMain;
import cn.mcmod.tofucraft.block.BlockLoader;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Displays the entries of TofuEnergyMap as a JEI recipe list.
 */
public class CategoryTfFuel implements IRecipeCategory<TfFuelRecipe> {
    public static final String UID = "tofucraft.tf_fuel";
    public static final int WIDTH = 220;
    public static final int HEIGHT = 30;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;

    public CategoryTfFuel(IGuiHelper helper) {
        this.background = helper.createDrawable(
                new ResourceLocation(TofuMain.MODID + ":textures/gui/jei_tf_fuel.png"), 0, 0, WIDTH, HEIGHT);
        this.icon = helper.createDrawableIngredient(new ItemStack(BlockLoader.TOFUSTORAGEMACHINE));
        this.slotDrawable = helper.getSlotDrawable();
    }

    @Override
    public String getUid() {
        return UID;
    }

    @Override
    public String getTitle() {
        return I18n.format("jei.tofucraft.category.tf_fuel");
    }

    @Override
    public String getModName() {
        return TofuMain.NAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, TfFuelRecipe recipe, IIngredients ingredients) {
        if (recipe.getItemFuel() != null) {
            IGuiItemStackGroup items = recipeLayout.getItemStacks();
            items.init(0, true, 4, 4);
            items.setBackground(0, slotDrawable);
            items.set(0, recipe.getItemFuel());
        } else if (recipe.getFluidFuel() != null) {
            IGuiFluidStackGroup fluids = recipeLayout.getFluidStacks();
            fluids.init(0, true, 4, 4, 16, 16, recipe.getFluidFuel().amount, false, null);
            fluids.set(0, recipe.getFluidFuel());
        }
    }
}
