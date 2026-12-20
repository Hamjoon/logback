package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable mockSocket;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // mockSocket is created automatically by Mockito because of @Mock.
    }

    @Test
    void defaultWantClientAuthIsNull() {
        assertNull(configuration.isWantClientAuth(), "The default value of wantClientAuth should be null");
    }

    @Test
    void setWantClientAuthTrue() {
        configuration.setWantClientAuth(Boolean.TRUE);
        assertTrue(configuration.isWantClientAuth(), "isWantClientAuth() should return true after setting true");
    }

    @Test
    void setWantClientAuthFalse() {
        configuration.setWantClientAuth(Boolean.FALSE);
        assertFalse(configuration.isWantClientAuth(), "isWantClientAuth() should return false after setting false");
    }

    @Test
    void configurePropagatesWantClientAuthWhenSet() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.configure(mockSocket);
        verify(mockSocket, times(1)).setWantClientAuth(Boolean.TRUE);
    }

    @Test
    void configureDoesNotPropagateWantClientAuthWhenNull() {
        // Explicitly set to null to be clear (the default is already null)
        configuration.setWantClientAuth(null);
        configuration.configure(mockSocket);
        verify(mockSocket, never()).setWantClientAuth(anyBoolean());
    }

    @ParameterizedTest(name = "setWantClientAuth({0}) should return {1}")
    @CsvSource({ "true, true", "false, false", "null, null" })
    void setWantClientAuthVariousValues(String input, String expected) {
        // Convert CSV strings to Boolean objects (null stays null)
        Boolean value = "null".equals(input) ? null : Boolean.valueOf(input);
        configuration.setWantClientAuth(value);
        if (expected.equals("null")) {
            assertNull(configuration.isWantClientAuth(), "Expected null after setting null");
        } else {
            assertEquals(Boolean.valueOf(expected), configuration.isWantClientAuth(), "Getter should return the value that was set");
        }
    }

    @Test
    void setWantClientAuthOverride() {
        // First set true, then override with false
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.FALSE);
        assertFalse(configuration.isWantClientAuth(), "The last setter call should override the previous value");
    }

    @Test
    void multipleIdenticalSetterCalls() {
        // Call the setter twice with the same value
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.TRUE);
        assertTrue(configuration.isWantClientAuth(), "Repeated identical setter calls should retain the value");
    }

    @Test
    void nullResetAfterNonNull() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(null);
        assertNull(configuration.isWantClientAuth(), "Explicit null should reset the field after a non‑null value");
    }

    @Test
    void setWantClientAuthWithDistinctBooleanInstance() {
        // Use a freshly created Boolean object (not the cached constant)
        Boolean freshTrue = new Boolean(true);
        configuration.setWantClientAuth(freshTrue);
        assertTrue(configuration.isWantClientAuth(), "Setter should accept any Boolean instance, not only Boolean.TRUE");
    }

    @Test
    void wantClientAuthIndependentFromNeedClientAuth_initial() {
        // Only set needClientAuth; wantClientAuth should stay null
        configuration.setNeedClientAuth(Boolean.TRUE);
        assertNull(configuration.isWantClientAuth(), "Setting needClientAuth must not affect wantClientAuth");
    }

    @Test
    void wantClientAuthIndependentFromNeedClientAuth_afterSettingWant() {
        configuration.setNeedClientAuth(Boolean.FALSE);
        configuration.setWantClientAuth(Boolean.TRUE);
        assertTrue(configuration.isWantClientAuth(), "Setting wantClientAuth after needClientAuth should retain its own value");
    }
}
