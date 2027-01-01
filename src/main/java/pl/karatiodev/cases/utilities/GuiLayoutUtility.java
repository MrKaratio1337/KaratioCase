package pl.karatiodev.cases.utilities;

import lombok.experimental.UtilityClass;

import java.util.HashSet;
import java.util.List;

@UtilityClass
public class GuiLayoutUtility {

    public static List<Integer> defaultButtons(int size){
        return List.of(
                size - 9,
                size - 5,
                size - 1
        );
    }

    public static boolean isValidButtons(List<Integer> buttons, int size){
        if(buttons == null || buttons.size() != 3) return false;
        if(new HashSet<>(buttons).size() != buttons.size()) return false;

        for(Integer slot : buttons)
            if(slot == null || slot < 0 || slot >= size)
                return false;
        return true;
    }

    public static List<Integer> resolveButtons(List<Integer> configured, int size){
        if(isValidButtons(configured, size)) return List.copyOf(configured);

        return defaultButtons(size);
    }
}
