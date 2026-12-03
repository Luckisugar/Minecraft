package dev.luckysugar.furnacebackpacks.mixin;

import dev.luckysugar.furnacebackpacks.FurnaceTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.p3pp3rf1y.sophisticatedcore.upgrades.cooking.CookingLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.cooking.CookingUpgradeConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Predicate;

@Mixin(CookingLogic.class)
public abstract class CookingLogicMixin {
	@Shadow
	private ItemStack upgrade;

	@Shadow
	@Final
	@Mutable
	private double cookingSpeedMultiplier;

	@Shadow
	private RecipeHolder<?> cookingRecipe;

	@Shadow
	public abstract ItemStack getCookInput();

	@Shadow
	public abstract void setCookInput(ItemStack stack);

	@Shadow
	public abstract ItemStack getCookOutput();

	@Shadow
	protected abstract boolean canSmelt(Recipe<?> recipe, Level level);

	@Shadow
	private void setCookOutput(ItemStack stack) {
	}

	@Shadow
	private void incrementRecipeUsed(ResourceLocation id) {
	}

	@Shadow
	private void addStoredExperience(float experience) {
	}

	@Inject(method = "<init>(Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/p3pp3rf1y/sophisticatedcore/upgrades/cooking/CookingUpgradeConfig;Lnet/minecraft/world/item/crafting/RecipeType;F)V", at = @At("RETURN"))
	private void furnacebackpacks$applyTier(ItemStack upgrade, Consumer<ItemStack> saveHandler, Predicate<ItemStack> isFuel, Predicate<ItemStack> isInput, CookingUpgradeConfig config, RecipeType<?> recipeType, float burnTimeModifier, CallbackInfo ci) {
		FurnaceTier tier = FurnaceTier.from(upgrade);
		if (tier != null && recipeType == RecipeType.SMELTING) {
			this.cookingSpeedMultiplier = tier.speedMultiplier();
		}
	}

	@Inject(method = "smelt", at = @At("HEAD"), cancellable = true)
	private void furnacebackpacks$smeltBatch(Recipe<?> recipe, Level level, CallbackInfo ci) {
		FurnaceTier tier = FurnaceTier.from(this.upgrade);
		if (tier == null || tier.batch() <= 1) {
			return;
		}
		if (!this.canSmelt(recipe, level)) {
			return;
		}

		ItemStack input = this.getCookInput();
		if (input.is(Blocks.WET_SPONGE.asItem())) {
			return;
		}

		ItemStack result = recipe.getResultItem(level.registryAccess());
		if (result.isEmpty()) {
			return;
		}

		ItemStack output = this.getCookOutput();
		if (!output.isEmpty() && !output.is(result.getItem())) {
			return;
		}

		int per = Math.max(1, result.getCount());
		int cap = Math.min(99, result.getMaxStackSize());
		if (!output.isEmpty()) {
			cap = Math.min(cap, output.getMaxStackSize());
		}
		int room = (cap - output.getCount()) / per;
		int batch = Math.min(tier.batch(), Math.min(input.getCount(), room));
		if (batch <= 1) {
			return;
		}

		if (output.isEmpty()) {
			ItemStack produced = result.copy();
			produced.setCount(per * batch);
			this.setCookOutput(produced);
		} else {
			output.grow(per * batch);
			this.setCookOutput(output);
		}

		if (this.cookingRecipe != null) {
			this.incrementRecipeUsed(this.cookingRecipe.id());
			if (this.cookingRecipe.value() instanceof AbstractCookingRecipe cooking) {
				this.addStoredExperience(cooking.getExperience() * batch);
			}
		}

		input.shrink(batch);
		this.setCookInput(input);
		ci.cancel();
	}
}
