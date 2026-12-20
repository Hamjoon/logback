package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);

        // Mock the SSLParameters (the object that configures the socket)
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);

        // Create the factory instance (uses the default constructor)
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Inject the mocks into the private fields via reflection
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // Act
        java.net.Socket resultSocket = factory.createSocket(host, port);

        // Assert that the socket returned is the one supplied by the delegate
        assertSame("The socket returned by createSocket should be the delegate's socket",
                mockSslSocket, resultSocket);

        // Verify that the parameters' configure method was invoked exactly once
        Mockito.verify(mockParameters, Mockito.times(1))
                .configure(Mockito.argThat(arg -> {
                    // The argument must be an SSLConfigurableSocket wrapping the same SSLSocket
                    return arg instanceof SSLConfigurableSocket &&
                           ((SSLConfigurableSocket) arg).getSocket() == mockSslSocket;
                }));
    }
}
