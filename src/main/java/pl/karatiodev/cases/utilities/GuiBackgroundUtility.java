package pl.karatiodev.cases.utilities;

import lombok.experimental.UtilityClass;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pl.karatiodev.cases.config.section.CaseAppearanceSection;
import pl.karatiodev.cases.inventories.CaseInventoryItems;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class GuiBackgroundUtility {

    public static void apply(Inventory inventory, CaseAppearanceSection appearance, List<String> background){
        if(inventory == null) return;

        if(appearance == null || !appearance.isEnabled()) {
            applyDefault(inventory);
            return;
        }

        if(!isValidLayout(background, inventory.getSize()) || appearance.getDecorations() == null){
            applyDefault(inventory);
            return;
        }

        Map<String, ItemStack> items = new HashMap<>();

        appearance.getDecorations().forEach((symbol, decoration) -> {
            if(symbol == null || symbol.length() != 1) return;
            if(symbol.equals(".")) return;

            ItemStack item = CaseInventoryItems.createDecoration(decoration);
            if(item != null) items.put(symbol, item);
        });

        for(int row = 0; row < background.size(); row++){
            String line = background.get(row);

            for(int column = 0; column < 9; column++){
                int slot = row * 9 + column;

                String symbol = String.valueOf(line.charAt(column));

                ItemStack item = items.get(symbol);
                inventory.setItem(slot, item == null ? null : item.clone());
            }
        }
    }

    public static void apply(Inventory inventory, CaseAppearanceSection appearance){
        apply(inventory, appearance, appearance == null ? null : appearance.getBackground());
    }

    private static void applyDefault(Inventory inventory){
        ItemStack filler = CaseInventoryItems.createFiller();

        for(int slot = 0; slot < inventory.getSize(); slot++){
            inventory.setItem(slot, filler.clone());
        }
    }

    public static boolean isValidLayout(List<String> background, int inventorySize){
        if(background == null || background.isEmpty()) return false;
        if(background.size() != inventorySize / 9) return false;

        for(String row : background)
            if(row == null || row.length() != 9)
                return false;
        return true;
    }

    public static int resolveSize(List<String> background, int defaultSize){
        if(background == null || background.isEmpty()) return defaultSize;

        int rows = background.size();
        if(rows < 1 || rows > 6) return defaultSize;

        for(String row : background)
            if(row == null || row.length() != 9)
                return defaultSize;
        return rows * 9;
    }
}
