package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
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

        // Mock the SSLParametersConfiguration that configures the socket
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that accepts the two collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // ----- Act -----------------------------------------------------------
        // Call the method under test
        Socket resultSocket = factory.createSocket(host, port);

        // ----- Assert ---------------------------------------------------------
        // 1. The socket returned should be the same instance that the delegate produced.
        assertSame("Factory should return the socket produced by the delegate",
                mockSocket, resultSocket);

        // 2. Verify that the delegate's createSocket was called exactly once with the given arguments.
        Mockito.verify(mockDelegate, Mockito.times(1)).createSocket(host, port);

        // 3. Verify that parameters.configure was called with an SSLConfigurableSocket
        //    that wraps the same SSLSocket instance.
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(mockParameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertThat("configure should receive an SSLConfigurableSocket",
                captured, instanceOf(SSLConfigurableSocket.class));

        // The SSLConfigurableSocket should hold the same underlying SSLSocket.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(captured);
        assertSame("The SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockSocket, innerSocket);
    }
}
