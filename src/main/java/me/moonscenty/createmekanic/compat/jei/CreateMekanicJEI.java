package me.moonscenty.createmekanic.compat.jei;

import net.minecraft.world.level.block.Blocks;
import mekanism.api.recipes.RotaryRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.EmptyBackground;
import com.simibubi.create.compat.jei.ItemIcon;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Info;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.compat.jei.category.ChemicalInfusingCategory;
import me.moonscenty.createmekanic.compat.jei.category.CombiningCategory;
import me.moonscenty.createmekanic.compat.jei.category.CompressingCategory;
import me.moonscenty.createmekanic.compat.jei.category.DissolvingCategory;
import me.moonscenty.createmekanic.compat.jei.category.EnrichingCategory;
import me.moonscenty.createmekanic.compat.jei.category.InfusingCategory;
import me.moonscenty.createmekanic.compat.jei.category.CrystallizingCategory;
import me.moonscenty.createmekanic.compat.jei.category.InjectingCategory;
import me.moonscenty.createmekanic.compat.jei.category.NucleosynthesizingCategory;
import me.moonscenty.createmekanic.compat.jei.category.ReactingCategory;
import me.moonscenty.createmekanic.compat.jei.category.OxidizingCategory;
import me.moonscenty.createmekanic.compat.jei.category.SeparatingCategory;
import me.moonscenty.createmekanic.compat.jei.category.NutritionalLiquifyingCategory;
import me.moonscenty.createmekanic.compat.jei.category.CentrifugingCategory;
import me.moonscenty.createmekanic.compat.jei.category.ActivatingCategory;
import me.moonscenty.createmekanic.compat.jei.category.MechanicalCrushingCategory;
import me.moonscenty.createmekanic.compat.jei.category.MechanicalSawingCategory;
import me.moonscenty.createmekanic.compat.jei.category.PurifyingCategory;
import me.moonscenty.createmekanic.compat.jei.category.RotaryCategory;
import me.moonscenty.createmekanic.compat.jei.category.WashingCategory;
import me.moonscenty.createmekanic.registry.CMBlocks;

import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.MekanismRecipeType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.ItemLike;

/**
 * JEI 연동.
 *
 * <p>카테고리는 Create의 {@code CreateRecipeCategory}를 상속해 Create 레시피 목록과 같은 모습으로
 * 보이게 한다. 레시피는 이 모드의 것이 아니라 Mekanism 레시피 타입에서 그대로 읽는다.</p>
 */
@JeiPlugin
public class CreateMekanicJEI implements IModPlugin {

    private final List<CreateRecipeCategory<?>> categories = new ArrayList<>();

