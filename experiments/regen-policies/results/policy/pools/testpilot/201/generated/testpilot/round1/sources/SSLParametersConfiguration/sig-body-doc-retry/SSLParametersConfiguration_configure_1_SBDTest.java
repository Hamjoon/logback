package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.collection.IsArrayContaining.arrayContaining;

/**
 * Unit test for {@link SSLParametersConfiguration#configure(SSLConfigurable)}.
 * The test verifies that the configuration correctly:
 * <ul>
 *   <li>filters and sets enabled protocols</li>
 *   <li>filters and sets enabled cipher suites</li>
 *   <li>applies client‑auth flags</li>
 *   <li>applies hostname verification</li>
 * </ul>
 */
public class SSLParametersConfiguration_configure_1_SBDTest {

    @Test
    public void testConfigure() {
        // ----- arrange -------------------------------------------------------
        // Mock SSLConfigurable
        SSLConfigurable socket = Mockito.mock(SSLConfigurable.class);
        Mockito.when(socket.getSupportedProtocols())
                .thenReturn(new String[]{"TLSv1", "TLSv1.1", "TLSv1.2"});
        Mockito.when(socket.getDefaultProtocols())
                .thenReturn(new String[]{"TLSv1.2"});
        Mockito.when(socket.getSupportedCipherSuites())
                .thenReturn(new String[]{
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA"
                });
        Mockito.when(socket.getDefaultCipherSuites())
                .thenReturn(new String[]{"TLS_RSA_WITH_AES_256_CBC_SHA"});

        // Build a configuration that requests a subset of the supported values
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // The configuration class extends ContextAwareBase, so we give it a dummy Context
        Context dummyContext = new ContextBase();
        cfg.setContext(dummyContext);

        // The setters expect arrays, not a comma‑separated string
        cfg.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.1"});
        cfg.setEnabledCipherSuites(new String[]{"TLS_RSA_WITH_AES_256_CBC_SHA"});
        cfg.setNeedClientAuth(Boolean.TRUE);
        cfg.setWantClientAuth(Boolean.FALSE);
        // Hostname verification is a boolean flag in this class
        cfg.setHostnameVerification(true);

        // ----- act -----------------------------------------------------------
        cfg.configure(socket);

        // ----- assert --------------------------------------------------------
        // Verify that the socket received the correctly filtered protocol list
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledProtocols(protocolsCaptor.capture());
        String[] appliedProtocols = protocolsCaptor.getValue();
        // The order should be the same as supplied in the configuration
        assertThat(appliedProtocols, arrayContaining("TLSv1.2", "TLSv1.1"));

        // Verify that the socket received the correctly filtered cipher suite list
        ArgumentCaptor<String[]> cipherCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(socket).setEnabledCipherSuites(cipherCaptor.capture());
        String[] appliedCiphers = cipherCaptor.getValue();
        assertThat(appliedCiphers, arrayContaining("TLS_RSA_WITH_AES_256_CBC_SHA"));

        // Verify client‑auth flags
        Mockito.verify(socket).setNeedClientAuth(true);
        Mockito.verify(socket).setWantClientAuth(false);

        // Verify hostname verification flag
        Mockito.verify(socket).setHostnameVerification(true);
    }
}
