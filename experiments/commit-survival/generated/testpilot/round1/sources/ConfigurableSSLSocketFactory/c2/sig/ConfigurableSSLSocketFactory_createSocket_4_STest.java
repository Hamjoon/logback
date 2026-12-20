package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 * The test replaces the internal delegate {@link SSLSocketFactory} with a Mockito mock
 * and verifies that the call is correctly delegated and the returned socket is the mock.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange: create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Create a mock delegate SSLSocketFactory and a mock Socket to be returned
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        String host = "example.com";
        int port = 1234;

        // Stub the delegate to return the mock socket for the given host/port
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Use reflection to locate the private field that holds the delegate factory.
        // The field is expected to be of type SSLSocketFactory (or a superclass thereof).
        Field delegateField = null;
        for (Field f : ConfigurableSSLSocketFactory.class.getDeclaredFields()) {
            if (SSLSocketFactory.class.isAssignableFrom(f.getType())) {
                delegateField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the SSLSocketFactory delegate field in ConfigurableSSLSocketFactory", delegateField);
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        // Act: invoke the method under test
        Socket result = factory.createSocket(host, port);

        // Assert: the returned socket is the mock and the delegate was called exactly once
        assertSame("The socket returned by createSocket should be the mock socket supplied by the delegate",
                mockSocket, result);
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);
    }
}
