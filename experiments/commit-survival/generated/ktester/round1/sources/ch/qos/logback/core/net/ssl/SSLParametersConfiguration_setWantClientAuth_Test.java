package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setWantClientAuth_Test {

    /**
     * The configuration instance under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * A simple {@link SSLConfigurable} implementation used to capture the applied settings.
     */
    private MockSSLConfigurable configurable;

    /**
     * Minimal mock implementation of {@link SSLConfigurable} used only for the
     * purpose of these unit tests.
     */
//     private static class MockSSLConfigurable implements SSLConfigurable {

        private boolean wantClientAuth;

        private boolean needClientAuth;

        private boolean hostnameVerification;

        // required by the interface
        private String[] enabledCipherSuites;

        @Override
        public void setWantClientAuth(boolean wantClientAuth) {
            this.wantClientAuth = wantClientAuth;
        }

        @Override
        public void setNeedClientAuth(boolean needClientAuth) {
            this.needClientAuth = needClientAuth;
        }

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

        @Override
        public void setEnabledCipherSuites(String[] enabledCipherSuites) {
            this.enabledCipherSuites = enabledCipherSuites;
        }

        // The interface does not declare getters for the three flags, so we do
        // not annotate them with @Override.
        public boolean isWantClientAuth() {
            return wantClientAuth;
        }

        public boolean isNeedClientAuth() {
            return needClientAuth;
        }

        public boolean isHostnameVerification() {
            return hostnameVerification;
        }
        // Additional methods that might exist on the real interface are omitted.
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
        // Ensure a known default state before each test.
        configurable.setWantClientAuth(false);
        configurable.setNeedClientAuth(false);
        configurable.setHostnameVerification(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        configuration = null;
        configurable = null;
    }

    /**
     * Supplies the three test scenarios defined in the JSON specification:
     * <ul>
     *   <li>set true → getter returns true</li>
     *   <li>set false → getter returns false</li>
     *   <li>set null → getter returns null</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> wantClientAuthProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, Boolean.TRUE, "Setting wantClientAuth to true should be returned by the getter."), Arguments.of(Boolean.FALSE, Boolean.FALSE, "Setting wantClientAuth to false should be returned by the getter."), Arguments.of(null, null, "Setting wantClientAuth to null should be returned by the getter."));
    }

    @Test
    void whenWantClientAuthIsTrue_thenConfigurableReceivesTrue() {
        // given
        configuration.setWantClientAuth(Boolean.TRUE);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isWantClientAuth(), "Configurable should have wantClientAuth == true after configuration");
    }

    @Test
    void whenWantClientAuthIsFalse_thenConfigurableReceivesFalse() {
        // given
        configuration.setWantClientAuth(Boolean.FALSE);
        // when
        configuration.configure(configurable);
        // then
        assertFalse(configurable.isWantClientAuth(), "Configurable should have wantClientAuth == false after configuration");
    }

    @Test
    void whenWantClientAuthIsNull_thenConfigurableIsUnchanged() {
        // given – configurable starts with false
        configurable.setWantClientAuth(false);
        configuration.setWantClientAuth(null);
        // when
        configuration.configure(configurable);
        // then – the flag must remain unchanged (false)
        assertFalse(configurable.isWantClientAuth(), "Configurable's wantClientAuth flag should remain unchanged when configuration value is null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("wantClientAuthProvider")
    void setWantClientAuth_thenIsWantClientAuthReflectsValue(Boolean input, Boolean expected, String description) {
        // given
        configuration.setWantClientAuth(input);
        // when
        Boolean actual = configuration.isWantClientAuth();
        // then
        assertEquals(expected, actual, "Getter should return the same value that was set by setWantClientAuth.");
    }
}