package me.moonscenty.createmekanic.foundation;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;

/** Mekanism 레시피를 이 모드의 기계 주기에 맞춰 읽는 도우미. */
public final class MekanismRecipes {

    private MekanismRecipes() {}

    /**
     * 한 번 가공할 때 소모하는 화학 물질 양.
     *
     * <p>Mekanism의 아이템+화학 레시피는 {@code per_tick_usage}이면 양이 틱당 소모량이다. 이 모드의
     * 기계는 틱 단위로 소모하지 않고 한 번에 처리하므로, Mekanism 기계의 기본 가공 시간(200틱)을 곱한
     * 양을 한 번에 쓴다.</p>
     */
    public static long totalChemicalCost(ItemStackChemicalToItemStackRecipe recipe, ChemicalStack chemical) {
        long amount = recipe.getChemicalInput().getNeededAmount(chemical);
        return recipe.perTickUsage() ? amount * TileEntityAdvancedElectricMachine.BASE_TICKS_REQUIRED : amount;
    }
}
