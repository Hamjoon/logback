package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the supplied arguments.</li>
 *   <li>The returned {@link Socket} is the same instance produced by the delegate.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableSocket} that wraps the socket returned by the delegate.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        // Mock the SSLParametersConfiguration (the type that holds configuration)
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);
        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // Prepare address arguments
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        int remotePort = 8443;
        InetAddress localAddr = InetAddress.getByName("127.0.0.1");
        int localPort = 0; // let the system pick a free port

        // Stub the delegate to return the mocked socket
        Mockito.when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // Instantiate the factory under test using the constructor that accepts the
        // configuration and the delegate.
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(parameters, delegate);

        // ----- Act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- Assert --------------------------------------------------------
        // The socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);

        // Verify that the parameters.configure method was called exactly once
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        // The captured SSLConfigurableSocket must wrap the same SSLSocket instance
        SSLConfigurableSocket capturedWrapper = captor.getValue();
        assertNotNull("Captured SSLConfigurableSocket must not be null", capturedWrapper);

        // Use reflection to obtain the underlying socket from the wrapper
        Field innerSocketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        innerSocketField.setAccessible(true);
        Object innerSocket = innerSocketField.get(capturedWrapper);

        assertSame("SSLConfigurableSocket should wrap the delegate's socket",
                mockSocket, innerSocket);
    }
}
