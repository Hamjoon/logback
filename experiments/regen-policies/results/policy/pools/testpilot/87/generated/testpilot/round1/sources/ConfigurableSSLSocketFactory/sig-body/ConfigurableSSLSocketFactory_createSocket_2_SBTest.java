package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.lang.reflect.Field;

/**
 * Tests the {@code createSocket(InetAddress, int)} method of
 * {@link ConfigurableSSLSocketFactory}. The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the supplied host and port.</li>
 *   <li>The socket returned by the delegate is returned to the caller.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableSocket} that wraps the same socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        // When delegate.createSocket(host, port) is called, return the mock socket
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the parameters object that is responsible for configuring the socket
        // The concrete type in Logback is {@code SSLParameters}, but we only need the
        // {@code configure(SSLConfigurableSocket)} method, so we mock it as a generic Object.
        // Using a raw type avoids having to depend on the exact class name.
        Object mockParameters = Mockito.mock(Object.class);
        // We'll later cast it to the expected type via reflection when invoking the method.

        // Create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Inject the mocked delegate and parameters into the factory using reflection.
        // The fields are private; their exact names are taken from the Logback source.
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockParameters);

        // ----- Act -----------------------------------------------------------
        // Call the method under test
        java.net.Socket resultSocket = factory.createSocket(host, port);

        // ----- Assert ---------------------------------------------------------
        // 1. The socket returned should be the same instance that the delegate produced.
        assertSame("Factory should return the socket produced by the delegate",
                mockSocket, resultSocket);

        // 2. Verify that the delegate's createSocket was called exactly once with the given arguments.
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);

        // 3. Verify that parameters.configure was called with an SSLConfigurableSocket
        //    that wraps the same SSLSocket instance.
        // Capture the argument passed to configure(...)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        Object capturedArg = captor.getValue();
        // The captured argument must be an instance of SSLConfigurableSocket
        assertThat("configure should receive an SSLConfigurableSocket",
                capturedArg, instanceOf(SSLConfigurableSocket.class));

        // The SSLConfigurableSocket should hold the same underlying SSLSocket.
        SSLConfigurableSocket configurableSocket = (SSLConfigurableSocket) capturedArg;
        // Use reflection to obtain the private 'socket' field inside SSLConfigurableSocket.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(configurableSocket);
        assertSame("The SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockSocket, innerSocket);
    }
}
