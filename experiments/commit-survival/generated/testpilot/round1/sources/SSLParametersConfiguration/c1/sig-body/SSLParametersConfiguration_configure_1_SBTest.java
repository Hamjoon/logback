package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;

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
        config.setEnabledProtocols("TLSv1.2,TLSv1.3");
        config.setEnabledCipherSuites("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256");
        config.setNeedClientAuth(true);
        config.setWantClientAuth(false);
        config.setHostnameVerification("STRICT");

        // -----------------------------------------------------------------
        // Arrange – mock an SSLConfigurable that reports supported/default
        // protocols and cipher suites.
        // -----------------------------------------------------------------
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);
        Mockito.when(socket.getSupportedProtocols())
               .thenReturn(new String[]{"TLSv1.1", "TLSv1.2", "TLSv1.3"});
        Mockito.when(socket.getDefaultProtocols())
               .thenReturn(new String[]{"TLSv1.2"});
        Mockito.when(socket.getSupportedCipherSuites())
               .thenReturn(new String[]{
                       "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                       "TLS_RSA_WITH_AES_128_CBC_SHA"
               });
        Mockito.when(socket.getDefaultCipherSuites())
               .thenReturn(new String[]{"TLS_RSA_WITH_AES_128_CBC_SHA"});

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        config.configure(socket);

        // -----------------------------------------------------------------
        // Assert – verify that the socket received the expected configuration.
        // -----------------------------------------------------------------
        // enabled protocols
        Mockito.verify(socket).setEnabledProtocols(Mockito.argThat(
                (ArgumentMatcher<String[]>) arr ->
                        arr != null &&
                        arr.length == 2 &&
                        Arrays.asList(arr).containsAll(
                                Arrays.asList("TLSv1.2", "TLSv1.3"))
        ));

        // enabled cipher suites
        Mockito.verify(socket).setEnabledCipherSuites(Mockito.argThat(
                (ArgumentMatcher<String[]>) arr ->
                        arr != null &&
                        arr.length == 1 &&
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256".equals(arr[0])
        ));

        // client‑auth flags
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // hostname verification
        Mockito.verify(socket).setHostnameVerification("STRICT");
    }
}
