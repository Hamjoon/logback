package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setExcludedProtocols_Test {

    /**
     * Mock implementation of {@link SSLConfigurable} used in the tests.
     */
    private MockSSLConfigurable configurable;

    /**
     * Instance under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Simple mock implementation of {@link SSLConfigurable} used only for the
     * purposes of these tests.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols = new String[0];

        private String[] enabledProtocols = new String[0];

        /**
         * Allows the test to define which protocols the underlying socket reports as supported.
         */
        void setSupportedProtocols(String[] protocols) {
            this.supportedProtocols = protocols != null ? protocols.clone() : new String[0];
            // By default the enabled list mirrors the supported list.
            this.enabledProtocols = this.supportedProtocols.clone();
        }

        // ----------------------------------------------------------------------
        // Implementation of SSLConfigurable (only the methods required by the
        // production code are meaningfully implemented; the rest are stubs).
        // ----------------------------------------------------------------------
        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols != null ? supportedProtocols.clone() : null;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return enabledProtocols != null ? enabledProtocols.clone() : null;
//         }

        // Cipher‑suite related methods – not exercised by the current test suite.
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        public void setEnabledCipherSuites(String[] suites) {
            // no‑op
        }

        public String[] getEnabledCipherSuites() {
            return new String[0];
        }

        // Hostname‑verification related methods – not needed for these tests.
        public void setHostnameVerification(boolean hostnameVerification) {
            // no‑op
        }

        public boolean isHostnameVerificationEnabled() {
            return false;
        }

        // SSLConfigurable also requires a client‑auth related method.
        @Override
        public void setWantClientAuth(boolean want) {
            // no‑op – not needed for the current test suite
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configuration and mock for each test to avoid state leakage.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard references – helps the garbage collector in long test runs.
        configurable = null;
        configuration = null;
    }

    /**
     * Supplies the arguments for {@link #testSetExcludedProtocols_getter}.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a human‑readable description (used as the test name)</li>
     *   <li>the value for the first {@code setExcludedProtocols} call</li>
     *   <li>the value for an optional second call (or {@code null} if none)</li>
     *   <li>the expected result from {@code getExcludedProtocols()}</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> excludedProtocolsProvider() {
        return Stream.of(// Typical case: non‑empty, comma‑separated list
        Arguments.of("Typical case", "TLSv1,TLSv1.1", null, "TLSv1,TLSv1.1"), // Edge case: empty string
        Arguments.of("Empty string", "", null, ""), // Null handling
        Arguments.of("Null input", null, null, null), // Whitespace preservation
        Arguments.of("Whitespace preservation", "   TLSv1   ", null, "   TLSv1   "), // Overwrite test: second call replaces first
        Arguments.of("Overwrite test", "TLSv1", "TLSv1.2", "TLSv1.2"), // Leading comma
        Arguments.of("Leading comma", ",TLSv1", null, ",TLSv1"), // Trailing comma
        Arguments.of("Trailing comma", "TLSv1,", null, "TLSv1,"), // Consecutive commas
        Arguments.of("Consecutive commas", "TLSv1,,TLSv1.2", null, "TLSv1,,TLSv1.2"), // Spaces around commas
        Arguments.of("Spaces around commas", " TLSv1 , TLSv1.1 ", null, " TLSv1 , TLSv1.1 "), // Embedded newline character
        Arguments.of("Embedded newline", "TLSv1\nTLSv1.2", null, "TLSv1\nTLSv1.2"), // Unicode character
        Arguments.of("Unicode character", "TLS✓", null, "TLS✓"), // Null then value
        Arguments.of("Null then value", null, "TLSv1", "TLSv1"), // Value then null
        Arguments.of("Value then null", "TLSv1", null, null), // Long string
        Arguments.of("Long string", "TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1", null, "TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1,TLSv1"), // Whitespace‑only string
        Arguments.of("Whitespace‑only string", "   ", null, "   "));
    }

    /**
     * Verify that a single protocol listed in {@code excludedProtocols}
     * is removed from the enabled protocol list.
     */
    @Test
    void testSetExcludedProtocols_single() {
        // given: the configurable supports two protocols
        configurable.setSupportedProtocols(new String[] { "TLSv1.1", "TLSv1.2" });
        // when: we exclude one of them and apply the configuration
        configuration.setExcludedProtocols("TLSv1.1");
        configuration.configure(configurable);
        // then: only the non‑excluded protocol remains enabled
        assertTrue(Arrays.equals(new String[] { "TLSv1.2" }, configurable.getEnabledProtocols()), "Expected only TLSv1.2 to be enabled after excluding TLSv1.1");
    }

    /**
     * Verify that exclusion works together with an explicit inclusion list.
     * The exclusion list must win over the inclusion list.
     */
    @Test
    void testSetExcludedProtocols_withIncludedProtocols() {
        // given: three supported protocols
        configurable.setSupportedProtocols(new String[] { "A", "B", "C" });
        // when: we include A and B, then exclude B
        configuration.setIncludedProtocols("A, B");
        configuration.setExcludedProtocols("B");
        configuration.configure(configurable);
        // then: only A should be enabled
        assertTrue(Arrays.equals(new String[] { "A" }, configurable.getEnabledProtocols()), "Expected only protocol A to be enabled after including A,B and excluding B");
    }

    /**
     * Verify that a null or empty exclusion string leaves the protocol list unchanged.
     */
    @Test
    void testSetExcludedProtocols_nullOrEmpty() {
        // given: a set of supported protocols
        String[] supported = new String[] { "X", "Y" };
        configurable.setSupportedProtocols(supported);
        // when: we pass null and then an empty string
        configuration.setExcludedProtocols(null);
        configuration.configure(configurable);
        String[] afterNull = configurable.getEnabledProtocols();
        configuration.setExcludedProtocols("");
        configuration.configure(configurable);
        String[] afterEmpty = configurable.getEnabledProtocols();
        // then: both results must equal the original supported list
        assertTrue(Arrays.equals(supported, afterNull), "Null excludedProtocols should not modify enabled protocols");
        assertTrue(Arrays.equals(supported, afterEmpty), "Empty excludedProtocols should not modify enabled protocols");
    }

    /**
     * Parameterised test that validates the exact value stored by
     * {@link SSLParametersConfiguration#setExcludedProtocols(String)} and
     * returned by {@link SSLParametersConfiguration#getExcludedProtocols()}.
     *
     * <p>The test data mirrors the JSON cases supplied in the task description.
     * Some cases involve a second call to the setter to verify overwrite
     * semantics.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("excludedProtocolsProvider")
    void testSetExcludedProtocols_getter(String description, String firstCall, String secondCall, String expected) {
        // first invocation (may be null)
        configuration.setExcludedProtocols(firstCall);
        // optional second invocation to test overwriting behaviour
        if (secondCall != null) {
            configuration.setExcludedProtocols(secondCall);
        }
        // verify the getter returns exactly what we expect
        if (expected == null) {
            assertNull(configuration.getExcludedProtocols(), "Expected getter to return null for description: " + description);
        } else {
            assertEquals(expected, configuration.getExcludedProtocols(), "Getter returned unexpected value for description: " + description);
        }
    }
}