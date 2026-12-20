package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal stub implementation of {@link SSLConfigurable} used only for the
     * purpose of these unit tests.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        /**
         * The flag recorded by the mock – defaults to {@code false}.
         */
        private boolean wantClientAuth = false;

        @Override
        public void setWantClientAuth(boolean wantClientAuth) {
            // The real implementation changes the value when a call is made.
            this.wantClientAuth = wantClientAuth;
        }

        /**
         * Returns the value set via {@link #setWantClientAuth(boolean)}.
         */
        public boolean isWantClientAuth() {
            return wantClientAuth;
        }

        // -----------------------------------------------------------------
        // The remaining methods are part of the SSLConfigurable contract.
        // They are not needed for the tests, so they are implemented as
        // no‑ops.
        // -----------------------------------------------------------------
        @Override
        public void setNeedClientAuth(boolean needClientAuth) {
        }

//         @Override
//         public void setEnableSessionTickets(boolean enable) {
//         }

//         @Override
//         public void setSslProtocol(String protocol) {
//         }

//         @Override
//         public void setKeyStore(String keyStore) {
//         }

//         @Override
//         public void setKeyStorePassword(String password) {
//         }

//         @Override
//         public void setTrustStore(String trustStore) {
//         }

//         @Override
//         public void setTrustStorePassword(String password) {
//         }

//         @Override
//         public void setVerifyHostname(boolean verify) {
//         }

//         @Override
//         public void setCiphers(String[] ciphers) {
//         }

        @Override
        public void setEnabledProtocols(String[] protocols) {
        }

        @Override
        public void setHostnameVerification(boolean verify) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh configuration and mock configurable for every test
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    /**
     * Provides the three basic single‑value scenarios.
     */
    private static Stream<Arguments> singleSetProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, Boolean.TRUE), Arguments.of(Boolean.FALSE, Boolean.FALSE), Arguments.of(null, null));
    }

    /**
     * Supplies the scenarios described in the JSON test specification.
     */
    private static Stream<Arguments> multipleCallsProvider() {
        return Stream.of(// true then false → false
        Arguments.of(Arrays.asList(Boolean.TRUE, Boolean.FALSE), Boolean.FALSE), // false then true → true
        Arguments.of(Arrays.asList(Boolean.FALSE, Boolean.TRUE), Boolean.TRUE), // true then null → null (cleared)
        Arguments.of(Arrays.asList(Boolean.TRUE, null), null), // null then true → true
        Arguments.of(Arrays.asList(null, Boolean.TRUE), Boolean.TRUE), // Boolean.valueOf("true") → true
        Arguments.of(Collections.singletonList(Boolean.valueOf("true")), Boolean.TRUE), // new Boolean(false) → false
        Arguments.of(Collections.singletonList(new Boolean(false)), Boolean.FALSE));
    }

    @Test
    void whenWantClientAuthIsTrue_thenConfigurableReceivesTrue() {
        // given
        configuration.setWantClientAuth(true);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isWantClientAuth(), "Configurable should have wantClientAuth set to true after configuration");
    }

    @Test
    void whenWantClientAuthIsNull_thenConfigurableKeepsDefault() {
        // given
        // explicit null
        configuration.setWantClientAuth(null);
        // when
        configuration.configure(configurable);
        // then
        // The mock configurable defaults to false for wantClientAuth.
        // If the configuration does not touch the setting, it should remain false.
        assertFalse(configurable.isWantClientAuth(), "Configurable should retain its default false value when wantClientAuth is null");
    }

    /**
     * Verify that before any setter call the getter returns {@code null}.
     */
    @Test
    void setWantClientAuth_default_returnsNull() {
        assertNull(configuration.isWantClientAuth(), "Default value of wantClientAuth should be null before any setter call");
    }

    /**
     * Parameterized test for single assignments of true, false and null.
     */
    @ParameterizedTest(name = "setWantClientAuth({0}) → isWantClientAuth() == {1}")
    @MethodSource("singleSetProvider")
    void setWantClientAuth_singleAssignment(Boolean input, Boolean expected) {
        // when
        configuration.setWantClientAuth(input);
        // then
        assertEquals(expected, configuration.isWantClientAuth(), () -> "After setting wantClientAuth to " + input + " the getter should return " + expected);
    }

    /**
     * Parameterized test for multiple sequential calls – the last non‑null value wins.
     */
    @ParameterizedTest(name = "setWantClientAuth sequence {0} → final isWantClientAuth() == {1}")
    @MethodSource("multipleCallsProvider")
    void setWantClientAuth_multipleCalls(List<Boolean> inputs, Boolean expected) {
        // when: apply each value in order
        for (Boolean v : inputs) {
            configuration.setWantClientAuth(v);
        }
        // then
        assertEquals(expected, configuration.isWantClientAuth(), () -> "After applying sequence " + inputs + " the final getter value should be " + expected);
    }
}