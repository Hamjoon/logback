package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    private MockSSLConfigurable configurable;

    /**
     * Minimal in‑line mock that implements {@link SSLConfigurable}.  It records the
     * value passed to {@code setWantClientAuth(boolean)} so that the tests can
     * verify that {@link SSLParametersConfiguration#configure(SSLConfigurable)}
     * correctly delegates the flag.
     */
    private static class MockSSLConfigurable implements SSLConfigurable {

        /**
         * Stores the value received via {@code setWantClientAuth(boolean)}.
         */
        private Boolean wantClientAuth = null;

        /* --------------------------------------------------------------------- */
        /* Methods required by the SSLConfigurable interface (matching the current */
        /* Logback version).                                                    */
        /* --------------------------------------------------------------------- */
        @Override
        public void setNeedClientAuth(boolean need) {
            // Not needed for the current tests
        }

        @Override
        public void setWantClientAuth(boolean want) {
            this.wantClientAuth = want;
        }

        @Override
        public void setHostnameVerification(boolean verify) {
            // Not needed for the current tests
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            // Legacy method – no‑op
        }

        @Override
        public void setEnabledCipherSuites(String[] cipherSuites) {
            // Legacy method – no‑op
        }

//         @Override
//         public boolean isWantClientAuth() {
//             // The interface expects a primitive boolean, but the tests only query
//             // the mock via {@link #isWantClientAuth()} which we expose below.
//             return Boolean.TRUE.equals(wantClientAuth);
//         }

//         @Override
//         public boolean isNeedClientAuth() {
//             return false;
//         }

//         @Override
//         public boolean isHostnameVerification() {
//             return false;
//         }

//         @Override
//         public String[] getEnabledProtocols() {
//             return new String[0];
//         }

//         @Override
//         public String[] getEnabledCipherSuites() {
//             return new String[0];
//         }

        /* --------------------------------------------------------------------- */
        /* Helper methods that are *not* part of the interface – they are used   */
        /* only by the test setup to avoid NPEs.                                 */
        /* --------------------------------------------------------------------- */
        // The following methods are present in some Logback versions but are not
        // required by the current SSLConfigurable interface.  They are kept
        // without @Override so that the code compiles regardless of the exact
        // interface definition.
        public void setSupportedProtocols(String[] protocols) {
            // No‑op – just satisfies the test setup
        }

        public void setSupportedCipherSuites(String[] cipherSuites) {
            // No‑op
        }

        public void setDefaultProtocols(String[] protocols) {
            // No‑op
        }

        public void setDefaultCipherSuites(String[] cipherSuites) {
            // No‑op
        }

        // Optional methods that may exist in some versions of the interface.
        // They are provided as regular methods to keep the compiler happy.
        public String[] getSupportedProtocols() {
            return new String[0];
        }

        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        public String[] getDefaultProtocols() {
            return new String[0];
        }

        public String[] getDefaultCipherSuites() {
            return new String[0];
        }

        /**
         * Exposes the value stored by {@link #setWantClientAuth(boolean)} as a
         * {@link Boolean}.  This method is used only by the unit‑tests.
         */
//         public Boolean isWantClientAuth() {
//             return wantClientAuth;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        configurable = new MockSSLConfigurable();
        // Provide minimal data so that configure() does not hit NPEs
        configurable.setSupportedProtocols(new String[0]);
        configurable.setSupportedCipherSuites(new String[0]);
        configurable.setDefaultProtocols(new String[0]);
        configurable.setDefaultCipherSuites(new String[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        configuration = null;
        configurable = null;
    }

    @Test
    void shouldReturnTrueWhenWantClientAuthIsSetToTrue() {
        configuration.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "isWantClientAuth() should return true after setting it to true");
    }

    @Test
    void shouldReturnFalseWhenWantClientAuthIsSetToFalse() {
        configuration.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isWantClientAuth(), "isWantClientAuth() should return false after setting it to false");
    }

    @Test
    void shouldReturnNullWhenWantClientAuthIsNotSet() {
        assertNull(configuration.isWantClientAuth(), "isWantClientAuth() should return null when it has not been set");
    }

    @Test
    void configureShouldDelegateWantClientAuthWhenNotNull() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.configure(configurable);
        assertTrue(configurable.isWantClientAuth(), "configure() should invoke socket.setWantClientAuth(true) when wantClientAuth is true");
    }

    @Test
    void configureShouldNotDelegateWantClientAuthWhenNull() {
        // Do NOT set wantClientAuth – it stays null
        configuration.configure(configurable);
        // The mock implementation defaults to false; we verify that it was not changed to true
        assertFalse(configurable.isWantClientAuth(), "configure() must not call socket.setWantClientAuth when wantClientAuth is null");
    }

    /**
     * Group: Default value when not set
     */
    @Test
    void shouldReturnNullWhenWantClientAuthIsNeverSet() {
        assertNull(configuration.isWantClientAuth(), "Calling isWantClientAuth() without ever setting wantClientAuth should return null");
    }

    /**
     * Group: Explicitly set to true
     */
    @Test
    void shouldReturnTrueAfterSettingWantClientAuthTrue() {
        configuration.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "After invoking setWantClientAuth(true), isWantClientAuth() must return Boolean.TRUE");
    }

    /**
     * Group: Explicitly set to false
     */
    @Test
    void shouldReturnFalseAfterSettingWantClientAuthFalse() {
        configuration.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isWantClientAuth(), "After invoking setWantClientAuth(false), isWantClientAuth() must return Boolean.FALSE");
    }

    /**
     * Group: Explicitly set to null (reset)
     */
    @Test
    void shouldReturnNullAfterResettingWantClientAuthWithNull() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(null);
        assertNull(configuration.isWantClientAuth(), "Calling setWantClientAuth(null) should reset the field to null");
    }

    /**
     * Group: Idempotent true set
     */
    @Test
    void shouldRemainTrueWhenSetWantClientAuthTrueTwice() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "Calling setWantClientAuth(true) twice should leave the value unchanged (true)");
    }

    /**
     * Group: Idempotent false set
     */
    @Test
    void shouldRemainFalseWhenSetWantClientAuthFalseTwice() {
        configuration.setWantClientAuth(Boolean.FALSE);
        configuration.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isWantClientAuth(), "Calling setWantClientAuth(false) twice should leave the value unchanged (false)");
    }

    /**
     * Group: Set true then false
     */
    @Test
    void shouldReturnFalseWhenWantClientAuthIsSetTrueThenFalse() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, configuration.isWantClientAuth(), "The last assignment (false) must win after true → false sequence");
    }

    /**
     * Group: Set false then true
     */
    @Test
    void shouldReturnTrueWhenWantClientAuthIsSetFalseThenTrue() {
        configuration.setWantClientAuth(Boolean.FALSE);
        configuration.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "The last assignment (true) must win after false → true sequence");
    }

    /**
     * Group: Set true then null (reset)
     */
    @Test
    void shouldReturnNullWhenWantClientAuthIsSetTrueThenNull() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(null);
        assertNull(configuration.isWantClientAuth(), "Setting true then resetting with null must result in a null state");
    }

    /**
     * Group: Unrelated setter does not affect wantClientAuth
     */
    @Test
    void unrelatedSettersShouldNotChangeWantClientAuth() {
        configuration.setHostnameVerification(true);
        configuration.setNeedClientAuth(Boolean.TRUE);
        // No call to setWantClientAuth – it should stay null
        assertNull(configuration.isWantClientAuth(), "Invoking other setters must not affect the wantClientAuth field");
    }

    /**
     * Group: Consistent value across multiple reads
     */
    @Test
    void shouldReturnConsistentTrueValueOnRepeatedCalls() {
        configuration.setWantClientAuth(Boolean.TRUE);
        // Call the getter several times to ensure consistency
        for (int i = 0; i < 5; i++) {
            assertEquals(Boolean.TRUE, configuration.isWantClientAuth(), "Repeated calls to isWantClientAuth() must consistently return Boolean.TRUE");
        }
    }
}