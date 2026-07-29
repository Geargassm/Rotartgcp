package fr.iglee42.evolvedmekanism.recipes.serializer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import fr.iglee42.evolvedmekanism.EvolvedMekanism;
import mekanism.api.JsonConstants;
import mekanism.api.SerializerHelper;
import mekanism.api.recipes.ItemStackToFluidRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class ItemStackToFluidRecipeSerializer<RECIPE extends ItemStackToFluidRecipe> implements RecipeSerializer<RECIPE> {

    private final IFactory<RECIPE> factory;

    public ItemStackToFluidRecipeSerializer(IFactory<RECIPE> factory) {
        this.factory = factory;
    }

    @NotNull
    @Override
    public RECIPE fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
        JsonElement input = GsonHelper.isArrayNode(json, JsonConstants.INPUT) ? GsonHelper.getAsJsonArray(json, JsonConstants.INPUT) :
                            GsonHelper.getAsJsonObject(json, JsonConstants.INPUT);
        ItemStackIngredient inputIngredient = IngredientCreatorAccess.item().deserialize(input);
        FluidStack output = getOutputFluidStack(json);
        if (output.isEmpty()) {
            throw new JsonSyntaxException("Recipe output must not be empty.");
        }
        return this.factory.create(recipeId, inputIngredient, output);
    }

    private static FluidStack getOutputFluidStack(JsonObject json) {
        JsonObject output = GsonHelper.getAsJsonObject(json, JsonConstants.OUTPUT);
        if (output.has(JsonConstants.FLUID)) {
            return SerializerHelper.getFluidStack(json, JsonConstants.OUTPUT);
        }
        if (!output.has(JsonConstants.TAG)) {
            throw new JsonSyntaxException("Missing fluid, expected to find a string or tag.");
        }
        ResourceLocation tagName = ResourceLocation.tryParse(GsonHelper.getAsString(output, JsonConstants.TAG));
        if (tagName == null) {
            throw new JsonSyntaxException("Expected fluid tag to be a valid resource location.");
        }
        int amount = GsonHelper.getAsInt(output, JsonConstants.AMOUNT);
        if (tagName.getNamespace().equals("forge") && tagName.getPath().startsWith("molten_")) {
            Fluid helioFluid = ForgeRegistries.FLUIDS.getValue(EvolvedMekanism.rl(tagName.getPath()));
            if (helioFluid != null) {
                return new FluidStack(helioFluid, amount);
            }
        }
        throw new JsonSyntaxException("Fluid tag " + tagName + " does not map to a registered Helio fluid.");
    }

    @Override
    public RECIPE fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
        try {
            ItemStackIngredient inputIngredient = IngredientCreatorAccess.item().read(buffer);
            FluidStack output = FluidStack.readFromPacket(buffer);
            return this.factory.create(recipeId, inputIngredient, output);
        } catch (Exception e) {
            Mekanism.logger.error("Error reading itemstack to fluidstack recipe from packet.", e);
            throw e;
        }
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull RECIPE recipe) {
        try {
            recipe.write(buffer);
        } catch (Exception e) {
            Mekanism.logger.error("Error writing itemstack to fluidstack recipe to packet.", e);
            throw e;
        }
    }

    @FunctionalInterface
    public interface IFactory<RECIPE extends ItemStackToFluidRecipe> {

        RECIPE create(ResourceLocation id, ItemStackIngredient input, FluidStack output);
    }
}
