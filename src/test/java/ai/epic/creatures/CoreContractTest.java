package ai.epic.creatures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.epic.core.api.ApiVersion;
import ai.epic.core.api.EpicAiCoreApi;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Proves {@link CoreContract} follows Core's same-major, at-least-minor rule from API 3.0 and
 * submits under the {@code plugin.yml} name in lower case. Core is a dynamic proxy that answers
 * only {@code apiVersion()}; any other call fails the test.
 */
final class CoreContractTest {
    @Test
    void acceptsTheRequiredAndANewerMinor() {
        assertTrue(CoreContract.refusal(core(new ApiVersion(3, 0))).isEmpty());
        assertTrue(CoreContract.refusal(core(new ApiVersion(3, 1))).isEmpty());
    }

    @Test
    void refusesAnotherMajor() {
        assertEquals(Optional.of("EpicAI-Core API 2.122 does not support 3.0"), CoreContract.refusal(core(new ApiVersion(2, 122))));
        assertEquals(Optional.of("EpicAI-Core API 4.0 does not support 3.0"), CoreContract.refusal(core(new ApiVersion(4, 0))));
    }

    @Test
    void submitsAsThePluginYmlNameInLowerCase() {
        assertEquals("epicai-creatures", CoreContract.PLUGIN_KEY.value());
    }

    private static EpicAiCoreApi core(final ApiVersion version) {
        return (EpicAiCoreApi) Proxy.newProxyInstance(EpicAiCoreApi.class.getClassLoader(), new Class<?>[] {EpicAiCoreApi.class},
            (proxy, method, arguments) -> {
                if (method.getName().equals("apiVersion")) {
                    return version;
                }
                throw new UnsupportedOperationException(method.getName());
            });
    }
}
