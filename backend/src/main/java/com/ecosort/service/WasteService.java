package com.ecosort.service;

import com.ecosort.dto.AnalyticsDto;
import com.ecosort.dto.CategoryDto;
import com.ecosort.dto.GuideDto;
import com.ecosort.dto.StatsDto;
import com.ecosort.dto.WasteRecordDto;
import com.ecosort.model.WasteCategory;
import com.ecosort.model.WasteRecord;
import com.ecosort.repository.WasteRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WasteService {
    private static final Logger log = LoggerFactory.getLogger(WasteService.class);
    private static final String RULE_SOURCE = "RULE_BASED";
    private final WasteRecordRepository repository;
    private final RuleBasedWasteClassifier ruleClassifier;
    private final ObjectProvider<WasteClassificationAgent> agentProvider;

    public WasteService(WasteRecordRepository repository,
                        RuleBasedWasteClassifier ruleClassifier,
                        ObjectProvider<WasteClassificationAgent> agentProvider) {
        this.repository = repository;
        this.ruleClassifier = ruleClassifier;
        this.agentProvider = agentProvider;
    }

    @Transactional
    public WasteRecordDto classify(String itemName) {
        String cleanName = itemName.trim().replaceAll("\\s+", " ");
        WasteClassificationAgent.AgentClassification classification = null;
        String source = RULE_SOURCE;
        WasteClassificationAgent agent = agentProvider.getIfAvailable();

        if (agent != null) {
            try {
                Optional<WasteClassificationAgent.AgentClassification> agentResult = agent.classify(cleanName);
                if (agentResult.isPresent() && isValid(agentResult.get())) {
                    classification = agentResult.get();
                    source = "AI_AGENT";
                } else if (agentResult.isPresent()) {
                    log.warn("Waste AI agent returned an invalid result; using the rules-based fallback.");
                }
            } catch (RuntimeException exception) {
                log.warn("Waste AI agent failed; using the rules-based fallback.", exception);
            }
        }

        if (classification == null) {
            classification = ruleClassifier.classify(cleanName)
                    .orElseThrow(() -> new ClassificationException(
                            "We need more detail before classifying this item. Add its material, condition, or intended use."));
        }

        WasteRecord saved = repository.save(new WasteRecord(
                cleanName, classification.category(), classification.reason(),
                classification.disposalInstructions(), classification.preparationInstructions(),
                classification.environmentalImpact(), source, classification.confidence()
        ));
        return WasteRecordDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<WasteRecordDto> history(String query, WasteCategory category) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .filter(record -> category == null || record.getCategory() == category)
                .filter(record -> normalizedQuery.isEmpty()
                        || record.getItemName().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .map(WasteRecordDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        return stats(repository.count(), repository.countByCategory(WasteCategory.BIODEGRADABLE),
                repository.countByCategory(WasteCategory.RECYCLABLE),
                repository.countByCategory(WasteCategory.HAZARDOUS));
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        StatsDto counts = stats();
        return List.of(
                new CategoryDto(WasteCategory.BIODEGRADABLE, "Biodegradable",
                        "Organic materials that can break down naturally in suitable composting conditions.",
                        "#15966a", List.of("Banana peel", "Vegetable scraps", "Leaves", "Eggshells"),
                        "Use an accepted compost or organics collection; follow local rules for food scraps.",
                        "Composting returns nutrients to soil and can reduce organic waste in landfill.", counts.biodegradable()),
                new CategoryDto(WasteCategory.RECYCLABLE, "Recyclable",
                        "Materials that can be collected and reprocessed when clean and accepted locally.",
                        "#3984db", List.of("Clean plastic bottles", "Cardboard", "Glass bottles", "Aluminum cans"),
                        "Empty, rinse, dry, and sort according to your local recycling program.",
                        "Recycling can conserve raw materials and reduce demand for virgin resources.", counts.recyclable()),
                new CategoryDto(WasteCategory.HAZARDOUS, "Hazardous",
                        "Items that may contain toxic, corrosive, flammable, or otherwise harmful components.",
                        "#e35d5b", List.of("Batteries", "E-waste", "Expired medicines", "Chemical waste"),
                        "Keep separate and take to a designated hazardous-waste, e-waste, battery, or pharmacy collection point.",
                        "Safe collection helps prevent harmful substances from reaching people, soil, and water.", counts.hazardous())
        );
    }

    @Transactional(readOnly = true)
    public AnalyticsDto analytics(String requestedPeriod) {
        String period = requestedPeriod == null ? "7d" : requestedPeriod.toLowerCase(Locale.ROOT);
        int days;
        int months;
        switch (period) {
            case "7d" -> { days = 7; months = 0; }
            case "30d" -> { days = 30; months = 0; }
            case "12m" -> { days = 0; months = 12; }
            default -> throw new IllegalArgumentException("Choose an analytics period of 7d, 30d, or 12m.");
        }

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate firstDate = months > 0 ? today.withDayOfMonth(1).minusMonths(months - 1L) : today.minusDays(days - 1L);
        List<WasteRecord> records = repository.findAllByCreatedAtAfterOrderByCreatedAtAsc(
                firstDate.atStartOfDay().toInstant(ZoneOffset.UTC));
        DateTimeFormatter formatter = months > 0
                ? DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH)
                : DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

        Map<LocalDate, EnumMap<WasteCategory, Long>> grouped = new LinkedHashMap<>();
        int bucketCount = months > 0 ? months : days;
        for (int i = 0; i < bucketCount; i++) {
            LocalDate date = months > 0 ? firstDate.plusMonths(i) : firstDate.plusDays(i);
            grouped.put(date, emptyCounts());
        }
        for (WasteRecord record : records) {
            LocalDate date = record.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            LocalDate bucket = months > 0 ? date.withDayOfMonth(1) : date;
            EnumMap<WasteCategory, Long> counts = grouped.get(bucket);
            if (counts != null) {
                counts.compute(record.getCategory(), (key, value) -> value + 1);
            }
        }

        List<AnalyticsDto.TrendPoint> trend = grouped.entrySet().stream()
                .map(entry -> new AnalyticsDto.TrendPoint(
                        entry.getKey().format(formatter),
                        entry.getValue().get(WasteCategory.BIODEGRADABLE),
                        entry.getValue().get(WasteCategory.RECYCLABLE),
                        entry.getValue().get(WasteCategory.HAZARDOUS)))
                .toList();

        Map<String, Long> itemCounts = records.stream().collect(Collectors.groupingBy(
                record -> record.getItemName().toLowerCase(Locale.ROOT),
                LinkedHashMap::new, Collectors.counting()));
        Map<String, String> displayNames = records.stream().collect(Collectors.toMap(
                record -> record.getItemName().toLowerCase(Locale.ROOT), WasteRecord::getItemName,
                (first, ignored) -> first, LinkedHashMap::new));
        List<AnalyticsDto.PopularItem> popular = itemCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                .limit(5)
                .map(entry -> new AnalyticsDto.PopularItem(displayNames.get(entry.getKey()), entry.getValue()))
                .toList();

        long biodegradable = records.stream().filter(r -> r.getCategory() == WasteCategory.BIODEGRADABLE).count();
        long recyclable = records.stream().filter(r -> r.getCategory() == WasteCategory.RECYCLABLE).count();
        long hazardous = records.stream().filter(r -> r.getCategory() == WasteCategory.HAZARDOUS).count();
        return new AnalyticsDto(period, trend, popular, stats(records.size(), biodegradable, recyclable, hazardous));
    }

    @Transactional(readOnly = true)
    public GuideDto guide() {
        return new GuideDto(List.of(
                new GuideDto.GuideEntry("Composting", "Biodegradable",
                        "Turn accepted organic waste into a soil amendment using a suitable home, community, or municipal composting service.",
                        List.of("Check which food scraps your program accepts.", "Layer moist scraps with dry leaves or other approved brown material.", "Keep the compost aerated and follow the service's instructions."), false),
                new GuideDto.GuideEntry("Paper recycling", "Recyclable",
                        "Clean, dry paper and cardboard are commonly recyclable, subject to local collection rules.",
                        List.of("Keep paper dry and free of food or grease.", "Flatten cardboard boxes.", "Remove plastic film and other non-paper packaging."), false),
                new GuideDto.GuideEntry("Plastic recycling", "Recyclable",
                        "Plastic resin types and accepted items vary widely by location; a recycling symbol alone does not guarantee acceptance.",
                        List.of("Check your municipality's accepted-item list.", "Empty and rinse accepted containers.", "Keep bags and film out of curbside bins unless a dedicated program accepts them."), false),
                new GuideDto.GuideEntry("Glass recycling", "Recyclable",
                        "Bottles and jars may be accepted in local glass programs; broken glass is often handled differently.",
                        List.of("Check local rules for colors and container types.", "Empty and rinse bottles or jars.", "Do not put broken glass in a bin unless your program specifically permits it."), false),
                new GuideDto.GuideEntry("Metal recycling", "Recyclable",
                        "Metal cans are often recyclable when empty and accepted by the local service.",
                        List.of("Empty food and drink cans.", "Rinse away significant residue.", "Follow instructions for lids and sharp edges."), false),
                new GuideDto.GuideEntry("E-waste", "Hazardous",
                        "Electronics can contain valuable materials as well as components that require specialist handling.",
                        List.of("Use an authorized e-waste collection or take-back program.", "Remove personal data from devices before handing them in.", "Do not dismantle devices unless qualified to do so."), true),
                new GuideDto.GuideEntry("Batteries", "Hazardous",
                        "Batteries can ignite or leak when damaged, crushed, or placed in ordinary waste.",
                        List.of("Use a designated battery collection point.", "Keep batteries dry and protect terminals where local guidance recommends it.", "Do not crush, puncture, or burn batteries."), true),
                new GuideDto.GuideEntry("Medicines", "Hazardous",
                        "Medicines should be kept out of drains and waterways and handled through an approved collection route.",
                        List.of("Use a pharmacy or municipal medicine take-back program.", "Keep medicines in their original packaging where practical.", "Do not flush medicines unless official local guidance specifically says to."), true)
        ));
    }

    public String dailyTip() {
        List<String> tips = List.of(
                "A quick rinse can help keep accepted containers clean for recycling.",
                "Keep batteries out of household bins and use a designated collection point.",
                "Check your local program before recycling plastic bags or film.",
                "Keep food-soiled paper out of recycling unless your local program accepts it.",
                "Composting accepted food scraps can help return nutrients to soil."
        );
        int dayOfYear = LocalDate.now(ZoneOffset.UTC).getDayOfYear();
        return tips.get(dayOfYear % tips.size());
    }

    @Transactional
    public void delete(long id) {
        if (!repository.existsById(id)) {
            throw new java.util.NoSuchElementException("Classification not found.");
        }
        repository.deleteById(id);
    }

    private static boolean isValid(WasteClassificationAgent.AgentClassification result) {
        return result.category() != null
                && hasText(result.reason())
                && hasText(result.disposalInstructions())
                && hasText(result.preparationInstructions())
                && hasText(result.environmentalImpact())
                && (result.confidence() == null
                    || (Double.isFinite(result.confidence()) && result.confidence() >= 0 && result.confidence() <= 1));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static EnumMap<WasteCategory, Long> emptyCounts() {
        EnumMap<WasteCategory, Long> counts = new EnumMap<>(WasteCategory.class);
        for (WasteCategory category : WasteCategory.values()) {
            counts.put(category, 0L);
        }
        return counts;
    }

    private static StatsDto stats(long total, long biodegradable, long recyclable, long hazardous) {
        return new StatsDto(total, biodegradable, recyclable, hazardous);
    }
}
