package pl.karatiodev.cases.config.section;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class GuiDecorationSection {

    private String material = "GRAY_STAINED_GLASS_PANE";
    private String name = " ";
    private List<String> lore = new ArrayList<>();
    private int customModelData = 0;
}
