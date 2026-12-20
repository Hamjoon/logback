package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_configure_Test {

    @Mock
    SSLConfigurable mockConfigurable;

    SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Provide sensible defaults for the mock so that the configuration
        // logic can operate without NPEs.
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1", "TLSv1.2" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the test does not leave unexpected interactions on the mock.
        verifyNoMoreInteractions(mockConfigurable);
    }

    @Test
    void configureShouldEnableIncludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B", "C" });
        configuration.setIncludedProtocols("A, C");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "A", "C" });
    }

    @Test
    void configureShouldExcludeProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B" });
        configuration.setExcludedProtocols("A");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "B" });
    }

    @Test
    void configureShouldApplyIncludedAndExcludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "A", "B", "C" });
        configuration.setIncludedProtocols("A, B, C");
        configuration.setExcludedProtocols("B");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "A", "C" });
    }

    @Test
    void configureShouldEnableIncludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B", "C" });
        configuration.setIncludedCipherSuites("A, C");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "A", "C" });
    }

    @Test
    void configureShouldExcludeCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B" });
        configuration.setExcludedCipherSuites("A");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "B" });
    }

    @Test
    void configureShouldApplyIncludedAndExcludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "A", "B", "C" });
        configuration.setIncludedCipherSuites("A, B, C");
        configuration.setExcludedCipherSuites("B");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "A", "C" });
    }

    @Test
    void configureShouldApplyClientAuthSettings() {
        configuration.setNeedClientAuth(true);
        configuration.setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
    }

    @Test
    void configureShouldSetHostnameVerification() {
        configuration.setHostnameVerification(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(true);
    }

    @Test
    void configureShouldPassDefaultProtocolsWhenNoInclusionOrExclusion() {
        String[] defaults = { "TLSv1.2" };
        when(mockConfigurable.getDefaultProtocols()).thenReturn(defaults);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(defaults);
    }

    @Test
    void configureShouldPassDefaultCipherSuitesWhenNoInclusionOrExclusion() {
        String[] defaults = { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(defaults);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(defaults);
    }

    @Test
    void configureShouldPassThroughDefaultClientAuthWhenNotExplicitlySet() {
        // No explicit auth flags are set on the configuration.
        // The configuration should not invoke any set* methods for client auth.
        configuration.configure(mockConfigurable);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
    }

    @Test
    void configureShouldSetNeedClientAuthWhenNonNull() {
        // wantClientAuth stays null
        configuration.setNeedClientAuth(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldDoNothingWhenAllAuthFlagsNull() {
        // No explicit auth flags set – only protocols & cipher suites are applied.
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setWantClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldSetWantClientAuthTrueWhenNonNull() {
        configuration.setWantClientAuth(true);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setWantClientAuth(true);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldSetWantClientAuthFalseWhenNonNull() {
        configuration.setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setNeedClientAuth(anyBoolean());
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldLogAndSetHostnameVerificationTrue() {
        // Spy on the configuration to capture the protected addInfo call.
        SSLParametersConfiguration spyConfig = spy(configuration);
        spyConfig.setHostnameVerification(true);
        spyConfig.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(true);
        verify(spyConfig).addInfo("hostnameVerification=true");
    }

    @Test
    void configureShouldLogAndSetHostnameVerificationFalse() {
        SSLParametersConfiguration spyConfig = spy(configuration);
        spyConfig.setHostnameVerification(false);
        spyConfig.configure(mockConfigurable);
        verify(mockConfigurable).setHostnameVerification(false);
        verify(spyConfig).addInfo("hostnameVerification=false");
    }

    @Test
    void configureShouldApplyBothNeedAndWantClientAuth() {
        configuration.setNeedClientAuth(true);
        configuration.setWantClientAuth(false);
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(any());
        verify(mockConfigurable).setEnabledCipherSuites(any());
        verify(mockConfigurable).setNeedClientAuth(true);
        verify(mockConfigurable).setWantClientAuth(false);
        verify(mockConfigurable, never()).setHostnameVerification(anyBoolean());
    }

    @Test
    void configureShouldHandleIncludedAndExcludedProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "SSLv3", "TLSv1.2", "TLSv1.3" });
        when(mockConfigurable.getDefaultProtocols()).thenReturn(new String[] { "TLSv1.2" });
        configuration.setIncludedProtocols("TLSv1.2,TLSv1.3");
        configuration.setExcludedProtocols("SSLv3");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledProtocols(new String[] { "TLSv1.2", "TLSv1.3" });
        verify(mockConfigurable).setEnabledCipherSuites(any());
    }

    @Test
    void configureShouldHandleIncludedAndExcludedCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        when(mockConfigurable.getDefaultCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        configuration.setIncludedCipherSuites("TLS_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        configuration.configure(mockConfigurable);
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        verify(mockConfigurable).setEnabledProtocols(any());
    }

    @Test
    void configureShouldThrowWhenSocketIsNull() {
        assertThrows(NullPointerException.class, () -> configuration.configure(null));
    }

    @Test
    void configureShouldThrowWhenSupportedProtocolsIsNull() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(null);
        // The call to enabledProtocols will receive a null array and cause NPE.
        assertThrows(NullPointerException.class, () -> configuration.configure(mockConfigurable));
    }

    @Test
    void configureShouldThrowWhenSupportedCipherSuitesIsNull() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> configuration.configure(mockConfigurable));
    }

    @Test
    void configureShouldPropagateIllegalArgumentExceptionForUnsupportedProtocol() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2", "TLSv1.3" });
        // not supported
        configuration.setIncludedProtocols("TLSv1.1");
        // Simulate the socket throwing IllegalArgumentException when given the bad list.
        doThrow(new IllegalArgumentException("unsupported protocol")).when(mockConfigurable).setEnabledProtocols(any());
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        // Verify that the call was indeed attempted.
        verify(mockConfigurable).setEnabledProtocols(new String[] { "TLSv1.1" });
    }

    @Test
    void configureShouldPropagateIllegalArgumentExceptionForUnsupportedCipherSuite() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        configuration.setIncludedCipherSuites("TLS_FAKE_CIPHER");
        doThrow(new IllegalArgumentException("unsupported cipher")).when(mockConfigurable).setEnabledCipherSuites(any());
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledCipherSuites(new String[] { "TLS_FAKE_CIPHER" });
    }

    @Test
    void configureShouldThrowWhenExclusionLeavesNoEnabledProtocols() {
        when(mockConfigurable.getSupportedProtocols()).thenReturn(new String[] { "TLSv1.2" });
        // exclude the only one
        configuration.setExcludedProtocols("TLSv1.2");
        // Assume the socket rejects an empty array with IllegalArgumentException.
        doThrow(new IllegalArgumentException("empty protocol list")).when(mockConfigurable).setEnabledProtocols(new String[0]);
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledProtocols(new String[0]);
    }

    @Test
    void configureShouldThrowWhenExclusionLeavesNoEnabledCipherSuites() {
        when(mockConfigurable.getSupportedCipherSuites()).thenReturn(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        configuration.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        doThrow(new IllegalArgumentException("empty cipher list")).when(mockConfigurable).setEnabledCipherSuites(new String[0]);
        assertThrows(IllegalArgumentException.class, () -> configuration.configure(mockConfigurable));
        verify(mockConfigurable).setEnabledCipherSuites(new String[0]);
    }
}
