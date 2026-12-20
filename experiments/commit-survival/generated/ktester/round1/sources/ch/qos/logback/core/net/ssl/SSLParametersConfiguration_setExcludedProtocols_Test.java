package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setExcludedProtocols_Test {

    private MockSSLConfigurable configurable;

    private SSLParametersConfiguration configuration;

    /**
     * Minimal stub that mimics the behaviour required by the tests.
     * It implements {@link SSLConfigurable} only with the methods that
     * {@link SSLParametersConfiguration#configure(SSLConfigurable)} invokes.
     */
//     static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols = new String[0];

        private String[] enabledProtocols = new String[0];

        /**
         * Sets the protocols that the underlying SSL implementation reports as supported.
         */
        void setSupportedProtocols(String[] protocols) {
            this.supportedProtocols = protocols != null ? protocols.clone() : new String[0];
            // By default, enabled protocols start as the full supported set.
            this.enabledProtocols = this.supportedProtocols.clone();
        }

        /**
         * Returns the protocols currently enabled on the mock.
         */
        String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        /**
         * Returns the protocols that the mock reports as supported.
         */
        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols.clone();
        }

        /**
         * Allows the configuration to replace the enabled protocols.
         */
        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : new String[0];
        }

        /**
         * SSLConfigurable also requires a hostname‑verification flag.
         * For the purposes of these tests the flag is irrelevant, so we simply
         * store it without any further behaviour.
         */
        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            // No‑op – the tests never query this flag.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock configurable and configuration for every test.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly required but keeps the test
        // class tidy and mirrors a typical teardown pattern.
        configurable = null;
        configuration = null;
    }

    /**
     * Supplies a stream of arguments: <protocols to set, expected value returned by getter,
     * description>.  The description is used only as a comment in the test method for
     * readability.
     */
    private static Stream<Arguments> excludedProtocolsProvider() {
        // Very long string (10 000 characters) – "TLSv1," repeated.
        StringBuilder longBuilder = new StringBuilder(10000);
        while (longBuilder.length() < 10000) {
            longBuilder.append("TLSv1,");
        }
        // Trim to exactly 10 000 characters in case we overshoot.
        String veryLongString = longBuilder.substring(0, 10000);
        return Stream.of(// Typical usage
        Arguments.of("TLSv1,TLSv1.1", "TLSv1,TLSv1.1", "Typical usage – a comma‑separated list of protocols should be stored unchanged."), // Empty string
        Arguments.of("", "", "An empty string should be accepted and stored as‑is, representing no excluded protocols."), // Null (clears the field)
        Arguments.of(null, null, "Passing null should clear the configuration; the field must be set to null without throwing."), // Whitespace preservation
        Arguments.of("   TLSv1.2   ", "   TLSv1.2   ", "Whitespace surrounding the protocol list is not trimmed by the setter; the exact string is stored."), // Long list
        Arguments.of("TLSv1,TLSv1.1,TLSv1.2,TLSv1.3", "TLSv1,TLSv1.1,TLSv1.2,TLSv1.3", "A long comma‑separated list should be stored correctly, ensuring no truncation."), // Single protocol without commas
        Arguments.of("TLSv1.2", "TLSv1.2", "Single protocol without commas should be stored unchanged."), // Duplicate entries are kept
        Arguments.of("TLSv1,TLSv1,TLSv1.1", "TLSv1,TLSv1,TLSv1.1", "Duplicate protocol entries are not de‑duplicated; the exact string is kept."), // Leading comma
        Arguments.of(",TLSv1,TLSv1.1", ",TLSv1,TLSv1.1", "A leading comma is preserved; the setter does not trim or validate the format."), // Trailing comma
        Arguments.of("TLSv1,TLSv1.1,", "TLSv1,TLSv1.1,", "A trailing comma is stored as‑is, confirming no post‑processing."), // Whitespace after commas
        Arguments.of("TLSv1, TLSv1.1, TLSv1.2", "TLSv1, TLSv1.1, TLSv1.2", "Whitespace after commas is retained; the setter does not trim internal spaces."), // Newline characters
        Arguments.of("TLSv1\nTLSv1.1", "TLSv1\nTLSv1.1", "Newline characters inside the string are preserved, demonstrating no character filtering."), // String containing only whitespace
        Arguments.of("   ", "   ", "String containing only whitespace (no visible characters) is stored unchanged, distinct from an empty string."), // Only commas
        Arguments.of(",,,", ",,,", "A string composed solely of commas is accepted and stored verbatim."), // Very long input (10 000 characters)
        Arguments.of(veryLongString, veryLongString, "Very long input (10 000 characters) should be stored without truncation or performance‑related failure."), // Overwrite previous value
        Arguments.of("TLSv1,TLSv1.1", "TLSv1,TLSv1.1", "First set – later we will overwrite and verify that the later value wins."), Arguments.of("TLSv1.2", "TLSv1.2", "Subsequent calls to setExcludedProtocols overwrite the previous value; the later value is the one returned."));
    }

    @Test
    void shouldExcludeSingleProtocol() throws Exception {
        // given
        configurable.setSupportedProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        configuration.setExcludedProtocols("TLSv1.2");
        // when
        configuration.configure(configurable);
        // then
        assertArrayEquals(new String[] { "TLSv1.3" }, configurable.getEnabledProtocols(), "The excluded protocol should be removed from the enabled list");
    }

    @Test
    void shouldExcludeMultipleProtocolsWithWhitespace() throws Exception {
        // given
        configurable.setSupportedProtocols(new String[] { "A", "B", "C", "D" });
        configuration.setExcludedProtocols(" A ,  C ");
        // when
        configuration.configure(configurable);
        // then
        assertArrayEquals(new String[] { "B", "D" }, configurable.getEnabledProtocols(), "Both listed protocols should be excluded, regardless of surrounding whitespace");
    }

    @Test
    void shouldLeaveEnabledProtocolsUnchangedWhenExcludedIsNullOrEmpty() throws Exception {
        // given
        String[] supported = new String[] { "X", "Y" };
        configurable.setSupportedProtocols(supported);
        // when – null
        configuration.setExcludedProtocols(null);
        configuration.configure(configurable);
        assertArrayEquals(supported, configurable.getEnabledProtocols(), "Null excluded list must not alter the enabled protocols");
        // when – empty string
        configuration.setExcludedProtocols("");
        configuration.configure(configurable);
        assertArrayEquals(supported, configurable.getEnabledProtocols(), "Empty excluded list must not alter the enabled protocols");
    }

    @Test
    void shouldPreferIncludedOverExcludedWhenBothAreSet() throws Exception {
        // given
        configurable.setSupportedProtocols(new String[] { "A", "B", "C" });
        configuration.setIncludedProtocols("A, B");
        configuration.setExcludedProtocols("B");
        // when
        configuration.configure(configurable);
        // then
        assertArrayEquals(new String[] { "A" }, configurable.getEnabledProtocols(), "When both included and excluded are defined, exclusion must be applied after inclusion");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("excludedProtocolsProvider")
    void setExcludedProtocols_shouldStoreExactString(String input, String expected, String description) {
        // when
        configuration.setExcludedProtocols(input);
        // then
        assertEquals(expected, configuration.getExcludedProtocols(), "The getter must return exactly what the setter received.");
    }

    /**
     * Specific test that demonstrates overwriting behaviour: we first set a value,
     * then set another one and finally assert that the second value is the one
     * returned.
     */
    @Test
    void setExcludedProtocols_overwritesPreviousValue() {
        // given
        configuration.setExcludedProtocols("TLSv1,TLSv1.1");
        // when – overwrite
        configuration.setExcludedProtocols("TLSv1.2");
        // then
        assertEquals("TLSv1.2", configuration.getExcludedProtocols(), "A later call to setExcludedProtocols must replace the earlier value.");
    }
}