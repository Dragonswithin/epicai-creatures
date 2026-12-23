package ai.epic.creatures.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ai.epic.core.api.ApiVersion;
import ai.epic.creatures.FakeCore;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/**
 * Proves the one operation of {@link CreaturesTools}, what it refuses, that full access offers
 * nothing more, and that {@code config.yml} ships with the AI tools off and holds no other setting.
 * How each configured word is read is proved by {@link ToolSocketTest}. The answer is written and
 * read as JSON first, so the assertions see what a client sees.
 */
final class CreaturesToolsTest {
    private final ToolCatalog catalog = CreaturesTools.catalog("EpicAI-Creatures", "1.2.3", FakeCore.serving(new ApiVersion(3, 60)));

    @Test
    void statusSaysWhatCoreServesAndWhatThatMeans() throws Exception {
        final ToolCatalog.Call call = this.catalog.prepare("status", Map.of(), ToolAccess.READ);
        final Object answer = ToolJson.read(ToolJson.write(call.read()));
        assertEquals(ToolCatalog.Lane.SERVER, call.lane());
        assertEquals(ToolJson.object(
            "version", "1.2.3",
            "core", ToolJson.object("apiFound", "3.60", "apiRequired", "3.0"),
            "creatureKinds", List.of(),
            "meaning", "no creature actor kind is served yet, so every mob keeps its vanilla AI",
            "notes", List.of("creatureKinds is what Core API 3.53 serves, the version this plugin was last checked against."
                + " Core has no read that lists its kinds, so one that a newer Core adds does not show here.")
        ), answer);
    }

    @Test
    void statusTakesNoInput() {
        final ToolFailure failure = assertThrows(ToolFailure.class,
            () -> this.catalog.prepare("status", Map.of("kind", "cod"), ToolAccess.READ));
        assertEquals(ToolFailure.Code.INVALID_INPUT, failure.code());
    }

    @Test
    void offersNothingElseWithReadOrFullAccessAndNamesNoCommand() {
        for (final ToolAccess access : List.of(ToolAccess.READ, ToolAccess.FULL)) {
            final Map<?, ?> described = (Map<?, ?>) ToolJson.read(ToolJson.write(this.catalog.describe(access)));
            assertEquals(List.of("status"),
                ((List<?>) described.get("operations")).stream().map(operation -> ((Map<?, ?>) operation).get("name")).toList());
            assertFalse(described.containsKey("accessNote"), "nothing is held back from " + access);
            assertEquals(List.of(), described.get("commands"));
            final ToolFailure failure = assertThrows(ToolFailure.class,
                () -> this.catalog.prepare("creatures", Map.of(), access));
            assertEquals(ToolFailure.Code.UNKNOWN_TOOL, failure.code());
        }
    }

    @Test
    void theAiToolsShipSwitchedOffAndAreTheOnlySetting() throws IOException {
        try (InputStream in = Objects.requireNonNull(CreaturesToolsTest.class.getResourceAsStream("/config.yml"))) {
            assertEquals(List.of("ai-tools:", "  access: \"off\""), new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                .filter(line -> !line.isBlank() && !line.startsWith("#")).toList());
        }
    }
}