    @Override
    public ResourceLocation getPluginUid() {
        return CreateMekanic.asResource("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        categories.clear();

        categories.add(category("enriching", 177, 70, CMBlocks.MECHANICAL_ENRICHER.get(),
                EnrichingCategory::new, recipesOf(MekanismRecipeType.ENRICHING),
                CMBlocks.MECHANICAL_ENRICHER.get()));

        categories.add(category("compressing", 177, 70, CMBlocks.MECHANICAL_COMPRESSOR.get(),
                CompressingCategory::new, recipesOf(MekanismRecipeType.COMPRESSING),
                CMBlocks.MECHANICAL_COMPRESSOR.get()));

        categories.add(category("combining", 177, 70, CMBlocks.MECHANICAL_COMBINER.get(),
                CombiningCategory::new, recipesOf(MekanismRecipeType.COMBINING),
                CMBlocks.MECHANICAL_COMBINER.get()));

        categories.add(category("infusing", 177, 70, CMBlocks.MECHANICAL_METALLURGIC_INFUSER.get(),
                InfusingCategory::new, recipesOf(MekanismRecipeType.METALLURGIC_INFUSING),
                CMBlocks.MECHANICAL_METALLURGIC_INFUSER.get()));

        categories.add(category("purifying", 177, 103, CMBlocks.PURIFICATION_VIBRATOR.get(),
                PurifyingCategory::new, recipesOf(MekanismRecipeType.PURIFYING),
                CMBlocks.PURIFICATION_VIBRATOR.get(), AllBlocks.BASIN.get()));

        categories.add(category("injecting", 177, 70, CMBlocks.MECHANICAL_INJECTION_CHAMBER.get(),
                InjectingCategory::new, recipesOf(MekanismRecipeType.INJECTING),
                CMBlocks.MECHANICAL_INJECTION_CHAMBER.get(), AllBlocks.BASIN.get()));

        categories.add(category("reacting", 177, 70, CMBlocks.MECHANICAL_REACTION_CHAMBER.get(),
                ReactingCategory::new, recipesOf(MekanismRecipeType.REACTION),
                CMBlocks.MECHANICAL_REACTION_CHAMBER.get(), AllBlocks.BASIN.get()));

        categories.add(category("crystallizing", 177, 70, CMBlocks.MECHANICAL_CRYSTALLIZER.get(),
                CrystallizingCategory::new, recipesOf(MekanismRecipeType.CRYSTALLIZING),
                CMBlocks.MECHANICAL_CRYSTALLIZER.get(), AllBlocks.BASIN.get()));

        categories.add(category("dissolving", 177, 103, CMBlocks.MECHANICAL_DISSOLUTION_CHAMBER.get(),
                DissolvingCategory::new, recipesOf(MekanismRecipeType.DISSOLUTION),
                CMBlocks.MECHANICAL_DISSOLUTION_CHAMBER.get(), AllBlocks.BASIN.get()));

        // Basin은 촉매에 넣지 않는다: 이 기계는 Basin을 쓰지 않는다.
        categories.add(category("chemical_infusing", 177, 70, CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.get(),
                ChemicalInfusingCategory::new, recipesOf(MekanismRecipeType.CHEMICAL_INFUSING),
                CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.get()));

        categories.add(category("oxidizing", 177, 70, CMBlocks.MECHANICAL_OXIDIZER.get(),
                OxidizingCategory::new, recipesOf(MekanismRecipeType.OXIDIZING),
                CMBlocks.MECHANICAL_OXIDIZER.get(), AllBlocks.BASIN.get()));

        // Basin은 촉매에 넣지 않는다: 이 기계는 물을 자기 용기에 담는다.
        categories.add(category("washing", 177, 85, CMBlocks.MECHANICAL_WASHER.get(),
                WashingCategory::new, recipesOf(MekanismRecipeType.WASHING),
                CMBlocks.MECHANICAL_WASHER.get()));

        // Mekanism rotary 레시피를 Mechanical Condensentrator가 돌리는 방향별로 나눈다. 방향은 Basin 아래
        // 블록이 정하므로, 각 쪽에 그 블록을 촉매로 단다.
        categories.add(category("condensentrating", 177, 103, CMBlocks.MECHANICAL_CONDENSENTRATOR.get(),
                RotaryCategory::condensentrating, rotaryRecipes(true),
                CMBlocks.MECHANICAL_CONDENSENTRATOR.get(), AllBlocks.BASIN.get(), Blocks.PACKED_ICE));
        categories.add(category("decondensentrating", 177, 103, CMBlocks.MECHANICAL_CONDENSENTRATOR.get(),
                RotaryCategory::decondensentrating, rotaryRecipes(false),
                CMBlocks.MECHANICAL_CONDENSENTRATOR.get(), AllBlocks.BASIN.get(), AllBlocks.BLAZE_BURNER.get()));

        categories.add(category("separating", 177, 70, CMBlocks.MECHANICAL_ELECTROLYZER.get(),
                SeparatingCategory::new, recipesOf(MekanismRecipeType.SEPARATING),
                CMBlocks.MECHANICAL_ELECTROLYZER.get(), AllBlocks.BASIN.get()));

        // Mekanism도 레시피 파일 없이 음식마다 레시피를 만든다. 목록도 Mekanism의 것을 그대로 받는다.
        categories.add(category("nutritional_liquifying", 177, 70, CMBlocks.NUTRITIONAL_LIQUID_MIXER.get(),
                NutritionalLiquifyingCategory::new, NutritionalLiquifyingCategory::recipes,
                CMBlocks.NUTRITIONAL_LIQUID_MIXER.get(), AllBlocks.BASIN.get()));

        categories.add(category("centrifuging", 177, 103, CMBlocks.MECHANICAL_ISOTOPIC_CENTRIFUGE.get(),
                CentrifugingCategory::new, recipesOf(MekanismRecipeType.CENTRIFUGING),
                CMBlocks.MECHANICAL_ISOTOPIC_CENTRIFUGE.get(), AllBlocks.BASIN.get()));

        // Basin은 촉매에 넣지 않는다: 이 기계의 Basin은 모델의 일부일 뿐이다.
        categories.add(category("activating", 177, 85, CMBlocks.SOLAR_NEUTRON_COLLECTOR.get(),
                ActivatingCategory::new, recipesOf(MekanismRecipeType.ACTIVATING),
                CMBlocks.SOLAR_NEUTRON_COLLECTOR.get()));

        // Create Milling 화면과 같은 크기.
        categories.add(category("mechanical_crushing", 177, 53, CMBlocks.MECHANICAL_CRUSHER.get(),
                MechanicalCrushingCategory::new, recipesOf(MekanismRecipeType.CRUSHING),
                CMBlocks.MECHANICAL_CRUSHER.get()));

        // Create Sawing 화면과 같은 크기.
        categories.add(category("mechanical_sawing", 177, 70, CMBlocks.MECHANICAL_SAWMILL.get(),
                MechanicalSawingCategory::new, recipesOf(MekanismRecipeType.SAWING),
                CMBlocks.MECHANICAL_SAWMILL.get()));

        categories.add(category("nucleosynthesizing", 177, 70, CMBlocks.MECHANICAL_NUCLEOSYNTHESIZER.get(),
                NucleosynthesizingCategory::new, recipesOf(MekanismRecipeType.NUCLEOSYNTHESIZING),
                CMBlocks.MECHANICAL_NUCLEOSYNTHESIZER.get(), AllBlocks.BASIN.get()));

        registration.addRecipeCategories(categories.toArray(IRecipeCategory[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        categories.forEach(category -> category.registerRecipes(registration));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        categories.forEach(category -> category.registerCatalysts(registration));
    }

    private static <T extends Recipe<?>> CreateRecipeCategory<T> category(String name, int width, int height,
            ItemLike icon, CreateRecipeCategory.Factory<T> factory, Supplier<List<RecipeHolder<T>>> recipes,
            ItemLike... catalysts) {

        ResourceLocation id = CreateMekanic.asResource(name);
        List<Supplier<? extends ItemStack>> catalystStacks = new ArrayList<>();
        for (ItemLike catalyst : catalysts)
            catalystStacks.add(() -> new ItemStack(catalyst));

        return factory.create(new Info<>(RecipeType.createRecipeHolderType(id),
                Component.translatable(id.getNamespace() + ".recipe." + id.getPath()),
                new EmptyBackground(width, height), new ItemIcon(() -> new ItemStack(icon)), recipes,
                catalystStacks));
    }

    /** Mekanism 레시피 타입의 레시피 목록. JEI는 월드 접속 뒤에 묻지만, 월드가 없으면 빈 목록을 준다. */
    /** 한쪽 방향으로 가는 Mekanism rotary 레시피: {@code condensentrating}이면 기체 → 액체, 아니면 액체 → 기체. */
    private static Supplier<List<RecipeHolder<RotaryRecipe>>> rotaryRecipes(boolean condensentrating) {
        return () -> recipesOf(MekanismRecipeType.ROTARY).get().stream()
                .filter(holder -> condensentrating ? holder.value().hasChemicalToFluid()
                        : holder.value().hasFluidToChemical())
                .toList();
    }

    private static <I extends RecipeInput, T extends MekanismRecipe<I>> Supplier<List<RecipeHolder<T>>> recipesOf(
            IMekanismRecipeTypeProvider<I, T, ?> recipeType) {
        return () -> {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null)
                return List.of();
            return recipeType.getRecipes(level);
        };
    }
}
