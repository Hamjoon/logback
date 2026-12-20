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
        // Arrange
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        String host = "example.com";
        int port = 1234;

        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Find the private SSLSocketFactory field (named differently in various versions)
        Field delegateField = null;
        for (Field f : ConfigurableSSLSocketFactory.class.getDeclaredFields()) {
            if (SSLSocketFactory.class.isAssignableFrom(f.getType())) {
                delegateField = f;
                break;
            }
        }
        assertNotNull("Could not locate the SSLSocketFactory delegate field in ConfigurableSSLSocketFactory", delegateField);
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame("The socket returned by createSocket should be the mock socket", mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);
    }
}
