package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.verify;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_SBDTest {

    @Test
    public void testCreateContext() throws NoSuchProviderException, NoSuchAlgorithmException,
            KeyManagementException, UnrecoverableKeyException, KeyStoreException, CertificateException {

        // Mock the ContextAware to capture the info message
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Subclass SSLContextFactoryBean to control its protected behaviour
        SSLContextFactoryBean bean = new SSLContextFactoryBean() {
            @Override
            protected KeyManager[] createKeyManagers(ContextAware context) {
                // Return an empty array – no key material needed for this test
                return new KeyManager[0];
            }

            @Override
            protected TrustManager[] createTrustManagers(ContextAware context) {
                // Return an empty array – no trust material needed for this test
                return new TrustManager[0];
            }

            @Override
            protected SecureRandom createSecureRandom(ContextAware context) {
                // Return null to let SSLContext use its default SecureRandom
                return null;
            }
        };

        // Configure the bean (protocol is required for the test)
        bean.setProtocol("TLS");
        bean.setProvider(null); // use default provider

        // Invoke the method under test
        SSLContext sslContext = bean.createContext(mockContext);

        // Verify that the SSLContext is correctly created
        assertThat(sslContext, is(notNullValue()));
        assertThat(sslContext.getProtocol(), equalTo("TLS"));

        // Verify that an informational message was added to the ContextAware
        verify(mockContext).addInfo("SSL protocol 'TLS' provider 'null'");
    }
}
