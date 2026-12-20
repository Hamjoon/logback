package ch.qos.logback.core.net.ssl;

import java.util.Arrays;
import ch.qos.logback.core.ContextBase;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setExcludedProtocols_Test {

    private MockSSLConfigurable configurable;

    private SSLParametersConfiguration configuration;

    /**
     * Simple mock that records the supported and enabled protocols.
     * It implements the {@link SSLConfigurable} interface but only the
     * methods required for the tests are given meaningful behaviour.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols;

        private String[] enabledProtocols;

        private boolean hostnameVerification;

        // ----- SSLConfigurable contract (only the methods used in the tests are implemented) -----
//         @Override
//         public void setSupportedProtocols(String[] protocols) {
//             this.supportedProtocols = protocols;
//         }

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

        // The interface also declares a hostname‑verification related method.
        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

        // The remaining methods of the interface are not needed for these tests,
        // so they are left with default (no‑op) implementations.
//         @Override
//         public void setIncludedProtocols(String protocols) {
//             /* no‑op */
//         }

//         @Override
//         public String getIncludedProtocols() {
//             return null;
//         }

//         @Override
//         public void setExcludedProtocols(String protocols) {
//             /* no‑op */
//         }

//         @Override
//         public String getExcludedProtocols() {
//             return null;
//         }

//         @Override
//         public boolean isHostnameVerificationEnabled() {
//             return hostnameVerification;
//         }

        // ----- Additional abstract methods required by SSLConfigurable -----
        // They are not used by the current test suite, therefore they are implemented as no‑ops.
        @Override
        public void setWantClientAuth(boolean wantClientAuth) {
            /* no‑op */
        }

        @Override
        public void setNeedClientAuth(boolean needClientAuth) {
            /* no‑op */
        }

//         @Override
//         public void setUseClientMode(boolean clientMode) {
//             /* no‑op */
//         }

//         @Override
//         public void setEnabledCipherSuites(String cipherSuites) {
//             /* no‑op */
//         }

        @Override
        public void setEnabledCipherSuites(String[] cipherSuites) {
            /* no‑op */
        }

//         @Override
//         public void setEnabledProtocols(String protocols) {
//             /* no‑op */
//         }

//         @Override
//         public void setKeyStore(String keyStore) {
//             /* no‑op */
//         }

//         @Override
//         public void setKeyStorePassword(String keyStorePassword) {
//             /* no‑op */
//         }

//         @Override
//         public void setKeyStoreType(String keyStoreType) {
//             /* no‑op */
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//             /* no‑op */
//         }

//         @Override
//         public void setTrustStorePassword(String trustStorePassword) {
//             /* no‑op */
//         }

//         @Override
//         public void setTrustStoreType(String trustStoreType) {
//             /* no‑op */
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock configurable and configuration for each test.
        configurable = new MockSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        // The configuration needs a Context (as required by ContextAwareBase).
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern tidy.
        configurable = null;
        configuration = null;
    }

    /**
     * Provides a stream of arguments for {@link #setExcludedProtocols_shouldStoreValue(String[], String, String)}.
     * Each argument consists of:
     * <ul>
     *   <li>an array of input strings that will be passed to {@code setExcludedProtocols}
     *       sequentially (to support the overwrite scenario),</li>
     *   <li>the expected value returned by {@code getExcludedProtocols},</li>
     *   <li>a description used as the test name.</li>
     * </ul>
     */
    static Stream<Arguments> provideSetExcludedProtocolsCases() {
        return Stream.of(Arguments.of(new String[] { "TLSv1,TLSv1.1" }, "TLSv1,TLSv1.1", "Typical case: set a comma‑separated list of protocols and verify that the same value is stored and returned by getExcludedProtocols()."), Arguments.of(new String[] { "" }, "", "Edge case: set an empty string. The field should contain the empty string and getExcludedProtocols() must return it unchanged."), Arguments.of(new String[] { null }, null, "Null handling: passing null should store null in the field; getExcludedProtocols() should return null without throwing an exception."), Arguments.of(new String[] { " TLSv1.2 , TLSv1.3 " }, " TLSv1.2 , TLSv1.3 ", "Whitespace preservation: the method must not trim or modify the input; the exact string (including surrounding spaces) should be stored and returned."), Arguments.of(new String[] { "TLSv1.2" }, "TLSv1.2", "Single protocol: verify that a solitary protocol name (no commas) is stored unchanged."), Arguments.of(new String[] { ",TLSv1.2,TLSv1.3," }, ",TLSv1.2,TLSv1.3,", "Leading and trailing commas: ensure the method preserves leading/trailing delimiter characters."), Arguments.of(new String[] { "TLSv1.2,,TLSv1.3" }, "TLSv1.2,,TLSv1.3", "Consecutive delimiters: the method must keep empty tokens created by back‑to‑back commas."), Arguments.of(new String[] { "TLSv1.2,TLSv1.2" }, "TLSv1.2,TLSv1.2", "Duplicate entries: verify that duplicates are not collapsed or altered."), Arguments.of(new String[] { "TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3" }, "TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3,TLSv1.2,TLSv1.3", "Longer list (10 entries): test that the method can handle a moderately long comma‑separated string without truncation."), Arguments.of(new String[] { "TLSv1.2\nTLSv1.3" }, "TLSv1.2\nTLSv1.3", "Embedded newline character: the method should store the string exactly as supplied, including line breaks."), Arguments.of(new String[] { "TLSv1.2\tTLSv1.3" }, "TLSv1.2\tTLSv1.3", "Embedded tab character: verify that tab characters are preserved."), Arguments.of(new String[] { "TLSv1.2-测试" }, "TLSv1.2-测试", "Unicode characters: ensure that non‑ASCII characters are stored unchanged."), Arguments.of(new String[] { ",,," }, ",,,", "String consisting solely of delimiters: confirm that a sequence of only commas is retained verbatim."), // Overwrite scenario – two successive calls, the last one wins.
        Arguments.of(new String[] { "TLSv1", "TLSv1.2,TLSv1.3" }, "TLSv1.2,TLSv1.3", "Overwrite scenario: after an initial call with a value, a second call replaces it; the final stored value must reflect the last invocation."));
    }

    @Test
    void shouldExcludeSingleProtocol() {
        // given
        configurable.setSupportedProtocols(new String[] { "TLSv1", "TLSv1.2" });
        configuration.setExcludedProtocols("TLSv1");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "TLSv1.2" }, configurable.getEnabledProtocols()));
    }

    @Test
    void shouldExcludeProtocolWhenBothIncludedAndExcludedAreSet() {
        // given
        configurable.setSupportedProtocols(new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" });
        configuration.setIncludedProtocols("TLSv1, TLSv1.2");
        configuration.setExcludedProtocols("TLSv1");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(new String[] { "TLSv1.2" }, configurable.getEnabledProtocols()));
    }

    @Test
    void shouldLeaveAllProtocolsWhenExcludedIsEmpty() {
        // given
        String[] supported = new String[] { "TLSv1", "TLSv1.2" };
        configurable.setSupportedProtocols(supported);
        configuration.setExcludedProtocols("");
        // when
        configuration.configure(configurable);
        // then
        assertTrue(Arrays.equals(supported, configurable.getEnabledProtocols()));
    }

    @Test
    void shouldHandleNullExcludedProtocolsGracefully() {
        // given
        String[] supported = new String[] { "TLSv1", "TLSv1.2" };
        configurable.setSupportedProtocols(supported);
        // null is allowed by the setter signature
        configuration.setExcludedProtocols(null);
        // when
        configuration.configure(configurable);
        // then
        // Null should be treated as “no exclusion”, therefore all supported protocols are enabled.
        assertTrue(Arrays.equals(supported, configurable.getEnabledProtocols()));
    }

    /**
     * Verifies that {@link SSLParametersConfiguration#setExcludedProtocols(String)} stores the
     * supplied value verbatim and that {@link SSLParametersConfiguration#getExcludedProtocols()}
     * returns exactly the same string (including {@code null}, whitespace, delimiters, etc.).
     *
     * @param inputs       one or more values passed sequentially to {@code setExcludedProtocols}
     * @param expected     the string expected to be returned by {@code getExcludedProtocols}
     * @param description  a human‑readable description of the test case
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetExcludedProtocolsCases")
    void setExcludedProtocols_shouldStoreValue(String[] inputs, String expected, String description) {
        // Apply each input in order – this supports the overwrite scenario.
        for (String value : inputs) {
            configuration.setExcludedProtocols(value);
        }
        // Retrieve the stored value.
        String actual = configuration.getExcludedProtocols();
        // Verify that the getter returns exactly what we expect.
        assertEquals(expected, actual, description);
    }
}