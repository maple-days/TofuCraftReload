package cn.mcmod.tofucraft.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import cn.mcmod.tofucraft.block.BlockLoader;
import cn.mcmod.tofucraft.item.ItemLoader;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

/**
 * JEI reference entries for 1.12.2 mechanics that do not have a machine GUI.
 * The data is taken from the actual 1.12.2 implementations in this fork.
 */
public final class TofuInfoRecipeMaker {
    private static final String FERMENT = "jei.tofucraft.ferment.";
    private static final String SALT = "jei.tofucraft.salt.";
    private static final String BREAKING = "jei.tofucraft.breaking.";
    private static final String WORLD = "jei.tofucraft.world.";
    private static final String BITTERN = "jei.tofucraft.bittern.";
    private static final String HARDEN = "jei.tofucraft.harden.";

    private TofuInfoRecipeMaker() {
    }

    @SuppressWarnings("unchecked")
    private static List<List<ItemStack>> inputs(Object... parts) {
        List<List<ItemStack>> result = new ArrayList<List<ItemStack>>();
        for (Object part : parts) {
            if (part instanceof ItemStack) {
                result.add(Collections.singletonList((ItemStack) part));
            } else if (part instanceof List) {
                result.add((List<ItemStack>) part);
            } else {
                throw new IllegalArgumentException("Unsupported JEI ingredient: " + part);
            }
        }
        return result;
    }

    private static List<ItemStack> outputs(ItemStack... stacks) {
        return Arrays.asList(stacks);
    }

    private static ItemStack filledBucket(Fluid fluid) {
        return FluidUtil.getFilledBucket(new FluidStack(fluid, Fluid.BUCKET_VOLUME));
    }

    private static List<ItemStack> soymilkBuckets() {
        return Arrays.asList(
                filledBucket(BlockLoader.SOYMILK_FLUID),
                filledBucket(BlockLoader.SOYMILKHELL_FLUID),
                filledBucket(BlockLoader.ZUNDASOYMILK_FLUID));
    }

