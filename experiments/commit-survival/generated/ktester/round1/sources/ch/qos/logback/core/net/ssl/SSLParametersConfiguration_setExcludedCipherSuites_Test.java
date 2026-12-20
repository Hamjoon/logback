package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setExcludedCipherSuites_Test {

    /**
     * The mock configurable that mimics an SSL socket/engine.
     */
    private MockSSLConfigurable configurable;

    /**
     * The class under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Simple mock that mimics an {@link SSLConfigurable} (e.g. an SSL socket/engine).
     * It stores the supported and enabled cipher suites / protocols without performing
     * any real SSL work.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedCipherSuites = new String[0];

        private String[] enabledCipherSuites = new String[0];

        private String[] supportedProtocols = new String[0];

        private String[] enabledProtocols = new String[0];

        private boolean hostnameVerification = false;

        // extra fields for the client‑auth related methods that SSLConfigurable declares
        private boolean needClientAuth = false;

        private boolean wantClientAuth = false;

        private boolean useClientMode = false;

        void setSupportedCipherSuites(String[] suites) {
            this.supportedCipherSuites = suites != null ? suites.clone() : null;
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites != null ? supportedCipherSuites.clone() : null;
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites != null ? suites.clone() : null;
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return enabledCipherSuites != null ? enabledCipherSuites.clone() : null;
//         }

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

        @Override
        public void setHostnameVerification(boolean verify) {
            this.hostnameVerification = verify;
        }

//         @Override
//         public boolean getHostnameVerification() {
//             return hostnameVerification;
//         }

        // ----- methods required by SSLConfigurable but not needed for the tests -----
        @Override
        public void setNeedClientAuth(boolean need) {
            this.needClientAuth = need;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

//         @Override
//         public void setUseClientMode(boolean mode) {
//             this.useClientMode = mode;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a fresh configuration and a mock configurable.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    private static Stream<Arguments> provideTypicalSetCases() {
        return Stream.of(arguments("Typical non‑empty, comma‑separated list", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Empty string should be stored unchanged", "", ""), arguments("Null argument should be stored as null", null, null), arguments("String with surrounding whitespace preserved", "   TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256   ", "   TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256   "), arguments("Non‑standard delimiter (semicolon) stored verbatim", "TLS_RSA_WITH_AES_128_CBC_SHA;TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA;TLS_RSA_WITH_AES_256_CBC_SHA"));
    }

    private static Stream<Arguments> provideEdgeCaseSetCases() {
        return Stream.of(arguments("String consisting only of three spaces", "   ", "   "), arguments("Leading comma is accepted", ",TLS_RSA_WITH_AES_128_CBC_SHA", ",TLS_RSA_WITH_AES_128_CBC_SHA"), arguments("Trailing comma is accepted", "TLS_RSA_WITH_AES_128_CBC_SHA,", "TLS_RSA_WITH_AES_128_CBC_SHA,"), arguments("Consecutive delimiters create an empty entry", "TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,,TLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Duplicate entries are stored as‑is", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA"), arguments("Newline character is preserved", "TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA\nTLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Tab character is preserved", "TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA\tTLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Spaces around commas are not trimmed", "TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Unicode characters are accepted", "TLS_🚀_WITH_AES_128_GCM_SHA256", "TLS_🚀_WITH_AES_128_GCM_SHA256"), arguments("Long repetitive list is stored unchanged", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA"));
    }

    private static Stream<Arguments> provideOverwriteCases() {
        return Stream.of(arguments("Second non‑empty value overwrites the first", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"), arguments("Identical second value leaves the stored string unchanged", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA"), arguments("Empty string overwrites a previous non‑empty value", "TLS_RSA_WITH_AES_128_CBC_SHA", "", ""), arguments("Null overwrites a previous non‑null value", "TLS_RSA_WITH_AES_128_CBC_SHA", null, null));
    }

    @Test
    void shouldExcludeSingleCipherSuite() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        configuration.setExcludedCipherSuites("A");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "B" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldExcludeMultipleCipherSuitesWithWhitespace() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        configuration.setExcludedCipherSuites(" A , C ");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "B", "D" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldLeaveSupportedCipherSuitesUnchangedWhenExcludedNotPresent() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // C is not supported
        configuration.setExcludedCipherSuites("C");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "A", "B" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldHandleNullExcludedCipherSuitesGracefully() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // null should be treated as “no exclusion”
        configuration.setExcludedCipherSuites(null);
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "A", "B" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldHandleEmptyExcludedCipherSuitesGracefully() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B" });
        // empty string → no exclusion
        configuration.setExcludedCipherSuites("");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "A", "B" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldApplyExclusionAfterInclusion() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C" });
        configuration.setIncludedCipherSuites("A, B, C");
        // B should be removed from the included set
        configuration.setExcludedCipherSuites("B");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "A", "C" }, configurable.getEnabledCipherSuites()));
    }

    @Test
    void shouldPreferInclusionWhenBothInclusionAndExclusionAreSet() {
        // GIVEN
        configurable.setSupportedCipherSuites(new String[] { "A", "B", "C", "D" });
        configuration.setIncludedCipherSuites("A, B");
        // A is both included and excluded → exclusion wins
        configuration.setExcludedCipherSuites("A, C");
        // WHEN
        configuration.configure(configurable);
        // THEN
        assertTrue(Arrays.equals(new String[] { "B" }, configurable.getEnabledCipherSuites()));
    }

    /**
     * Verifies that the setter stores the exact string that is passed in and that the
     * getter returns the same reference (or {@code null}) without any transformation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTypicalSetCases")
    void shouldStoreExactExcludedCipherSuitesValue(String description, String input, String expected) {
        // WHEN
        configuration.setExcludedCipherSuites(input);
        // THEN
        assertEquals(expected, configuration.getExcludedCipherSuites(), "Getter should return the exact value that was set.");
    }

    /**
     * Edge‑case inputs that contain only whitespace, leading/trailing delimiters,
     * consecutive delimiters, duplicate entries, newline/tab characters, mixed spaces,
     * Unicode symbols and very long lists.  The expectation is always that the exact
     * string is returned by the getter.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCaseSetCases")
    void shouldHandleEdgeCaseExcludedCipherSuites(String description, String input, String expected) {
        // WHEN
        configuration.setExcludedCipherSuites(input);
        // THEN
        assertEquals(expected, configuration.getExcludedCipherSuites(), "Edge‑case value should be stored and returned unchanged.");
    }

    /**
     * Verifies that subsequent invocations of {@code setExcludedCipherSuites}
     * overwrite the previously stored value, regardless of whether the new
     * value is identical, empty or {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideOverwriteCases")
    void shouldOverwritePreviousExcludedCipherSuites(String description, String first, String second, String expected) {
        // GIVEN – first value
        configuration.setExcludedCipherSuites(first);
        // WHEN – second value overwrites the first
        configuration.setExcludedCipherSuites(second);
        // THEN – getter reflects the most recent value
        assertEquals(expected, configuration.getExcludedCipherSuites(), "The second invocation should replace the first value.");
    }
}