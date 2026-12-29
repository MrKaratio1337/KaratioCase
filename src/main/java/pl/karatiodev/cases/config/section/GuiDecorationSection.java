package pl.karatiodev.cases.config.section;

import eu.okaeri.configs.OkaeriConfig;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class GuiDecorationSection extends OkaeriConfig {

    private String material = "GRAY_STAINED_GLASS_PANE";
    private String name = " ";
    private List<String> lore = new ArrayList<>();
    private int customModelData = 0;
}
