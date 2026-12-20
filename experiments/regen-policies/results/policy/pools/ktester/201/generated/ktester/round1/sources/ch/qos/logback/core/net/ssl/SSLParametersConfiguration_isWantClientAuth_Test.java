package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_isWantClientAuth_Test {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable mockSocket;

    /**
     * Flag indicating whether client authentication is desired.
     */
    private Boolean wantClientAuth;

    /**
     * Flag indicating whether client authentication is required.
     */
    private Boolean needClientAuth;

    /**
     * Protocols explicitly enabled by the user. May be {@code null}.
     */
    private String[] enabledProtocols;

    /**
     * The default set of protocols.  In the original Logback source this
     * is populated from the JVM defaults, but for the purpose of the
     * tests we treat it as optional – a {@code null} value must not cause
     * an NPE.
     */
    private String[] defaultProtocols;

    /**
     * Context used by Logback components (not used directly in the tests).
     */
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Ensure that the defaultProtocols field inside the real
        // SSLParametersConfiguration instance is never {@code null}.
        // This prevents a NullPointerException when the class's
        // enabledProtocols() method is invoked.
//         configuration.setDefaultProtocols(new String[0]);
    }

    /**
     * Set the Logback context (required by the original API).
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Get the current value of {@code wantClientAuth}.
     */
    public Boolean isWantClientAuth() {
        return wantClientAuth;
    }

    /**
     * Set the value of {@code wantClientAuth}.
     */
    public void setWantClientAuth(Boolean wantClientAuth) {
        this.wantClientAuth = wantClientAuth;
    }

    /**
     * Get the current value of {@code needClientAuth}.
     */
    public Boolean isNeedClientAuth() {
        return needClientAuth;
    }

    /**
     * Set the value of {@code needClientAuth}.
     */
    public void setNeedClientAuth(Boolean needClientAuth) {
        this.needClientAuth = needClientAuth;
    }

    /**
     * Set the list of protocols explicitly enabled by the user.
     */
    public void setEnabledProtocols(String[] enabledProtocols) {
        this.enabledProtocols = (enabledProtocols != null) ? enabledProtocols.clone() : null;
    }

    /**
     * Set the list of default protocols (may be {@code null}).
     */
    public void setDefaultProtocols(String[] defaultProtocols) {
        this.defaultProtocols = (defaultProtocols != null) ? defaultProtocols.clone() : null;
    }

    /**
     * Returns the protocols that should be applied to the socket.
     *
     * <p>If the user supplied an explicit list via {@link #setEnabledProtocols},
     * that list is used.  Otherwise the method falls back to the default
     * protocols.  When both are {@code null} an empty array is returned,
     * which prevents a {@code NullPointerException} in the caller.
     */
    public String[] enabledProtocols() {
        if (enabledProtocols != null) {
            return enabledProtocols.clone();
        }
        if (defaultProtocols != null) {
            return defaultProtocols.clone();
        }
        return new String[0];
    }

    /**
     * Apply the stored configuration to the supplied {@link SSLConfigurable}
     * instance.
     *
     * <p>Each configuration property is checked for {@code null} before the
     * corresponding setter on the socket is invoked.  Protocols are only
     * set when a non‑empty array is available.
     *
     * @param socket the target SSL configurable object
     */
    public void configure(SSLConfigurable socket) {
        if (needClientAuth != null) {
            socket.setNeedClientAuth(needClientAuth);
        }
        if (wantClientAuth != null) {
            socket.setWantClientAuth(wantClientAuth);
        }
        String[] protocols = enabledProtocols();
        if (protocols.length > 0) {
            socket.setEnabledProtocols(protocols);
        }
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
        Boolean value = "null".equals(input) ? null : Boolean.valueOf(input);
        configuration.setWantClientAuth(value);
        if ("null".equals(expected)) {
            assertNull(configuration.isWantClientAuth(), "Expected null after setting null");
        } else {
            assertEquals(Boolean.valueOf(expected), configuration.isWantClientAuth(), "Getter should return the value that was set");
        }
    }

    @Test
    void setWantClientAuthOverride() {
        configuration.setWantClientAuth(Boolean.TRUE);
        configuration.setWantClientAuth(Boolean.FALSE);
        assertFalse(configuration.isWantClientAuth(), "The last setter call should override the previous value");
    }

    @Test
    void multipleIdenticalSetterCalls() {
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
        Boolean freshTrue = new Boolean(true);
        configuration.setWantClientAuth(freshTrue);
        assertTrue(configuration.isWantClientAuth(), "Setter should accept any Boolean instance, not only Boolean.TRUE");
    }

    @Test
    void wantClientAuthIndependentFromNeedClientAuth_initial() {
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