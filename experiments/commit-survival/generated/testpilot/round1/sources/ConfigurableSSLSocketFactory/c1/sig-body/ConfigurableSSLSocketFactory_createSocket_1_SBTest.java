package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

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
        // Mock the SSLParameters (the type that holds configuration)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);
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

        // Instantiate the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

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
        assertSame("SSLConfigurableSocket should wrap the delegate's socket",
                mockSocket, capturedWrapper.getSocket());
    }
}
