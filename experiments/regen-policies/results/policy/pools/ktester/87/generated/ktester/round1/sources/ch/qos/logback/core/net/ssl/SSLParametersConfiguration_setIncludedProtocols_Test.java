package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setIncludedProtocols_Test {

    private static MockSSLConfigurable configurable;

    private static SSLParametersConfiguration configuration;

    private String[] supportedProtocols;

    private String[] defaultProtocols;

    private String[] enabledProtocols;

    /**
     * Simple mock implementation of {@link SSLConfigurable}.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols;

        private String[] defaultProtocols;

        private String[] enabledProtocols;

        // not used in these tests
        private boolean hostnameVerification;

        void setSupportedProtocols(String[] protocols) {
            this.supportedProtocols = protocols;
        }

        void setDefaultProtocols(String[] protocols) {
            this.defaultProtocols = protocols;
        }

        void reset() {
            this.supportedProtocols = null;
            this.defaultProtocols = null;
            this.enabledProtocols = null;
            this.hostnameVerification = false;
        }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols;
        }

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols;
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
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise shared objects once for the whole test class.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Context and a clean configuration state.
        configuration.setContext(new ContextBase());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mutable state on the mock configurable so that tests are independent.
        configurable.reset();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release references (optional, helps GC in large test suites).
        configurable = null;
        configuration = null;
    }

    /**
     * Supplies arguments for {@link #testSetIncludedProtocolsSingleCall(String, String)}.
     * Each pair consists of the input string (may be {@code null}) and the expected
     * result from {@code getIncludedProtocols()}.
     */
    static Stream<Arguments> singleCallProvider() {
        return Stream.of(Arguments.of(null, null), Arguments.of("", ""), Arguments.of("TLSv1.2", "TLSv1.2"), Arguments.of("TLSv1,TLSv1.1,TLSv1.2", "TLSv1,TLSv1.1,TLSv1.2"), Arguments.of("  TLSv1.3  ", "  TLSv1.3  "), Arguments.of(",TLSv1.2,", ",TLSv1.2,"), Arguments.of("TLSv1.2,TLSv1.2", "TLSv1.2,TLSv1.2"), Arguments.of("TLSv1.2 , TLSv1.3", "TLSv1.2 , TLSv1.3"), Arguments.of("TLSv1.2\nTLSv1.3", "TLSv1.2\nTLSv1.3"), Arguments.of("TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3", "TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3"), Arguments.of("   ", "   "));
    }

    /**
     * Reset all mutable state – used after each test.
     */
    public void reset() {
        this.supportedProtocols = null;
        this.defaultProtocols = null;
        this.enabledProtocols = null;
    }

    /**
     * Set the protocols that this mock pretends to support.
     */
    public void setSupportedProtocols(String[] protocols) {
        this.supportedProtocols = protocols;
    }

    /**
     * Set the default protocols that should be used when no inclusion list is supplied.
     */
    public void setDefaultProtocols(String[] protocols) {
        this.defaultProtocols = protocols;
    }

//     @Test
//     void testSetIncludedProtocols() {
//         // given: a configurable that supports four protocols
//         configurable.setSupportedProtocols(new String[] { "A", "B", "C", "D" });
//         // when: we configure the inclusion list with spaces and commas
//         configuration.setIncludedProtocols("A,B ,C, D");
//         configuration.configure(configurable);
//         // then: only the listed protocols are enabled, preserving order
//         assertArrayEquals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledProtocols(), "Enabled protocols should match the included list");
//     }

//     @Test
//     void testSetIncludedAndExcludedProtocols() {
//         // given: a configurable that supports three protocols
//         configurable.setSupportedProtocols(new String[] { "A", "B", "C" });
//         // when: we include A and B, then exclude B
//         configuration.setIncludedProtocols("A, B");
//         configuration.setExcludedProtocols("B");
//         configuration.configure(configurable);
//         // then: only A remains enabled
//         assertArrayEquals(new String[] { "A" }, configurable.getEnabledProtocols(), "Excluded protocol should be removed from the included set");
//     }

//     @Test
//     void testPassDefaultProtocolsWhenNoInclusionSpecified() {
//         // given: a default protocol array and no explicit inclusion
//         final String[] defaultProtocols = new String[] { "X", "Y" };
//         configurable.setDefaultProtocols(defaultProtocols);
//         // when: we configure without calling setIncludedProtocols
//         configuration.configure(configurable);
//         // then: the default protocols are used
//         assertArrayEquals(defaultProtocols, configurable.getEnabledProtocols(), "Default protocols should be applied when no inclusion is set");
//     }

    /**
     * Parameterized test for all single‑call cases where the supplied string
     * should be stored verbatim.
     */
    @ParameterizedTest(name = "{index}: setIncludedProtocols({0}) → expected getter = {1}")
    @MethodSource("singleCallProvider")
    void testSetIncludedProtocolsSingleCall(String input, String expected) {
        configuration.setIncludedProtocols(input);
        assertEquals(expected, configuration.getIncludedProtocols(), "Getter should return the exact value stored by setIncludedProtocols");
    }

    /**
     * Verify that a second call overwrites the previously stored value.
     */
//     @Test
//     void testOverwriteWithDifferentValue() {
//         configuration.setIncludedProtocols("TLSv1.2");
//         configuration.setIncludedProtocols("TLSv1.3");
//         assertEquals("TLSv1.3", configuration.getIncludedProtocols(), "Second call should overwrite the first value");
//     }

    /**
     * Verify that calling the setter with {@code null} after a non‑null value resets the stored field to {@code null}.
     */
//     @Test
//     void testOverwriteWithNullResetsField() {
//         configuration.setIncludedProtocols("TLSv1.2");
//         configuration.setIncludedProtocols(null);
//         assertNull(configuration.getIncludedProtocols(), "Setting null after a non‑null value should reset the field to null");
//     }

    /**
     * Verify that calling the setter with an empty string after a non‑null value overwrites it with the empty string.
     */
//     @Test
//     void testOverwriteWithEmptyString() {
//         configuration.setIncludedProtocols("TLSv1.2");
//         configuration.setIncludedProtocols("");
//         assertEquals("", configuration.getIncludedProtocols(), "Setting empty string after a non‑null value should overwrite it");
//     }

    /**
     * Verify that setting the same value twice leaves the stored string unchanged.
     */
//     @Test
//     void testSetSameValueTwice() {
//         configuration.setIncludedProtocols("TLSv1.2");
//         configuration.setIncludedProtocols("TLSv1.2");
//         assertEquals("TLSv1.2", configuration.getIncludedProtocols(), "Setting the same value twice should keep the original string");
//     }

//     @Override
//     public String[] getSupportedProtocols() {
//         return supportedProtocols;
//     }

//     @Override
//     public String[] getDefaultProtocols() {
//         return defaultProtocols;
//     }

//     @Override
//     public void setEnabledProtocols(String[] protocols) {
//         this.enabledProtocols = protocols;
//     }

//     @Override
//     public String[] getEnabledProtocols() {
//         return enabledProtocols;
//     }
}