package pl.karatiodev.cases.inventories;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pl.karatiodev.cases.config.section.CaseAppearanceSection;
import pl.karatiodev.cases.config.section.GuiDecorationSection;

import java.util.ArrayList;
import java.util.List;

public final class CaseInventoryItems {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    public static ItemStack createButton(Material material, String name){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if(meta == null) return item;

        meta.displayName(MINI_MESSAGE.deserialize(name).decoration(TextDecoration.ITALIC, false));

        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createFiller(){
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        if(meta != null){
            meta.displayName(MINI_MESSAGE.deserialize("<gray>").decoration(TextDecoration.ITALIC, false));

            item.setItemMeta(meta);
        }

        return item;
    }

    public static ItemStack createDecoration(GuiDecorationSection decoration){
        if(decoration == null) return null;

        String materialName = decoration.getMaterial();
        if(materialName == null || materialName.isBlank()) return null;

        Material material = Material.matchMaterial(materialName.trim());
        if(material == null || material.isAir() || !material.isItem()) return null;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if(meta == null) return item;

        String name = decoration.getName();

        meta.displayName(MINI_MESSAGE.deserialize(name == null ? " " : name).decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();

        if(decoration.getLore() != null){
            for(String line : decoration.getLore()){
                if(line == null) continue;

                lore.add(MINI_MESSAGE.deserialize(line).decoration(TextDecoration.ITALIC, false));
            }
        }

        meta.lore(lore);

        if(decoration.getCustomModelData() > 0) meta.setCustomModelData(decoration.getCustomModelData());

        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createButton(CaseAppearanceSection appearance, String buttonId, Material defaultMaterial, String defaultName){
        if(appearance == null || !appearance.isEnabled()) return createButton(defaultMaterial, defaultName);
        if(appearance.getButtons() == null) return createButton(defaultMaterial, defaultName);

        GuiDecorationSection button = appearance.getButtons().get(buttonId);
        if(button == null) return createButton(defaultMaterial, defaultName);

        ItemStack item = createDecoration(button);
        if(item == null) return createButton(defaultMaterial, defaultName);

        return item;
    }
}
