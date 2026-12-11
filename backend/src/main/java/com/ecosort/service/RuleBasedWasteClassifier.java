package com.ecosort.service;

import com.ecosort.model.WasteCategory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
public class RuleBasedWasteClassifier {
    private static final List<String> HAZARDOUS = List.of(
            "battery", "batteries", "lithium battery", "e waste", "electronic waste",
            "phone", "laptop", "charger", "medicine", "medicines", "medication", "medications", "pills",
            "pesticide", "chemical", "paint", "solvent", "motor oil",
            "fluorescent bulb", "light bulb"
    );
    private static final List<String> RECYCLABLE = List.of(
            "plastic bottle", "cardboard", "newspaper", "paper", "glass bottle",
            "aluminum can", "aluminium can", "metal can", "glass jar", "tin can"
    );
    private static final List<String> BIODEGRADABLE = List.of(
            "banana peel", "banana peels", "vegetable scrap", "vegetable scraps", "food scrap", "food scraps",
            "fruit scrap", "fruit scraps", "leaves", "flower", "flowers", "eggshell", "eggshells",
            "coffee grounds", "tea leaves"
    );
    private static final List<String> AMBIGUOUS = List.of(
            "plastic bag", "plastic wrap", "styrofoam", "foam", "milk carton",
            "pizza box", "takeaway container", "food container", "broken glass",
            "clothing", "fabric", "textile", "light bulb"
    );

    public Optional<WasteClassificationAgent.AgentClassification> classify(String itemName) {
        String normalized = normalize(itemName);

        if (containsAny(normalized, AMBIGUOUS)) {
            return Optional.empty();
        }
        if (containsAny(normalized, HAZARDOUS)) {
            return Optional.of(result(WasteCategory.HAZARDOUS,
                    "This item may contain hazardous substances or components that can harm people and the environment.",
                    "Keep it separate from household bins. Use a municipal hazardous-waste, e-waste, battery, or pharmacy collection point that accepts this item. Never pour chemicals or medicines down a drain.",
                    "Do not open, crush, burn, or mix it with other materials. Keep leaking or damaged items isolated and seek local hazardous-waste advice.",
                    "Dedicated collection helps prevent toxic substances from contaminating soil and water."));
        }
        if (containsAny(normalized, RECYCLABLE)) {
            return Optional.of(result(WasteCategory.RECYCLABLE,
                    "This item is commonly accepted in recycling streams when it is made from the named material and is free of significant food or liquid residue.",
                    "Place it in the appropriate local recycling stream only if your municipality accepts that material. Otherwise use a local drop-off or residual-waste service.",
                    "Empty and rinse containers, let them dry, and separate materials where practical. Do not recycle heavily soiled items.",
                    "Recovering usable material can reduce demand for virgin resources and keep recyclable material out of landfill."));
        }
        if (containsAny(normalized, BIODEGRADABLE)) {
            return Optional.of(result(WasteCategory.BIODEGRADABLE,
                    "This organic material can break down naturally under suitable composting conditions.",
                    "Add it to a permitted home compost, community compost, or municipal organics collection. Follow local rules for accepted food scraps.",
                    "Remove stickers and non-organic packaging. Balance wet food scraps with dry leaves or other approved brown material.",
                    "Composting can return nutrients to soil and reduce the amount of organic waste sent to landfill."));
        }
        return Optional.empty();
    }

    private static WasteClassificationAgent.AgentClassification result(
            WasteCategory category, String reason, String disposal,
            String preparation, String impact
    ) {
        return new WasteClassificationAgent.AgentClassification(
                category, reason, disposal, preparation, impact, null
        );
    }

    private static boolean containsAny(String item, List<String> phrases) {
        return phrases.stream().map(RuleBasedWasteClassifier::normalize)
                .anyMatch(phrase -> (" " + item + " ").contains(" " + phrase + " "));
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }
}
