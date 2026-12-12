
package com.ecosort.service;

import com.ecosort.model.WasteCategory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
public class RuleBasedWasteClassifier {

    private static final List<String> HAZARDOUS = List.of(
            // Batteries
            "battery", "batteries", "lithium battery", "lithium ion battery",
            "rechargeable battery", "car battery", "button battery",
            "coin cell battery", "power bank",

            // Electronic waste
            "e waste", "electronic waste", "electronics waste",
            "mobile phone", "cell phone", "smartphone",
            "laptop", "notebook computer", "desktop computer",
            "tablet", "computer monitor", "television", "tv",
            "printer", "scanner", "computer mouse",
            "keyboard", "circuit board", "motherboard",
            "electronic device", "old electronics",
            "broken electronics", "earbuds", "wireless earbuds",
            "charger", "charging cable", "computer cable",

            // Hazardous bulbs
            "cfl bulb", "compact fluorescent bulb",
            "fluorescent bulb", "fluorescent tube",
            "mercury bulb", "mercury lamp",

            // Medicines and medical waste
            "medicine", "medicines", "medication", "medications",
            "expired medicine", "expired medicines",
            "prescription drugs", "pills", "tablets medicine",
            "syringe", "syringes", "needle", "needles",
            "medical sharps", "medical waste",

            // Chemicals and household hazardous waste
            "pesticide", "pesticides", "insecticide", "herbicide",
            "chemical", "chemicals", "toxic chemical",
            "paint", "paint thinner", "solvent", "motor oil",
            "used motor oil", "engine oil", "brake fluid",
            "antifreeze", "bleach", "drain cleaner",
            "oven cleaner", "nail polish remover",
            "mercury", "thermometer mercury",
            "flammable liquid", "chemical cleaner"
    );

    private static final List<String> RECYCLABLE = List.of(
            // Plastic containers commonly accepted in some recycling systems
            "plastic bottle", "plastic bottles",
            "pet bottle", "pet bottles",
            "hdpe bottle", "hdpe bottles",
            "plastic water bottle", "plastic juice bottle",
            "plastic milk bottle", "plastic detergent bottle",
            "plastic container", "plastic containers",
            "plastic tub", "plastic tubs",
            "plastic jug", "plastic jugs",

            // Paper and cardboard
            "cardboard", "cardboard box", "cardboard boxes",
            "corrugated cardboard", "paper", "waste paper",
            "newspaper", "newspapers", "magazine", "magazines",
            "office paper", "printer paper", "notebook paper",
            "paper packaging", "paper bag", "paper bags",
            "envelope", "envelopes",

            // Glass
            "glass bottle", "glass bottles",
            "glass jar", "glass jars",
            "glass container", "glass containers",

            // Metal
            "aluminum can", "aluminium can",
            "aluminum cans", "aluminium cans",
            "metal can", "metal cans",
            "tin can", "tin cans",
            "steel can", "steel cans",
            "scrap metal", "metal container",
            "aluminum foil", "aluminium foil",

            // Other commonly recyclable materials
            "metal scrap", "clean metal",
            "empty aerosol can"
    );

    private static final List<String> BIODEGRADABLE = List.of(
            // Fruit and vegetable waste
            "banana peel", "banana peels",
            "orange peel", "orange peels",
            "lemon peel", "lemon peels",
            "fruit peel", "fruit peels",
            "fruit scrap", "fruit scraps",
            "fruit waste", "vegetable waste",
            "vegetable scrap", "vegetable scraps",
            "vegetable peel", "vegetable peels",
            "potato peel", "potato peels",
            "onion peel", "onion peels",
            "carrot peel", "carrot peels",

            // Food waste
            "food waste", "food scrap", "food scraps",
            "leftover food", "food leftovers",
            "cooked rice", "stale bread",
            "bread waste", "pasta leftovers",
            "spoiled food", "rotten fruit",
            "eggshell", "eggshells",
            "fish scraps", "meat scraps",

            // Garden waste
            "leaves", "dry leaves", "green leaves",
            "fallen leaves", "grass clippings",
            "garden waste", "garden trimmings",
            "plant waste", "plant trimmings",
            "flowers", "flower waste",
            "weeds", "twigs", "small branches",
            "untreated wood", "sawdust",

            // Other organic waste
            "coffee grounds", "coffee waste",
            "tea leaves", "tea bags",
            "coconut shell", "coconut husk",
            "paper towel", "paper towels",
            "tissue paper", "natural cotton scraps"
    );

