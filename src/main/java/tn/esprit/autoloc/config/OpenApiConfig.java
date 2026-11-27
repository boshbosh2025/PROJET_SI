package tn.esprit.autoloc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Configuration
public class OpenApiConfig {

    /** Ordre d'affichage des sections dans Swagger UI. */
    private static final List<String> ORDRE_TAGS = Arrays.asList(
            "Agences", "Véhicules", "Équipements", "Clients", "Employés", "Recherches");

    private static final Pattern NUM_Q = Pattern.compile("^Q(\\d+)");

    @Bean
    public OpenAPI autolocOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("AutoLoc API")
                .description("Plateforme de gestion de location de véhicules multi-agences")
                .version("0.0.1"));
    }

    /** Trie les sections (tags) et, dans chaque section, les chemins : Recherches dans l'ordre Q1, Q2, Q3... */
    @Bean
    public OpenApiCustomizer triSwagger() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            List<Tag> tags = new ArrayList<>(openApi.getTags() == null ? Collections.<Tag>emptyList() : openApi.getTags());
            tags.sort(Comparator.comparingInt(t -> rang(t.getName())));
            openApi.setTags(tags);

            List<Map.Entry<String, PathItem>> entrees = new ArrayList<>(openApi.getPaths().entrySet());
            entrees.sort(Comparator
                    .comparingInt((Map.Entry<String, PathItem> e) -> rang(premierTag(e.getValue())))
                    .thenComparingInt(e -> numeroQuestion(e.getValue()))
                    .thenComparing(Map.Entry::getKey));
            Paths tries = new Paths();
            entrees.forEach(e -> tries.addPathItem(e.getKey(), e.getValue()));
            openApi.setPaths(tries);
        };
    }

    private static int rang(String tag) {
        int i = ORDRE_TAGS.indexOf(tag);
        return i < 0 ? ORDRE_TAGS.size() : i;
    }

    private static String premierTag(PathItem item) {
        return item.readOperations().stream()
                .flatMap(o -> o.getTags() == null ? java.util.stream.Stream.<String>empty() : o.getTags().stream())
                .findFirst().orElse("");
    }

    private static int numeroQuestion(PathItem item) {
        return item.readOperations().stream()
                .map(o -> o.getSummary() == null ? "" : o.getSummary())
                .map(NUM_Q::matcher)
                .filter(Matcher::find)
                .mapToInt(m -> Integer.parseInt(m.group(1)))
                .findFirst().orElse(0);
    }
}