    public static List<InfoRecipe> getFermentationRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.MISOBARREL)),
                outputs(new ItemStack(ItemLoader.material, 6, 2),
                        new ItemStack(ItemLoader.material, 1, 5)),
                FERMENT + "miso_break", FERMENT + "weight_rule"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.MISOBARREL), new ItemStack(Items.BUCKET)),
                outputs(filledBucket(BlockLoader.SOYSAUCE_FLUID)),
                FERMENT + "soy_sauce"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.MISOTOFUBARREL)),
                outputs(new ItemStack(ItemLoader.tofu_food, 3, 11),
                        new ItemStack(ItemLoader.material, 1, 5)),
                FERMENT + "tofumiso_break", FERMENT + "weight_rule"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.DOUBANJIANGBARREL), new ItemStack(Items.GLASS_BOTTLE)),
                outputs(new ItemStack(ItemLoader.sauce_bottle, 1, 3),
                        new ItemStack(ItemLoader.material, 1, 5)),
                FERMENT + "doubanjiang"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.NATTO)),
                outputs(new ItemStack(ItemLoader.material, 6, 8)),
                FERMENT + "natto_break"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.koujiBase)),
                outputs(new ItemStack(ItemLoader.material, 1, 1)),
                FERMENT + "kouji"));

        return recipes;
    }

    public static List<InfoRecipe> getSaltMakingRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(Items.CAULDRON), new ItemStack(Items.GLASS_BOTTLE)),
                outputs(new ItemStack(ItemLoader.material, 2, 0), new ItemStack(ItemLoader.nigari)),
                SALT + "furnace_boil"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(Items.GLASS_BOTTLE)),
                outputs(new ItemStack(ItemLoader.nigari)),
                SALT + "furnace_bottle"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(Items.WATER_BUCKET)),
                outputs(new ItemStack(ItemLoader.material, 1, 0), new ItemStack(ItemLoader.nigari)),
                SALT + "pan"));

        return recipes;
    }

    private static void addBreakingRecipe(List<InfoRecipe> recipes, ItemStack block, ItemStack result) {
        recipes.add(new InfoRecipe(inputs(block), outputs(result), BREAKING + "drops"));
    }

    public static List<InfoRecipe> getTofuBreakingRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        addBreakingRecipe(recipes, new ItemStack(BlockLoader.KINUTOFU), new ItemStack(ItemLoader.tofu_food, 4));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.MOMENTOFU), new ItemStack(ItemLoader.tofu_food, 4, 1));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.ISHITOFU), new ItemStack(ItemLoader.tofu_food, 4, 2));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.GRILD), new ItemStack(ItemLoader.tofu_food, 4, 3));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.EGGTOFU), new ItemStack(ItemLoader.tofu_food, 4, 6));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.ANNINTOFU), new ItemStack(ItemLoader.tofu_food, 4, 7));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.TOFUZUNDA), new ItemStack(ItemLoader.tofu_food, 4, 9));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.METALTOFU), new ItemStack(ItemLoader.tofu_material, 4));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.TOFUDIAMOND), new ItemStack(ItemLoader.tofu_material, 4, 1));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.TOFUDRIED), new ItemStack(ItemLoader.tofu_material, 4, 2));
        addBreakingRecipe(recipes, new ItemStack(BlockLoader.TOFUHELL), new ItemStack(ItemLoader.tofu_hell, 4));

        return recipes;
    }

    public static List<InfoRecipe> getWorldInteractionRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.KINUTOFU)),
                outputs(new ItemStack(BlockLoader.TOFUDRIED)),
                WORLD + "freeze"));

        recipes.add(new InfoRecipe(
                inputs(soymilkBuckets(), new ItemStack(Items.STICK)),
                outputs(new ItemStack(ItemLoader.material, 1, 32)),
                WORLD + "yuba"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.soybeans),
                        new ItemStack(ItemLoader.material, 1, 10),
                        new ItemStack(Items.BUCKET)),
                outputs(filledBucket(BlockLoader.SOYMILK_FLUID),
                        new ItemStack(ItemLoader.material, 1, 11)),
                WORLD + "okara"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.soybeans)),
                outputs(new ItemStack(ItemLoader.material, 1, 3)),
                WORLD + "edamame"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(Items.BUCKET)),
                outputs(filledBucket(BlockLoader.SOYMILK_FLUID)),
                WORLD + "tofucow"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.zundaArrow)),
                outputs(new ItemStack(ItemLoader.tofu_food, 1, 9)),
                WORLD + "zunda_slime"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.soybeans)),
                outputs(new ItemStack(ItemLoader.foodset, 1, 6)),
                WORLD + "sprouts"));

        return recipes;
    }

    public static List<InfoRecipe> getBitternRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.nigari), filledBucket(BlockLoader.SOYMILK_FLUID)),
                outputs(new ItemStack(BlockLoader.KINUTOFU), new ItemStack(Items.GLASS_BOTTLE)),
                BITTERN + "use"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.nigari), filledBucket(BlockLoader.SOYMILKHELL_FLUID)),
                outputs(new ItemStack(BlockLoader.TOFUHELL), new ItemStack(Items.GLASS_BOTTLE)),
                BITTERN + "use"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(ItemLoader.nigari), filledBucket(BlockLoader.ZUNDASOYMILK_FLUID)),
                outputs(new ItemStack(BlockLoader.TOFUZUNDA), new ItemStack(Items.GLASS_BOTTLE)),
                BITTERN + "use"));

        return recipes;
    }

    public static List<InfoRecipe> getHardenRecipes() {
        List<InfoRecipe> recipes = new ArrayList<InfoRecipe>();

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.MOMENTOFU)),
                outputs(new ItemStack(BlockLoader.ISHITOFU)),
                HARDEN + "rule"));

        recipes.add(new InfoRecipe(
                inputs(new ItemStack(BlockLoader.ISHITOFU)),
                outputs(new ItemStack(BlockLoader.METALTOFU)),
                HARDEN + "rule"));

        return recipes;
    }
}