    private static final List<String> AMBIGUOUS = List.of(
            // Plastic and mixed packaging
            "plastic bag", "plastic bags",
            "plastic wrapper", "plastic wrappers",
            "plastic wrap", "cling film",
            "bubble wrap", "plastic film",
            "styrofoam", "thermocol",
            "foam", "foam packaging",
            "multi layer packaging",
            "mixed material packaging",
            "snack packet", "snack packets",
            "chip packet", "chip packets",
            "milk carton", "juice carton",
            "tetra pak", "tetra pack",

            // Containers and mixed materials
            "pizza box", "takeaway container",
            "food container", "food packaging",
            "plastic cutlery", "disposable cup",
            "disposable plate", "disposable container",
            "broken glass", "ceramic",
            "ceramic plate", "mirror",
            "window glass",

            // Electronics-related accessories and uncertain products
            "phone case", "mobile cover",
            "phone cover", "plastic phone case",
            "silicone phone case", "rubber phone case",
            "led bulb", "light bulb", "incandescent bulb",

            // Textiles and miscellaneous
            "clothing", "old clothes", "fabric",
            "textile", "shoes", "footwear",
            "leather", "mattress", "carpet",
            "diaper", "sanitary pad"
    );

    public Optional<WasteClassificationAgent.AgentClassification> classify(
            String itemName
    ) {
        if (itemName == null || itemName.isBlank()) {
            return Optional.empty();
        }

        String normalized = normalize(itemName);

        // Uncertain items should not be assigned a category automatically.
        if (containsAny(normalized, AMBIGUOUS)) {
            return Optional.empty();
        }

        // Hazardous waste is checked before ordinary recycling.
        if (containsAny(normalized, HAZARDOUS)) {
            return Optional.of(result(
                    WasteCategory.HAZARDOUS,
                    "This item may contain hazardous substances, electronic components, "
                            + "or materials that require special handling.",
                    "Keep it separate from ordinary household waste. Use an appropriate "
                            + "municipal hazardous-waste, e-waste, battery, or medical "
                            + "collection service that accepts this item.",
                    "Do not open, crush, burn, or mix it with other waste. Keep damaged "
                            + "or leaking items isolated and follow local disposal guidance.",
                    "Proper collection helps prevent harmful substances from contaminating "
                            + "soil, water, and the surrounding environment."
            ));
        }

        if (containsAny(normalized, RECYCLABLE)) {
            return Optional.of(result(
                    WasteCategory.RECYCLABLE,
                    "This item is commonly recyclable when it is made from the identified "
                            + "material and is accepted by the local recycling system.",
                    "Place it in the appropriate recycling stream only if your municipality "
                            + "accepts that material. Otherwise, use an approved collection "
                            + "or residual-waste service.",
                    "Empty and rinse containers, allow them to dry, and separate different "
                            + "materials where practical. Avoid recycling heavily soiled items.",
                    "Recycling helps recover useful materials, conserve natural resources, "
                            + "and reduce the amount of waste sent to landfill."
            ));
        }

        if (containsAny(normalized, BIODEGRADABLE)) {
            return Optional.of(result(
                    WasteCategory.BIODEGRADABLE,
                    "This organic material can break down naturally under suitable "
                            + "composting conditions.",
                    "Place it in an approved home compost, community compost, or municipal "
                            + "organic-waste collection service.",
                    "Remove stickers and non-organic packaging. Balance wet food scraps "
                            + "with dry leaves or other approved composting materials.",
                    "Composting can return nutrients to the soil and reduce organic waste "
                            + "sent to landfill."
            ));
        }

        return Optional.empty();
    }

    private static WasteClassificationAgent.AgentClassification result(
            WasteCategory category,
            String reason,
            String disposal,
            String preparation,
            String impact
    ) {
        return new WasteClassificationAgent.AgentClassification(
                category,
                reason,
                disposal,
                preparation,
                impact,
                null
        );
    }

    private static boolean containsAny(
            String item,
            List<String> phrases
    ) {
        return phrases.stream()
                .map(RuleBasedWasteClassifier::normalize)
                .anyMatch(phrase ->
                        (" " + item + " ").contains(" " + phrase + " ")
                );
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }
}
