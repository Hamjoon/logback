package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the delegate SSLSocketFactory and the SSLSocket it returns
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(delegate.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLParameters that should be asked to configure the socket
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // Create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        // The socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);

        // The parameters object must have been asked to configure the socket
        Mockito.verify(parameters, Mockito.times(1))
               .configure(Mockito.argThat(arg -> {
                   // The argument must be an SSLConfigurableSocket wrapping the same SSLSocket
                   return arg instanceof SSLConfigurableSocket &&
                          ((SSLConfigurableSocket) arg).getSocket() == mockSocket;
               }));
    }
}
