package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLParametersConfiguration_configure_1_SBDTest {

    @Test
    public void testConfigure() {
        // Mock the SSLConfigurable that will receive the configuration
        SSLConfigurable socket = mock(SSLConfigurable.class);

        // Stub the supported / default protocol and cipher suite information
        when(socket.getSupportedProtocols()).thenReturn(new String[]{"TLSv1.2", "TLSv1.3", "SSLv3"});
        when(socket.getDefaultProtocols()).thenReturn(new String[]{"TLSv1.2", "TLSv1.3"});
        when(socket.getSupportedCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        });
        when(socket.getDefaultCipherSuites()).thenReturn(new String[]{
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        });

        // Create the configuration object and set the desired options.
        // The configuration class extends ContextAwareBase; a real Context is not required for this test.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The current Logback API expects arrays for protocols and cipher suites,
        // and a boolean for hostname verification.
        config.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
        config.setEnabledCipherSuites(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        config.setNeedClientAuth(Boolean.TRUE);
        config.setWantClientAuth(Boolean.FALSE);
        config.setHostnameVerification(true); // true = strict verification

        // Execute the method under test
        config.configure(socket);

        // Verify that the socket received the expected protocol list
        verify(socket).setEnabledProtocols(argThat(arr ->
                arr != null &&
                arr.length == 2 &&
                "TLSv1.2".equals(arr[0]) &&
                "TLSv1.3".equals(arr[1])
        ));

        // Verify that the socket received the expected cipher suite list
        verify(socket).setEnabledCipherSuites(argThat(arr ->
                arr != null &&
                arr.length == 1 &&
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256".equals(arr[0])
        ));

        // Verify client‑authentication flags
        verify(socket).setNeedClientAuth(true);
        verify(socket).setWantClientAuth(false);

        // Verify hostname verification setting (strict = true)
        verify(socket).setHostnameVerification(true);
    }
}
