package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.Socket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 * The test injects a mocked {@link SSLSocketFactory} into the
 * {@link ConfigurableSSLSocketFactory} instance via reflection and verifies
 * that the call is delegated correctly and the returned {@link Socket}
 * instance is the one provided by the mock.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the configuration object required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory with a null delegate (we will inject the mock later)
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, null);

        // Mock the delegate SSLSocketFactory and the Socket it should return
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        String host = "example.com";
        int port = 1234;

        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Locate the private SSLSocketFactory field (its name may vary across versions)
        Field delegateField = null;
        for (Field f : ConfigurableSSLSocketFactory.class.getDeclaredFields()) {
            if (SSLSocketFactory.class.isAssignableFrom(f.getType())) {
                delegateField = f;
                break;
            }
        }
        assertNotNull("Could not locate the SSLSocketFactory delegate field in ConfigurableSSLSocketFactory", delegateField);
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);   // inject the mock

        // Act ----------------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // Assert -------------------------------------------------------------
        assertSame("The socket returned by createSocket should be the mock socket", mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);
    }
}
