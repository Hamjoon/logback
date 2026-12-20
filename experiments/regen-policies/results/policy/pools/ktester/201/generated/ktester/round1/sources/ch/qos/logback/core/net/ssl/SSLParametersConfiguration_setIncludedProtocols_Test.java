package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SSLParametersConfiguration_setIncludedProtocols_Test {

    /**
     * The mock configurable that mimics an {@link SSLConfigurable} implementation.
     */
    private MockSSLConfigurable configurable;

    /**
     * The class under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Minimal mock implementation of {@link SSLConfigurable} used only for the
     * unit‑tests in this class.
     *
     * <p>The real {@code SSLConfigurable} type is an interface; we implement it
     * and provide simple in‑memory storage for the protocol and cipher‑suite
     * properties that the tests exercise.</p>
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols;

        private String[] enabledProtocols;

        private String[] defaultProtocols;

        private String[] supportedCipherSuites;

        private String[] enabledCipherSuites;

        private String[] defaultCipherSuites;

        /* ----------------------------------------------------------------- */
        /*  Protocol handling                                                */
        /* ----------------------------------------------------------------- */
        /**
         * Helper used only by the tests to define what the configurable supports.
         */
        void setSupportedProtocols(String[] protocols) {
            this.supportedProtocols = protocols;
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols;
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return enabledProtocols;
//         }

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols;
        }

//         @Override
//         public void setDefaultProtocols(String[] protocols) {
//             this.defaultProtocols = protocols;
//         }

        /* ----------------------------------------------------------------- */
        /*  Cipher‑suite handling                                            */
        /* ----------------------------------------------------------------- */
        @Override
        public String[] getSupportedCipherSuites() {
            return supportedCipherSuites;
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            this.enabledCipherSuites = suites;
        }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return enabledCipherSuites;
//         }

        @Override
        public String[] getDefaultCipherSuites() {
            return defaultCipherSuites;
        }

//         @Override
//         public void setDefaultCipherSuites(String[] suites) {
//             this.defaultCipherSuites = suites;
//         }

        /* ----------------------------------------------------------------- */
        /*  ContextAware (logging) methods – no‑op for the tests            */
        /* ----------------------------------------------------------------- */
//         @Override
//         public void addError(String msg) {
//             // no‑op for test
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//             // no‑op for test
//         }

//         @Override
//         public void addInfo(String msg) {
//             // no‑op for test
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//             // no‑op for test
//         }

//         @Override
//         public void addWarn(String msg) {
//             // no‑op for test
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//             // no‑op for test
//         }

        /* ----------------------------------------------------------------- */
        /*  Abstract method from SSLConfigurable that the tests do not use  */
        /* ----------------------------------------------------------------- */
        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            // no‑op – not needed for the current test suite
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to guarantee isolation.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        // The configuration object requires a Context; the real framework supplies one.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        configurable = null;
        configuration = null;
    }

    /**
     * Supplies the test data for the basic functionality group.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// null handling – the field should stay null
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // single protocol
        Arguments.of("TLSv1.2", "TLSv1.2"), // comma‑separated list
        Arguments.of("TLSv1.2,TLSv1.3", "TLSv1.2,TLSv1.3"), // leading/trailing spaces and spaces around commas are preserved
        Arguments.of(" TLSv1.2 , TLSv1.3 ", " TLSv1.2 , TLSv1.3 "), // long list – no length restriction
        Arguments.of("TLSv1.2,TLSv1.3,TLSv1.1,TLSv1", "TLSv1.2,TLSv1.3,TLSv1.1,TLSv1"));
    }

    /**
     * Supplies the test data for the edge‑case group.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// trailing comma
        Arguments.of("TLSv1.2,", "TLSv1.2,"), // leading comma
        Arguments.of(",TLSv1.2", ",TLSv1.2"), // consecutive commas (empty element)
        Arguments.of("TLSv1.2,,TLSv1.3", "TLSv1.2,,TLSv1.3"), // string consisting only of spaces
        Arguments.of("   ", "   "), // tabs and other whitespace around names and commas
        Arguments.of("\tTLSv1.2\t,\tTLSv1.3\t", "\tTLSv1.2\t,\tTLSv1.3\t"), // non‑comma delimiter (semicolon) treated as ordinary characters
        Arguments.of("TLSv1.2;TLSv1.3", "TLSv1.2;TLSv1.3"), // newline character inside the string
        Arguments.of("TLSv1.2\nTLSv1.3", "TLSv1.2\nTLSv1.3"), // duplicate entries are not deduplicated
        Arguments.of("TLSv1.2,TLSv1.2", "TLSv1.2,TLSv1.2"), // non‑ASCII characters are allowed
        Arguments.of("TLSv1.2,ÄÖÜ", "TLSv1.2,ÄÖÜ"), // very long repeated pattern (10 000 characters) – we generate it programmatically
        Arguments.of(repeat("TLSv1.2,", 2500), repeat("TLSv1.2,", 2500)));
    }

    /**
     * Returns a readable representation for debugging (null → "null").
     */
    private static String repr(String s) {
        return s == null ? "null" : "'" + s + "'";
    }

    /**
     * Utility to repeat a fragment N times (used for the long‑string test).
     */
    private static String repeat(String fragment, int times) {
        StringBuilder sb = new StringBuilder(fragment.length() * times);
        for (int i = 0; i < times; i++) {
            sb.append(fragment);
        }
        return sb.toString();
    }

    @Test
    void testSetIncludedProtocols() {
        // given: a configurable that supports four protocols
        configurable.setSupportedProtocols(new String[] { "A", "B", "C", "D" });
        // and: a configuration that includes a comma‑separated list with spaces
        configuration.setIncludedProtocols("A,B ,C, D");
        // when: the configuration is applied to the configurable
        configuration.configure(configurable);
        // then: only the listed protocols are enabled, preserving order
        assertTrue(Arrays.equals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledProtocols()));
    }

    @Test
    void testSetIncludedAndExcludedProtocols() {
        // given: a configurable supporting three protocols
        configurable.setSupportedProtocols(new String[] { "A", "B", "C" });
        // and: configuration includes A and B, but excludes B
        configuration.setIncludedProtocols("A, B");
        configuration.setExcludedProtocols("B");
        // when: configuration is applied
        configuration.configure(configurable);
        // then: only A remains enabled
        assertTrue(Arrays.equals(new String[] { "A" }, configurable.getEnabledProtocols()));
    }

    @Test
    void testPassDefaultProtocolsWhenNoIncludeSet() {
        // given: a configurable with a default protocol list
        final String[] defaultProtocols = new String[] { "X" };
        configurable.setDefaultProtocols(defaultProtocols);
        // when: configuration (with no explicit include) is applied
        configuration.configure(configurable);
        // then: the default list is used unchanged
        assertTrue(Arrays.equals(defaultProtocols, configurable.getEnabledProtocols()));
    }

    /**
     * Verifies that the setter stores the supplied value unchanged and that the
     * getter returns exactly the same string (including {@code null}).
     */
    @ParameterizedTest(name = "[{index}] basic: setIncludedProtocols(''{0}'') → getIncludedProtocols() = ''{1}''")
    @MethodSource("basicFunctionalityProvider")
    void testSetIncludedProtocols_BasicFunctionality(String input, String expected) {
        // when: the setter is invoked with the test input
        configuration.setIncludedProtocols(input);
        // then: the getter must return the exact same value (or null)
        assertEquals(expected, configuration.getIncludedProtocols(), () -> "Getter returned unexpected value for input: " + repr(input));
    }

    /**
     * Verifies that odd or malformed strings are stored verbatim.
     */
    @ParameterizedTest(name = "[{index}] edge: setIncludedProtocols(''{0}'') → getIncludedProtocols() = ''{1}''")
    @MethodSource("edgeCaseProvider")
    void testSetIncludedProtocols_EdgeCases(String input, String expected) {
        configuration.setIncludedProtocols(input);
        assertEquals(expected, configuration.getIncludedProtocols(), () -> "Getter returned unexpected value for edge‑case input: " + repr(input));
    }
}