package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests the {@code createSocket(String, int)} method of {@link ConfigurableSSLSocketFactory}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is used to create the socket.</li>
 *   <li>The returned socket is the same instance produced by the delegate.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableSocket} that wraps the created socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLParameters (the type used inside ConfigurableSSLSocketFactory)
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        String host = "example.com";
        int port = 443;

        // Configure the delegate to return the mocked SSLSocket
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);

        // Create a real instance of the factory and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The fields 'delegate' and 'parameters' are private; set them reflectively
        java.lang.reflect.Field delegateField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        java.lang.reflect.Field parametersField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // ----- Act -----------------------------------------------------------
        Socket resultSocket = factory.createSocket(host, port);

        // ----- Assert --------------------------------------------------------
        // The socket returned by the factory must be the same instance the delegate created
        assertSame("Factory should return the socket created by the delegate",
                mockSslSocket, resultSocket);

        // Verify that the delegate's createSocket method was called exactly once with the given host/port
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);

        // Verify that parameters.configure was called once with an SSLConfigurableSocket
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        // The SSLConfigurableSocket passed to configure must wrap the same SSLSocket instance
        SSLConfigurableSocket passedConfigurable = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", passedConfigurable);
        // SSLConfigurableSocket provides a getSocket() method; use reflection if the method is not public
        java.lang.reflect.Method getSocketMethod = SSLConfigurableSocket.class
                .getDeclaredMethod("getSocket");
        getSocketMethod.setAccessible(true);
        Object wrappedSocket = getSocketMethod.invoke(passedConfigurable);
        assertSame("SSLConfigurableSocket must wrap the socket created by the delegate",
                mockSslSocket, wrappedSocket);
    }
}
