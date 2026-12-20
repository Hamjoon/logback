package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_createContext_1_SBDTest {

    @Test
    public void testCreateContext() throws NoSuchProviderException, NoSuchAlgorithmException,
            KeyManagementException, UnrecoverableKeyException, KeyStoreException, CertificateException {

        // Mock ContextAware to capture the info message
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Use a real instance of the bean (no need to spy or stub private helpers)
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Configure the bean – use the standard TLS protocol, no provider
        bean.setProtocol("TLS");
        bean.setProvider(null); // explicit, though default is null

        // Invoke the method under test
        SSLContext sslContext = bean.createContext(mockContext);

        // Basic assertions on the returned SSLContext
        assertNotNull("SSLContext should not be null", sslContext);
        assertThat("Protocol should be TLS", sslContext.getProtocol(), equalToIgnoringCase("TLS"));

        // Verify that the ContextAware received the expected info message
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockContext).addInfo(captor.capture());
        String loggedMessage = captor.getValue();

        assertThat("Info message should contain protocol", loggedMessage, containsString("SSL protocol 'TLS'"));
        // Provider is null, so the provider part may be "null" or omitted – accept either
        assertThat("Info message should mention provider", loggedMessage, anyOf(
                containsString("provider 'null'"),
                not(containsString("provider"))
        ));
    }
}
