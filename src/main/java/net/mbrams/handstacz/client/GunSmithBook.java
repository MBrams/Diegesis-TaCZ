package net.mbrams.handstacz.client;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookPageDrawer;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.*;

public class GunSmithBook implements BookSource {
    private List<BookPage> cachedPages = null;
    private final Map<ResourceLocation, List<GunSmithTableIngredient>> recipeInputs = new HashMap<>();

    public static boolean DRAWING_BOOK_ITEM = false;

    public GunSmithBook(StationView view) {
    }

    @Override
    public String memory() {
        return "handstacz:gun_smith_table";
    }

    @Override
    public boolean hasFilter() {
        return true;
    }

    @Override
    public List<BookPage> pages(StationView view) {
        if (cachedPages != null) {
            return cachedPages;
        }

        List<BookPage> result = new ArrayList<>();
        recipeInputs.clear();

        var level = Minecraft.getInstance().level;
        if (level == null) {
            return result;
        }

        var registryAccess = level.registryAccess();

        for (RecipeHolder<GunSmithTableRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ModRecipe.GUN_SMITH_TABLE_CRAFTING.get())) {

            GunSmithTableRecipe recipe = holder.value();
            ItemStack output = recipe.getResultItem(registryAccess);

            if (output.isEmpty() || IGun.getIGunOrNull(output) == null) {
                continue;
            }

            List<GunSmithTableIngredient> inputs = recipe.getInputs();
            recipeInputs.put(holder.id(), inputs);

            List<Ingredient> uniqueIngredients = inputs.stream()
                    .map(GunSmithTableIngredient::getIngredient)
                    .toList();

            result.add(new BookPage(holder.id(), output, uniqueIngredients));
        }

        cachedPages = result;
        return cachedPages;
    }

    @Override
    public BookPageDrawer drawer(BookPage page) {
        return (canvas, p) -> drawGunRecipePage(canvas, p);
    }

    private void drawGunRecipePage(PageCanvas canvas, BookPage page) {
        float mid = canvas.middle();

        canvas.centred(page.result().getHoverName(), 8f, 0.85f);

        float resSize = 24f;
        float resX = mid - resSize / 2f;
        float resY = 20f;
        canvas.rect(resX - 2f, resY - 2f, resSize + 4f, resSize + 4f, 0x22000000, 0);
        canvas.outline(resX - 2f, resY - 2f, resSize + 4f, resSize + 4f, 0x44000000, 1);
        canvas.item(page.result(), resX, resY, resSize);
        canvas.tooltip(resX, resY, resSize, resSize, page.result());

        DRAWING_BOOK_ITEM = true;
        try {
            canvas.item(page.result(), resX, resY, resSize);
        } finally {
            DRAWING_BOOK_ITEM = false;
        }

        if (!(page.key() instanceof ResourceLocation recipeId)) {
            return;
        }
        List<GunSmithTableIngredient> inputs = recipeInputs.getOrDefault(recipeId, List.of());

        int cols = 3;
        float cellSize = 18f;
        float gap = 3f;
        float gridWidth = cols * cellSize + (cols - 1) * gap;
        float startX = mid - gridWidth / 2f;
        float startY = 52f;

        for (int i = 0; i < inputs.size(); i++) {
            int col = i % cols;
            int row = i / cols;

            float x = startX + col * (cellSize + gap);
            float y = startY + row * (cellSize + gap);

            int bg = canvas.hovered(x, y, cellSize, cellSize) ? 0x38000000 : 0x20000000;
            canvas.rect(x, y, cellSize, cellSize, bg, 0);
            canvas.outline(x, y, cellSize, cellSize, 0x44000000, 1);

            GunSmithTableIngredient taczIng = inputs.get(i);
            ItemStack[] matching = taczIng.getIngredient().getItems();
            if (matching.length == 0) continue;

            int cycleIdx = (int) (canvas.time() / 1.5f) % matching.length;
            ItemStack displayStack = matching[cycleIdx];

            float itemSize = 14f;
            canvas.item(displayStack, x + 2f, y + 1.5f, itemSize);
            canvas.tooltip(x, y, cellSize, cellSize, displayStack);

            int count = taczIng.getCount();
            if (count > 1) {
                Component countText = Component.literal(String.valueOf(count))
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.BOLD);
                float textScale = 0.65f;
                float textW = canvas.measure(countText, textScale);
                canvas.text(countText, x + cellSize - textW - 1.5f, y + cellSize - 6.5f, textScale);
            }
        }
    }
}