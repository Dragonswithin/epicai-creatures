package ai.epic.creatures;

import ai.epic.core.api.ApiVersion;
import ai.epic.core.api.EpicAiCoreApi;
import java.lang.reflect.Proxy;

/**
 * A stand-in for Core's {@link EpicAiCoreApi} in tests: a dynamic proxy that answers only
 * {@code apiVersion()}, all this plugin asks so far. Any other call fails the test with
 * {@link UnsupportedOperationException}. Public for the tests in {@code ai.epic.creatures.tools}.
 */
public final class FakeCore {
    private FakeCore() {
    }

    /** A Core that serves this API version. */
    public static EpicAiCoreApi serving(final ApiVersion version) {
        return (EpicAiCoreApi) Proxy.newProxyInstance(EpicAiCoreApi.class.getClassLoader(), new Class<?>[] {EpicAiCoreApi.class},
            (proxy, method, arguments) -> {
                if (method.getName().equals("apiVersion")) {
                    return version;
                }
                throw new UnsupportedOperationException(method.getName());
            });
    }
}
