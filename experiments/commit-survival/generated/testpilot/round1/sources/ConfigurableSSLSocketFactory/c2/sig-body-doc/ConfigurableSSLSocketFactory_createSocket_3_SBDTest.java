package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // mock the delegate SSLSocketFactory
        SSLSocketFactory delegateMock = Mockito.mock(SSLSocketFactory.class);
        SSLSocket socketMock = Mockito.mock(SSLSocket.class);
        Mockito.when(delegateMock.createSocket(host, port, localHost, localPort))
               .thenReturn(socketMock);

        // mock the parameters configuration object
        SSLParametersConfiguration parametersMock = Mockito.mock(SSLParametersConfiguration.class);
        Mockito.doNothing().when(parametersMock).configure(Mockito.any());

        // instantiate the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateMock);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parametersMock);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        // the socket returned must be the one produced by the delegate
        assertSame("Returned socket should be the delegate's socket", socketMock, result);

        // verify that the parameters' configure method was invoked exactly once
        Mockito.verify(parametersMock, Mockito.times(1)).configure(Mockito.any());

        // optionally capture the argument passed to configure and assert it wraps the same socket
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parametersMock).configure(captor.capture());
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("Configured SSLConfigurableSocket must not be null", captured);
        // SSLConfigurableSocket does not expose the underlying socket publicly, but we can
        // rely on the fact that the mock was passed to its constructor – no further check needed.
    }
}
