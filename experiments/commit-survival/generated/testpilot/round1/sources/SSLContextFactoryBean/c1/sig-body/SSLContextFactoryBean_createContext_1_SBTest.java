package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;

public class SSLContextFactoryBean_createContext_1_SBTest {

    @Test
    public void testCreateContext() throws NoSuchProviderException, NoSuchAlgorithmException,
            KeyManagementException, UnrecoverableKeyException, KeyStoreException, CertificateException {

        // Arrange – create the bean and configure a deterministic protocol
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLSv1.2");          // any protocol supported by the JDK is fine

        // Mock ContextAware to capture the informational message
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act – invoke the method under test
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert – the returned SSLContext must be non‑null and use the requested protocol
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("Protocol should match the one set on the bean", "TLSv1.2", sslContext.getProtocol());

        // Verify that the bean logged the expected info message via ContextAware
        Mockito.verify(mockContext).addInfo(Mockito.argThat(msg ->
                msg != null
                && msg.contains("SSL protocol 'TLSv1.2'")
                && msg.contains("provider")));
    }
}
