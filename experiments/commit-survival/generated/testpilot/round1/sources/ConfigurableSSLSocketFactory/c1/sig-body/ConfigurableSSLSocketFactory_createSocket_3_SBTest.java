package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Field;

/**
 * Tests the {@code createSocket(String, int, InetAddress, int)} method of
 * {@link ConfigurableSSLSocketFactory}. The test verifies that:
 * <ul>
 *   <li>The underlying delegate {@link SSLSocketFactory} is invoked with the
 *       exact arguments supplied to the factory.</li>
 *   <li>The socket returned by the delegate is returned unchanged by the
 *       factory.</li>
 *   <li>The {@code SSLParameters} instance is asked to configure the socket
 *       via an {@link SSLConfigurableSocket} wrapper.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        // test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 0;

        // mock the delegate SSLSocketFactory
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket delegateSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(delegateFactory.createSocket(host, port, localHost, localPort))
               .thenReturn(delegateSocket);

        // mock the SSLParameters (the class that performs configuration)
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // the fields are private; set them directly
        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateFactory);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // ----- act -----------------------------------------------------------
        SSLSocket result = (SSLSocket) factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        // the socket returned must be the one supplied by the delegate
        assertSame("Factory should return the socket produced by the delegate",
                delegateSocket, result);

        // verify delegate was called exactly once with the supplied arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        // the captured SSLConfigurableSocket must wrap the same delegate socket
        assertSame("SSLConfigurableSocket should wrap the delegate socket",
                delegateSocket, captured.getSocket());

        // no further interactions
        Mockito.verifyNoMoreInteractions(delegateFactory, parameters, delegateSocket);
    }
}
