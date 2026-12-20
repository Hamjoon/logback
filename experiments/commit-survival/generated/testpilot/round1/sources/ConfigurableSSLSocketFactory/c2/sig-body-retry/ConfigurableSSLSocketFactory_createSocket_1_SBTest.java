package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the exact arguments.</li>
 *   <li>The socket returned by the delegate is returned unchanged by the factory.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableSocket} that wraps the same socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SBTest {

    @Test
    public void testCreateSocket() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Mock the delegate SSLSocketFactory
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);

        // Mock the custom SSLParameters class used by ConfigurableSSLSocketFactory
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // Create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(delegate, parameters);

        // Prepare test arguments
        InetAddress remoteAddr = InetAddress.getByName("1.2.3.4");
        int remotePort = 1234;
        InetAddress localAddr = InetAddress.getByName("5.6.7.8");
        int localPort = 5678;

        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(delegate.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // ----- Act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- Assert --------------------------------------------------------
        // 1. The returned socket is the same instance the delegate produced
        assertSame("Factory should return the socket supplied by the delegate", mockSocket, result);

        // 2. Verify that the delegate was called exactly once with the supplied arguments
        Mockito.verify(delegate, Mockito.times(1))
               .createSocket(remoteAddr, remotePort, localAddr, localPort);

        // 3. Capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("configure should receive a non‑null SSLConfigurableSocket", captured);
        // The SSLConfigurableSocket should wrap the same SSLSocket instance
        assertSame("SSLConfigurableSocket must wrap the socket returned by the delegate",
                   mockSocket, captured.getSocket());

        // 4. (Optional) sanity check that the captured object is of the expected type
        assertThat(captured, instanceOf(SSLConfigurableSocket.class));
    }
}
