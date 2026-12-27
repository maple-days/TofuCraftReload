package cn.mcmod.tofucraft.compat.jei;

import cn.mcmod.tofucraft.TofuMain;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Small text-oriented JEI category used for recipes that are not handled by a
 * machine GUI (fermentation, salt pan, world interactions, etc).
 */
public class InfoCategory implements IRecipeCategory<InfoRecipe> {
    public static final String UID_FERMENTATION = "tofucraft.fermentation";
    public static final String UID_SALT_MAKING = "tofucraft.salt_making";
    public static final String UID_TOFU_BREAKING = "tofucraft.tofu_breaking";
    public static final String UID_WORLD_INTERACTION = "tofucraft.world_interaction";
    public static final String UID_BITTERN = "tofucraft.bittern";
    public static final String UID_HARDEN = "tofucraft.harden";

    public static final int WIDTH = 220;
    public static final int HEIGHT = 120;
    public static final int TEXT_Y = 28;

    private final String uid;
    private final String titleKey;
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;

    public InfoCategory(IGuiHelper helper, String uid, ItemStack iconStack) {
        this.uid = uid;
        this.titleKey = "jei.tofucraft.category." + uid.substring("tofucraft.".length());
        this.background = helper.createDrawable(
                new ResourceLocation(TofuMain.MODID + ":textures/gui/jei_info.png"), 0, 0, WIDTH, HEIGHT);
        this.icon = helper.createDrawableIngredient(iconStack);
        this.slotDrawable = helper.getSlotDrawable();
    }

    @Override
    public String getUid() {
        return uid;
    }

    @Override
    public String getTitle() {
        return I18n.format(titleKey);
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
    public void setRecipe(IRecipeLayout recipeLayout, InfoRecipe recipe, IIngredients ingredients) {
        IGuiItemStackGroup items = recipeLayout.getItemStacks();
        int slot = 0;
        int inputCount = recipe.getInputs().size();
        for (int i = 0; i < inputCount; i++) {
            items.init(slot, true, 4 + i * 20, 4);
            items.setBackground(slot, slotDrawable);
            items.set(slot, recipe.getInputs().get(i));
            slot++;
        }

        int outputCount = recipe.getOutputs().size();
        int outputX = Math.max(4 + inputCount * 20 + 12, WIDTH - 4 - outputCount * 20);
        for (int i = 0; i < outputCount; i++) {
            items.init(slot, false, outputX + i * 20, 4);
            items.setBackground(slot, slotDrawable);
            items.set(slot, recipe.getOutputs().get(i));
            slot++;
        }
    }
}
