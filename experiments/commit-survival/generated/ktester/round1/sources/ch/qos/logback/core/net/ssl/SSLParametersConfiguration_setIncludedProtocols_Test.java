package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setIncludedProtocols_Test {

    /**
     * The object under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * A mock implementation of {@link SSLConfigurable} used to capture the result.
     */
    private MockSSLConfigurable configurable;

    /**
     * Very small mock implementation of {@link SSLConfigurable} used only for the
     * purposes of these unit tests. It records the values that are set by the
     * configuration and makes them available for assertions.
     */
    private static class MockSSLConfigurable implements SSLConfigurable {

        private String[] supportedProtocols;

        private String[] defaultProtocols;

        private String[] enabledProtocols;

        private boolean hostnameVerification;

        /* ---------- protocol related methods ---------- */
//         @Override
//         public void setSupportedProtocols(String[] protocols) {
//             this.supportedProtocols = protocols != null ? protocols.clone() : null;
//         }

        @Override
        public String[] getSupportedProtocols() {
            return supportedProtocols != null ? supportedProtocols.clone() : null;
        }

//         @Override
//         public void setDefaultProtocols(String[] protocols) {
//             this.defaultProtocols = protocols != null ? protocols.clone() : null;
//         }

        @Override
        public String[] getDefaultProtocols() {
            return defaultProtocols != null ? defaultProtocols.clone() : null;
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            this.enabledProtocols = protocols != null ? protocols.clone() : null;
        }

//         @Override
//         public String[] getEnabledProtocols() {
//             return enabledProtocols != null ? enabledProtocols.clone() : null;
//         }

        /* ---------- cipher‑suite related methods (not required for these tests) ---------- */
        // The interface no longer declares these methods in the current Logback version,
        // but we keep them for completeness without the @Override annotation.
        public void setEnabledCipherSuites(String[] cipherSuites) {
            // no‑op for this test
        }

        public String[] getEnabledCipherSuites() {
            return null;
        }

        public void setSupportedCipherSuites(String[] cipherSuites) {
            // no‑op for this test
        }

        public String[] getSupportedCipherSuites() {
            return null;
        }

        public void setDefaultCipherSuites(String[] cipherSuites) {
            // no‑op for this test
        }

        public String[] getDefaultCipherSuites() {
            return null;
        }

        /* ---------- client‑auth related methods (required by the interface) ---------- */
        private boolean wantClientAuth;

        private boolean needClientAuth;

        private boolean useCipherSuitesOrder;

        @Override
        public void setWantClientAuth(boolean wantClientAuth) {
            this.wantClientAuth = wantClientAuth;
        }

//         @Override
//         public boolean getWantClientAuth() {
//             return wantClientAuth;
//         }

        @Override
        public void setNeedClientAuth(boolean needClientAuth) {
            this.needClientAuth = needClientAuth;
        }

//         @Override
//         public boolean getNeedClientAuth() {
//             return needClientAuth;
//         }

//         @Override
//         public void setUseCipherSuitesOrder(boolean useCipherSuitesOrder) {
//             this.useCipherSuitesOrder = useCipherSuitesOrder;
//         }

//         @Override
//         public boolean getUseCipherSuitesOrder() {
//             return useCipherSuitesOrder;
//         }

        /* ---------- hostname verification ---------- */
        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

//         @Override
//         public boolean getHostnameVerification() {
//             return hostnameVerification;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to guarantee isolation.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        configuration = null;
        configurable = null;
    }

    /**
     * Supplies all test cases extracted from the JSON specification.
     *
     * Each {@code Arguments} consists of:
     *   - a {@code List<String>} representing successive calls to {@code setIncludedProtocols}
     *   - the expected string returned by {@code getIncludedProtocols} (or {@code null})
     *   - a human‑readable description.
     */
    private static Stream<Arguments> provideSetIncludedProtocolsCases() {
        List<Arguments> args = new ArrayList<>();
        // 1. null input → stored null
        args.add(Arguments.of(Collections.singletonList((String) null), null, "Verify that passing null stores a null value in the includedProtocols field."));
        // 2. empty string → stored empty
        args.add(Arguments.of(List.of(""), "", "Verify that an empty string is stored unchanged."));
        // 3. single protocol
        args.add(Arguments.of(List.of("TLSv1.2"), "TLSv1.2", "Store a single valid protocol name and ensure it is retrieved unchanged."));
        // 4. comma‑separated list
        args.add(Arguments.of(List.of("TLSv1,TLSv1.1,TLSv1.2"), "TLSv1,TLSv1.1,TLSv1.2", "Store a comma‑separated list of protocols and verify the exact string is kept."));
        // 5. leading/trailing/internal spaces – no trimming
        args.add(Arguments.of(List.of(" TLSv1.2 , TLSv1.3 "), " TLSv1.2 , TLSv1.3 ", "Store a string containing leading/trailing spaces and internal spaces; the method should not trim or modify it."));
        // 6. two calls – second overwrites first
        args.add(Arguments.of(List.of("TLSv1.2", "TLSv1.3"), "TLSv1.3", "Call setIncludedProtocols twice; the second call should overwrite the previous value."));
        // 7. whitespace‑only string
        args.add(Arguments.of(List.of(" "), " ", "Store a whitespace‑only string unchanged."));
        // 8. single comma character
        args.add(Arguments.of(List.of(","), ",", "Store a single comma character without modification."));
        // 9. double comma (empty element) unchanged
        args.add(Arguments.of(List.of("TLSv1.2,,TLSv1.3"), "TLSv1.2,,TLSv1.3", "Store a string containing a double comma (empty element) unchanged."));
        // 10. duplicate protocol names unchanged
        args.add(Arguments.of(List.of("TLSv1.2,TLSv1.2"), "TLSv1.2,TLSv1.2", "Store a comma‑separated list with duplicate protocol names unchanged."));
        // 11. string with tab and newline characters
        args.add(Arguments.of(List.of("\tTLSv1.2\n"), "\tTLSv1.2\n", "Store a string that includes tab and newline characters without trimming."));
        // 12. list of three protocols separated by commas and spaces
        args.add(Arguments.of(List.of("TLSv1.2, TLSv1.3, TLSv1.4"), "TLSv1.2, TLSv1.3, TLSv1.4", "Store a list of three protocols separated by commas and spaces unchanged."));
        // 13. trailing comma and space
        args.add(Arguments.of(List.of("TLSv1.2, TLSv1.3, "), "TLSv1.2, TLSv1.3, ", "Store a string that ends with a trailing comma and space unchanged."));
        // 14. literal string \"null\" (not a null reference)
        args.add(Arguments.of(List.of("null"), "null", "Store the literal string \"null\" (not a null reference) unchanged."));
        // 15. overwrite previous value with null → final null
        args.add(Arguments.of(List.of("TLSv1.2", null), null, "Overwrite a previously set value with null; the final stored value should be null."));
        // 16. same value twice – idempotent
        args.add(Arguments.of(List.of("TLSv1.2", "TLSv1.2"), "TLSv1.2", "Setting the same value twice leaves the stored value unchanged (idempotent)."));
        // 17. very large comma‑separated string (~1000 entries)
        StringBuilder largeBuilder = new StringBuilder();
        int repetitions = 1000;
        for (int i = 0; i < repetitions; i++) {
            if (i > 0) {
                largeBuilder.append(',');
            }
            largeBuilder.append("TLSv1.2");
        }
        String largeString = largeBuilder.toString();
        args.add(Arguments.of(List.of(largeString), largeString, "Set a very large comma‑separated string (≈1000 entries) and verify it is stored unchanged."));
        return args.stream();
    }

    @Test
    void shouldEnableOnlySupportedIncludedProtocols() {
        // GIVEN: the configurable supports four protocols.
        configurable.setSupportedProtocols(new String[] { "A", "B", "C", "D" });
        // AND: the configuration requests a subset (with irregular spacing).
        configuration.setIncludedProtocols("A,B ,C, D");
        // WHEN: the configuration is applied.
        configuration.configure(configurable);
        // THEN: only the requested protocols are enabled, preserving order.
        assertArrayEquals(new String[] { "A", "B", "C", "D" }, configurable.getEnabledProtocols(), "Enabled protocols should match the included list");
    }

    @Test
    void shouldIgnoreUnsupportedIncludedProtocols() {
        // GIVEN: the configurable supports only two protocols.
        configurable.setSupportedProtocols(new String[] { "A", "B" });
        // AND: the configuration asks for a protocol that is not supported.
        configuration.setIncludedProtocols("A, X, B");
        // WHEN: the configuration is applied.
        configuration.configure(configurable);
        // THEN: the unsupported protocol ("X") is silently ignored.
        assertArrayEquals(new String[] { "A", "B" }, configurable.getEnabledProtocols(), "Only supported protocols should be enabled");
    }

    @Test
    void shouldFallBackToDefaultWhenNoIncludedProtocolsSpecified() {
        // GIVEN: no included protocols are set on the configuration.
        // AND: the configurable has a default protocol list.
        final String[] defaultProtocols = new String[] { "DEFAULT" };
        configurable.setDefaultProtocols(defaultProtocols);
        configurable.setSupportedProtocols(new String[] { "DEFAULT", "OTHER" });
        // WHEN: the configuration is applied without calling setIncludedProtocols.
        configuration.configure(configurable);
        // THEN: the default protocol list is used.
        assertArrayEquals(defaultProtocols, configurable.getEnabledProtocols(), "When no included protocols are specified, defaults should be used");
    }

    /**
     * Parameterized test that verifies the value stored by {@code setIncludedProtocols}
     * matches the expected result for a wide range of inputs, including {@code null},
     * empty strings, whitespace, duplicate entries, and very large inputs.
     *
     * @param calls    a list of values to pass to {@code setIncludedProtocols} in order
     * @param expected the expected value returned by {@code getIncludedProtocols}
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideSetIncludedProtocolsCases")
    void setIncludedProtocols_shouldStoreValueExactlyAsGiven(List<String> calls, String expected, String description) {
        // Apply each call in sequence, mimicking the JSON “multiple calls” cases.
        for (String value : calls) {
            configuration.setIncludedProtocols(value);
        }
        // Verify the stored value matches expectation.
        if (expected == null) {
            assertNull(configuration.getIncludedProtocols(), "Expected stored value to be null for case: " + description);
        } else {
            assertEquals(expected, configuration.getIncludedProtocols(), "Stored value mismatch for case: " + description);
        }
    }
}