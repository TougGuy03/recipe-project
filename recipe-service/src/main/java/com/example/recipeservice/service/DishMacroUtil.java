package com.example.recipeservice.service;

import com.example.recipeservice.enums.DishCategory;

import java.util.List;
import java.util.regex.Pattern;

public class DishMacroUtil {
    public record MacroResult(String cleanedName, DishCategory derivedCategory) {
    }

    private record Macro(String text, DishCategory category) {
    }

        private static final List<Macro> MACROS = List.of(
            new Macro("!\u0434\u0435\u0441\u0435\u0440\u0442", DishCategory.DESSERT),
            new Macro("!\u043f\u0435\u0440\u0432\u043e\u0435", DishCategory.FIRST),
            new Macro("!\u0432\u0442\u043e\u0440\u043e\u0435", DishCategory.SECOND),
            new Macro("!\u043d\u0430\u043f\u0438\u0442\u043e\u043a", DishCategory.DRINK),
            new Macro("!\u0441\u0430\u043b\u0430\u0442", DishCategory.SALAD),
            new Macro("!\u0441\u0443\u043f", DishCategory.SOUP),
            new Macro("!\u043f\u0435\u0440\u0435\u043a\u0443\u0441", DishCategory.SNACK)
    );

    public static MacroResult applyFirstMacro(String originalName) {
        if (originalName == null) {
            return new MacroResult(null, null);
        }

        String name = originalName;
        String lowerName = name.toLowerCase();
        int bestIdx = Integer.MAX_VALUE;
        Macro bestMacro = null;

        for (Macro macro : MACROS) {
            int idx = lowerName.indexOf(macro.text().toLowerCase());
            if (idx >= 0 && idx < bestIdx) {
                bestIdx = idx;
                bestMacro = macro;
            }
        }

        if (bestMacro == null) {
            return new MacroResult(normalizeSpaces(name), null);
        }

        String cleaned = name;
        for (Macro macro : MACROS) {
            cleaned = cleaned.replaceAll("(?iu)" + Pattern.quote(macro.text()), " ");
        }
        cleaned = normalizeSpaces(cleaned);
        return new MacroResult(cleaned, bestMacro.category());
    }

    private static String normalizeSpaces(String s) {
        return s == null ? null : s.replaceAll("\\s+", " ").trim();
    }
}


