package pl.karatiodev.cases.config.section;

import eu.okaeri.configs.OkaeriConfig;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class CaseAppearanceSection extends OkaeriConfig {

    private boolean enabled = false;
    private String previewTitle = "";
    private String animationTitle = "";
    private String editingTitle = "";

    private List<String> background = new ArrayList<>(List.of(
            "GGGGGGGGG",
            "G.......G",
            "G.......G",
            "G.......G",
            "G.......G",
            "GGGGGGGGG"
    ));

    private List<String> editorBackground = new ArrayList<>(List.of(
            "GGGGGGGGG",
            "G.......G",
            "G.......G",
            "G.......G",
            "GGGGGGGGG",
            "GGGGGGGGG"
    ));

    private List<String> animationBackground = new ArrayList<>(List.of(
            "GGGGGGGGG",
            ".........",
            "GGGGGGGGG"
    ));

    private Map<String, GuiDecorationSection> buttons = new LinkedHashMap<>();
    private List<Integer> previewButtons = new ArrayList<>();
    private List<Integer> editorButtons = new ArrayList<>();
    private Map<String, GuiDecorationSection> decorations = new LinkedHashMap<>();

    public CaseAppearanceSection() {
        decorations.put("G", new GuiDecorationSection());
    }
}
