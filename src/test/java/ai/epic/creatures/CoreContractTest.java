package ai.epic.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.epic.core.api.ApiVersion;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Proves {@link CoreContract} follows Core's same-major, at-least-minor rule from API 3.0 and
 * submits under the {@code plugin.yml} name in lower case.
 */
final class CoreContractTest {
    @Test
    void acceptsTheRequiredAndANewerMinor() {
        assertTrue(CoreContract.refusal(FakeCore.serving(new ApiVersion(3, 0))).isEmpty());
        assertTrue(CoreContract.refusal(FakeCore.serving(new ApiVersion(3, 1))).isEmpty());
    }

    @Test
    void refusesAnotherMajor() {
        assertEquals(Optional.of("EpicAI-Core API 2.122 does not support 3.0"),
            CoreContract.refusal(FakeCore.serving(new ApiVersion(2, 122))));
        assertEquals(Optional.of("EpicAI-Core API 4.0 does not support 3.0"),
            CoreContract.refusal(FakeCore.serving(new ApiVersion(4, 0))));
    }

    @Test
    void submitsAsThePluginYmlNameInLowerCase() {
        assertEquals("epicai-creatures", CoreContract.PLUGIN_KEY.value());
    }
}
