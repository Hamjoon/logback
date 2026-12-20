package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * Unit test for {@link SSLParametersConfiguration#configure(SSLConfigurable)}.
 */
public class SSLParametersConfiguration_configure_1_SBTest {

    @Test
    public void testConfigure() {
        // -----------------------------------------------------------------
        // Arrange – create a configuration instance and set all configurable
        // fields to known values.
        // -----------------------------------------------------------------
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        config.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
        config.setEnabledCipherSuites(new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"});
        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);
        // In the current Logback API hostname verification is a boolean flag.
        config.setHostnameVerification(true);

        // -----------------------------------------------------------------
        // Arrange – mock an SSLConfigurable that reports supported/default
        // protocols and cipher suites.
        // -----------------------------------------------------------------
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);
        when(socket.getSupportedProtocols())
                .thenReturn(new String[]{"TLSv1.1", "TLSv1.2", "TLSv1.3"});
        when(socket.getDefaultProtocols())
                .thenReturn(new String[]{"TLSv1.2"});
        when(socket.getSupportedCipherSuites())
                .thenReturn(new String[]{
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_RSA_WITH_AES_128_CBC_SHA"
                });
        when(socket.getDefaultCipherSuites())
                .thenReturn(new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"});

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        config.configure(socket);

        // -----------------------------------------------------------------
        // Assert – verify that the socket received the expected configuration.
        // -----------------------------------------------------------------
        // enabled protocols
        verify(socket).setEnabledProtocols(argThat(
                (ArgumentMatcher<String[]>) arr ->
                        arr != null &&
                        arr.length == 2 &&
                        Arrays.asList(arr).containsAll(
                                Arrays.asList("TLSv1.2", "TLSv1.3"))
        ));

        // enabled cipher suites
        verify(socket).setEnabledCipherSuites(argThat(
                (ArgumentMatcher<String[]>) arr ->
                        arr != null &&
                        arr.length == 1 &&
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256".equals(arr[0])
        ));

        // client‑auth flags
        verify(socket).setNeedClientAuth(true);
        verify(socket).setWantClientAuth(false);

        // hostname verification
        verify(socket).setHostnameVerification(true);
    }
}
