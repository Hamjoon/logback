package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import javax.net.ssl.SSLParameters;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal implementation of {@link SSLConfigurable} used only for the
     * purpose of these unit tests.  It records the value passed to
     * {@code setWantClientAuth} and returns it via {@code isWantClientAuth}.
     * All other methods are present only to satisfy the interface.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        // default as in the real implementation
        private boolean wantClientAuth = false;

        private boolean hostnameVerification = false;

        // -----------------------------------------------------------------
        // Methods required for the tests
        // -----------------------------------------------------------------
        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

//         @Override
//         public boolean isWantClientAuth() {
//             return this.wantClientAuth;
//         }

        // -----------------------------------------------------------------
        // Remaining SSLConfigurable contract – no‑op implementations
        // -----------------------------------------------------------------
        @Override
        public void setNeedClientAuth(boolean need) {
        }

//         @Override
//         public boolean isNeedClientAuth() {
//             return false;
//         }

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

//         @Override
//         public boolean isHostnameVerification() {
//             return this.hostnameVerification;
//         }

//         @Override
//         public void setKeyStore(String ks) {
//         }

//         @Override
//         public void setKeyStorePassword(String pw) {
//         }

//         @Override
//         public void setKeyManagerPassword(String pw) {
//         }

//         @Override
//         public void setTrustStore(String ts) {
//         }

//         @Override
//         public void setTrustStorePassword(String pw) {
//         }

//         @Override
//         public void setProtocol(String protocol) {
//         }

//         @Override
//         public void setProvider(String provider) {
//         }

//         @Override
//         public void setSecureRandom(String secureRandom) {
//         }

//         @Override
//         public void setCiphers(String[] ciphers) {
//         }

        @Override
        public void setEnabledProtocols(String[] protocols) {
        }

        @Override
        public void setEnabledCipherSuites(String[] cipherSuites) {
        }

//         @Override
//         public void setSSLParameters(SSLParameters sslParameters) {
//         }

//         @Override
//         public SSLParameters getSSLParameters() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        configuration = null;
        configurable = null;
    }

    private static Stream<Arguments> provideSimpleSetWantClientAuth() {
        return Stream.of(Arguments.of(Boolean.TRUE, Boolean.TRUE), Arguments.of(Boolean.FALSE, Boolean.FALSE), Arguments.of(null, null));
    }

    private static Stream<Arguments> provideWantClientAuthStateTransitions() {
        return Stream.of(Arguments.of(Boolean.TRUE, Boolean.FALSE, Boolean.FALSE), Arguments.of(Boolean.FALSE, Boolean.TRUE, Boolean.TRUE), Arguments.of(Boolean.TRUE, null, null), Arguments.of(null, Boolean.FALSE, Boolean.FALSE), Arguments.of(Boolean.TRUE, Boolean.TRUE, Boolean.TRUE));
    }

    private static Stream<Arguments> provideIdentityChecks() {
        return Stream.of(Arguments.of(Boolean.TRUE, Boolean.TRUE), Arguments.of(Boolean.FALSE, Boolean.FALSE));
    }

    @Test
    void shouldEnableWantClientAuthWhenTrue() {
        // given
        configuration.setWantClientAuth(Boolean.TRUE);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isWantClientAuth(), "SSLConfigurable should have wantClientAuth enabled when set to true");
    }

    @Test
    void shouldDisableWantClientAuthWhenFalse() {
        // given
        configuration.setWantClientAuth(Boolean.FALSE);
        // when
        configuration.configure(configurable);
        // then
        assertFalse(configurable.isWantClientAuth(), "SSLConfigurable should have wantClientAuth disabled when set to false");
    }

    @Test
    void shouldLeaveWantClientAuthUnchangedWhenNull() {
        // given
        // Explicitly set null – the configuration should not modify the configurable's state
        configuration.setWantClientAuth(null);
        // when
        configuration.configure(configurable);
        // then
        // MockSSLConfigurable defaults to false; we verify that it remains false
        assertFalse(configurable.isWantClientAuth(), "SSLConfigurable's wantClientAuth should remain false when configuration value is null");
    }

    /**
     * Simple set/get verification for true, false and null values.
     */
    @ParameterizedTest(name = "[{index}] setWantClientAuth({0}) → isWantClientAuth() == {1}")
    @MethodSource("provideSimpleSetWantClientAuth")
    void shouldReturnExpectedWantClientAuthAfterSet(Boolean input, Boolean expected) {
        // when
        configuration.setWantClientAuth(input);
        // then
        assertEquals(expected, configuration.isWantClientAuth(), "isWantClientAuth() should return the value that was set");
    }

    /**
     * State‑transition tests – the last call to {@code setWantClientAuth}
     * should win.
     */
    @ParameterizedTest(name = "[{index}] first={0}, second={1} → final isWantClientAuth() == {2}")
    @MethodSource("provideWantClientAuthStateTransitions")
    void shouldRespectLastSetValueInStateTransition(Boolean firstValue, Boolean secondValue, Boolean expected) {
        // given first value
        configuration.setWantClientAuth(firstValue);
        // when second value overrides the first
        configuration.setWantClientAuth(secondValue);
        // then
        assertEquals(expected, configuration.isWantClientAuth(), "The final value after two set calls should be the second one");
    }

    /**
     * Verify that the stored reference is exactly {@link Boolean#TRUE} or
     * {@link Boolean#FALSE} when those constants are used. This checks object
     * identity rather than mere equality.
     */
    @ParameterizedTest(name = "[{index}] setWantClientAuth({0}) → isWantClientAuth() == same instance")
    @MethodSource("provideIdentityChecks")
    void shouldStoreExactBooleanReference(Boolean input, Boolean expectedReference) {
        // when
        configuration.setWantClientAuth(input);
        // then
        assertSame(expectedReference, configuration.isWantClientAuth(), "The stored Boolean reference should be the same as the constant supplied");
    }
}