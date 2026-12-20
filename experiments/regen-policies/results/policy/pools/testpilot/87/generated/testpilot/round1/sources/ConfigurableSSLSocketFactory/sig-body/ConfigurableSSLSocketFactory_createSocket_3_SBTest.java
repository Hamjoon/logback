package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 0;

        // mock the socket that the delegate will return
        SSLSocket delegateSocket = Mockito.mock(SSLSocket.class);

        // mock the delegate SSLSocketFactory
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(delegateFactory.createSocket(host, port, localHost, localPort))
               .thenReturn(delegateSocket);

        // mock the Logback‑specific SSLParameters holder
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // create a real factory instance and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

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
        assertSame("Factory should return the socket created by the delegate",
                   delegateSocket, result);

        // the delegate must have been called exactly once with the supplied arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);

        // the parameters.configure method must have been invoked with a wrapper that
        // contains the same underlying socket
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to parameters.configure must not be null", wrapper);
        assertSame("Wrapper must contain the socket returned by the delegate",
                   delegateSocket, wrapper.getSocket());
    }
}
