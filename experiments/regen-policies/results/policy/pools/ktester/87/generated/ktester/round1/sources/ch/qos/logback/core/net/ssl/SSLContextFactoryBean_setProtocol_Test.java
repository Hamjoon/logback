package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.SSLContext;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.Context;
import java.util.stream.Stream;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    private MockContextAware context;

    /**
     * Very small mock implementation of {@link ContextAware} that records
     * informational messages so that the tests can assert on them.
     */
    private static class MockContextAware implements ContextAware {

        private final Context context = new ContextBase();

        private final List<String> infoMessages = new ArrayList<>();

        @Override
        public void setContext(Context context) {
            // no‑op for this mock
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " (" + ex + ")");
        }

        @Override
        public void addWarn(String msg) {
            // ignore for this mock
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // ignore for this mock
        }

        @Override
        public void addError(String msg) {
            // ignore for this mock
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // ignore for this mock
        }

        @Override
        public void addStatus(Status status) {
            // ignore for this mock
        }

//         @Override
//         public void addStatusListener(StatusListener listener) {
//             // ignore for this mock
//         }

        /**
         * Returns {@code true} if any recorded info message contains the supplied
         * substring.
         */
        boolean hasInfoMatching(String substring) {
            return infoMessages.stream().anyMatch(m -> m.contains(substring));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        context = new MockContextAware();
    }

    /**
     * Provides a stream of arguments covering all single‑call scenarios from the
     * JSON test specification (typical, empty, whitespace, special chars, etc.).
     */
    private static Stream<Arguments> protocolProvider() {
        return Stream.of(arguments("TLSv1.2", "TLSv1.2", "setProtocol - typical protocol"), arguments("", "", "setProtocol - empty string"), arguments("   ", "   ", "setProtocol - whitespace only"), arguments(generateLongString(10_000), generateLongString(10_000), "setProtocol - very long string"), arguments("TLS@#%$^&*()_+|~`", "TLS@#%$^&*()_+|~`", "setProtocol - special characters"), arguments("1234567890", "1234567890", "setProtocol - numeric string"), arguments("tLsV1.3", "tLsV1.3", "setProtocol - mixed case protocol"), arguments("  TLSv1.2  ", "  TLSv1.2  ", "setProtocol - leading and trailing whitespace"), arguments("TLS✓", "TLS✓", "setProtocol - Unicode characters"), arguments("\nTLSv1.2", "\nTLSv1.2", "setProtocol - newline character"), arguments("a", "a", "setProtocol - single character"));
    }

    /**
     * Helper that creates a string consisting of {@code length} repetitions of
     * the character {@code ch}.
     */
    private static String generateLongString(int length) {
        return "A".repeat(length);
    }

    @Test
    @DisplayName("setProtocol stores the supplied protocol string")
    void shouldStoreProvidedProtocol() {
        // given
        String expectedProtocol = "TLSv1.2";
        // when
        factoryBean.setProtocol(expectedProtocol);
        // then
        assertEquals(expectedProtocol, factoryBean.getProtocol(), "The protocol retrieved via getProtocol() should match the value set by setProtocol()");
    }

    @Test
    @DisplayName("setProtocol accepts null values")
    void shouldAcceptNullProtocol() {
        // when
        factoryBean.setProtocol(null);
        // then
        assertNull(factoryBean.getProtocol(), "When null is supplied to setProtocol, getProtocol() should return null");
    }

    @Test
    @DisplayName("createContext uses the configured protocol")
    void createdContextRespectsConfiguredProtocol() throws Exception {
        // given
        String protocol = "TLSv1.3";
        factoryBean.setProtocol(protocol);
        // when
        SSLContext sslContext = factoryBean.createContext(context);
        // then
        assertNotNull(sslContext, "SSLContext should be created even when a custom protocol is set");
        assertEquals(protocol, sslContext.getProtocol(), "The SSLContext protocol should match the protocol configured via setProtocol()");
        // Verify that an informational message containing the protocol appears in the context log.
        assertTrue(context.hasInfoMatching("SSL protocol '" + protocol + "'"), "Context should log the configured SSL protocol");
    }

    @Test
    @DisplayName("multiple sequential setProtocol calls overwrite previous value")
    void shouldOverwriteProtocolOnSubsequentCalls() {
        // first call
        factoryBean.setProtocol("TLSv1.1");
        // second call with a different value
        factoryBean.setProtocol("TLSv1.3");
        assertEquals("TLSv1.3", factoryBean.getProtocol(), "The second call should replace the protocol set by the first call");
    }

    @Test
    @DisplayName("idempotent setProtocol when the same value is set twice")
    void shouldRemainSameWhenSettingIdenticalProtocol() {
        factoryBean.setProtocol("TLSv1.2");
        factoryBean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factoryBean.getProtocol(), "Setting the same protocol twice should leave the stored value unchanged");
    }
}