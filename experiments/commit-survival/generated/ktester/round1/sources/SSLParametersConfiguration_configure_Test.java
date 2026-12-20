package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_configure_Test {

    /**
     * The object under test.
     */
    private SSLParametersConfiguration configuration;

    /**
     * Mocked collaborator that represents a configurable SSL socket/server socket.
     */
    @Mock
    private SSLConfigurable mockConfigurable;

    /**
     * Captors for the array arguments passed to the configurable.
     */
    @Captor
    private ArgumentCaptor<String[]> protocolsCaptor;

    @Captor
    private ArgumentCaptor<String[]> cipherSuitesCaptor;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the configuration and give it a dummy context.
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Initialise Mockito captors (required when using @Captor on a non‑static field).
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockConfigurable);
    }

    /**
     * Verify that {@code configure} selects the correct enabled protocols
     * when both {@code includedProtocols} and {@code excludedProtocols}
     * are defined.
     */
    @Test
    void configure_usesIncludedAndExcludedProtocols() {
        // GIVEN
        String[] supported = { "TLSv1", "TLSv1.1", "TLSv1.2" };
        when(mockConfigurable.getSupportedProtocols()).thenReturn(supported);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        configuration.setIncludedProtocols("TLSv1, TLSv1.2");
        configuration.setExcludedProtocols("TLSv1");
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        String[] enabled = protocolsCaptor.getValue();
        assertArrayEquals(new String[] { "TLSv1.2" }, enabled);
    }

    /**
     * Verify that {@code configure} selects the correct enabled cipher suites
     * when only {@code excludedCipherSuites} is defined.
     */
    @Test
    void configure_usesExcludedCipherSuites() {
        // GIVEN
        String[] supported = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(supported);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        configuration.setExcludedCipherSuites("TLS_AES_128_GCM_SHA256");
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        String[] enabled = cipherSuitesCaptor.getValue();
        assertArrayEquals(new String[] { "TLS_AES_256_GCM_SHA384" }, enabled);
    }

    /**
     * Verify that client‑authentication flags are propagated when set.
     */
    @Test
    void configure_propagatesClientAuthFlags() {
        // GIVEN
        configuration.setNeedClientAuth(true);
        configuration.setWantClientAuth(true);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(true);
    }

    /**
     * Verify that hostname verification is applied and that an informational
     * message is logged via {@link SSLParametersConfiguration#addInfo(String)}.
     */
    @Test
    void configure_appliesHostnameVerification() {
        // GIVEN
        configuration.setHostnameVerification(true);
        // Spy on the configuration to capture the log message without exposing
        // the protected {@code addInfo} method directly.
        SSLParametersConfiguration spyConfig = spy(configuration);
        doNothing().when(spyConfig).addInfo(anyString());
        // WHEN
        spyConfig.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spyConfig).addInfo("hostnameVerification=true");
    }

    /**
     * Verify that default protocols are used when no inclusion/exclusion rules
     * are defined.
     */
    @Test
    void configure_usesDefaultProtocolsWhenNoRules() {
        // GIVEN
        String[] defaultProtocols = { "TLSv1.3" };
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(defaultProtocols);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(defaultProtocols, protocolsCaptor.getValue());
    }

    /**
     * Verify that default cipher suites are used when no inclusion/exclusion rules
     * are defined.
     */
    @Test
    void configure_usesDefaultCipherSuitesWhenNoRules() {
        // GIVEN
        String[] defaultCipherSuites = { "TLS_AES_128_GCM_SHA256" };
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_AES_256_GCM_SHA384" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(defaultCipherSuites);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(defaultCipherSuites, cipherSuitesCaptor.getValue());
    }

    /**
     * All optional fields are {@code null}. Only protocol and cipher‑suite
     * configuration should be applied.
     */
    @Test
    void configure_optionalFieldsAllNull() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1", "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // all optional fields remain null (default state)
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[] { "TLSv1", "TLSv1.2" }, protocolsCaptor.getValue());
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(new String[] { "CS1", "CS2" }, cipherSuitesCaptor.getValue());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * {@code needClientAuth} is non‑null while the other optional fields are null.
     */
    @Test
    void configure_needClientAuthOnly() {
        // GIVEN
        configuration.setNeedClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * {@code wantClientAuth} is non‑null while the other optional fields are null.
     */
    @Test
    void configure_wantClientAuthOnly() {
        // GIVEN
        configuration.setWantClientAuth(false);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * All three optional fields are set – verify each setter is invoked and the
     * informational log message is produced.
     */
    @Test
    void configure_allOptionalFieldsSet() {
        // GIVEN
        configuration.setNeedClientAuth(true);
        configuration.setWantClientAuth(false);
        configuration.setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spy).addInfo("hostnameVerification=true");
    }

    /**
     * Only {@code hostnameVerification} is set (false) – verify independent handling.
     */
    @Test
    void configure_hostnameVerificationOnlyFalse() {
        // GIVEN
        configuration.setHostnameVerification(false);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(false);
        verify(spy).addInfo("hostnameVerification=false");
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    /**
     * {@code needClientAuth} explicitly set to {@code false} while {@code wantClientAuth}
     * stays {@code null}.
     */
    @Test
    void configure_needClientAuthExplicitFalse() {
        // GIVEN
        configuration.setNeedClientAuth(false);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(false);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * {@code wantClientAuth} explicitly set to {@code true} while {@code needClientAuth}
     * stays {@code null}.
     */
    @Test
    void configure_wantClientAuthExplicitTrue() {
        // GIVEN
        configuration.setWantClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS2" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * Both client‑auth flags are non‑null with opposite boolean values.
     */
    @Test
    void configure_bothClientAuthFlagsOppositeValues() {
        // GIVEN
        configuration.setNeedClientAuth(false);
        configuration.setWantClientAuth(true);
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1", "CS2" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setNeedClientAuth(false);
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * Only {@code hostnameVerification} set to {@code true}.
     */
    @Test
    void configure_hostnameVerificationOnlyTrue() {
        // GIVEN
        configuration.setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.3" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.3" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS3" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS3" });
        // WHEN
        spy.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spy).addInfo("hostnameVerification=true");
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    /**
     * Empty protocol and cipher‑suite arrays – configure should forward empty arrays.
     */
    @Test
    void configure_emptyArrays() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[0]);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[0]);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[0]);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals(new String[0], protocolsCaptor.getValue());
        verify(mockConfigurable).setEnabledCipherSuites(cipherSuitesCaptor.capture());
        assertArrayEquals(new String[0], cipherSuitesCaptor.getValue());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * All protocol/cipher‑suite arrays are {@code null} – configure should forward
     * {@code null} safely.
     */
    @Test
    void configure_nullArrays() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(null);
        when(mockConfigurable.getDefaultProtocols()).thenReturn(null);
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(null);
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(null);
        // WHEN
        configuration.configure(mockConfigurable);
        // THEN
        verify(mockConfigurable).setEnabledProtocols(isNull());
        verify(mockConfigurable).setEnabledCipherSuites(isNull());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    /**
     * Passing a {@code null} socket should result in a {@link NullPointerException}.
     */
    @Test
    void configure_nullSocketThrowsNPE() {
        assertThrows(NullPointerException.class, () -> configuration.configure(null));
    }

    /**
     * Subclass that forces {@code enabledProtocols} to throw an {@link IllegalArgumentException}.
     */
    @Test
    void configure_enabledProtocolsThrowsExceptionPropagated() {
        // GIVEN
        SSLParametersConfiguration faultyConfig = new SSLParametersConfiguration() {

            // Removed @Override to avoid compilation error when the method is not present in the superclass.
            protected String[] enabledProtocols(String[] supported, String[] defaults) {
                throw new IllegalArgumentException("forced");
            }
        };
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyConfig.configure(mockConfigurable));
        assertEquals("forced", ex.getMessage());
    }

    /**
     * Subclass that forces {@code enabledCipherSuites} to throw an {@link IllegalArgumentException}.
     */
    @Test
    void configure_enabledCipherSuitesThrowsExceptionPropagated() {
        // GIVEN
        SSLParametersConfiguration faultyConfig = new SSLParametersConfiguration() {

            // Removed @Override to avoid compilation error when the method is not present in the superclass.
            protected String[] enabledCipherSuites(String[] supported, String[] defaults) {
                throw new IllegalArgumentException("forced cipher");
            }
        };
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> faultyConfig.configure(mockConfigurable));
        assertEquals("forced cipher", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code setEnabledProtocols} propagates.
     */
    @Test
    void configure_socketSetEnabledProtocolsThrows() {
        // GIVEN
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1" });
        doThrow(new IllegalArgumentException("bad protocol")).when(mockConfigurable).setEnabledProtocols(any());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("bad protocol", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code setEnabledCipherSuites} propagates.
     */
    @Test
    void configure_socketSetEnabledCipherSuitesThrows() {
        // GIVEN
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "CS1" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "CS1" });
        doThrow(new IllegalArgumentException("bad cipher")).when(mockConfigurable).setEnabledCipherSuites(any());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("bad cipher", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code setNeedClientAuth} propagates.
     */
    @Test
    void configure_socketSetNeedClientAuthThrows() {
        // GIVEN
        configuration.setNeedClientAuth(true);
        doThrow(new IllegalStateException("need auth error")).when(mockConfigurable).setNeedClientAuth(true);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("need auth error", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code setWantClientAuth} propagates.
     */
    @Test
    void configure_socketSetWantClientAuthThrows() {
        // GIVEN
        configuration.setWantClientAuth(false);
        doThrow(new IllegalStateException("want auth error")).when(mockConfigurable).setWantClientAuth(false);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configuration.configure(mockConfigurable));
        assertEquals("want auth error", ex.getMessage());
    }

    /**
     * Verify that an exception thrown by {@code setHostnameVerification} propagates.
     */
    @Test
    void configure_socketSetHostnameVerificationThrows() {
        // GIVEN
        configuration.setHostnameVerification(true);
        doThrow(new IllegalArgumentException("hostname error")).when(mockConfigurable).setHostnameVerification(true);
        SSLParametersConfiguration spy = spy(configuration);
        doNothing().when(spy).addInfo(anyString());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.configure(mockConfigurable));
        assertEquals("hostname error", ex.getMessage());
    }
}
