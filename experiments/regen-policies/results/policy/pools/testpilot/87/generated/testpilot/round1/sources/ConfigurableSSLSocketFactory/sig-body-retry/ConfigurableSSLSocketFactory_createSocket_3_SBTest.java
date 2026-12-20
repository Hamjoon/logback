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
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);

        // create a factory instance using the mocked collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegateFactory);

        // ----- act -----------------------------------------------------------
        SSLSocket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        // the socket returned must be the wrapper created by the factory
        assertNotNull("Factory should return a non‑null socket", result);
        assertTrue("Returned socket must be an instance of SSLConfigurableSocket",
                   result instanceof SSLConfigurableSocket);

        SSLConfigurableSocket wrapper = (SSLConfigurableSocket) result;

        // the delegate must have been called exactly once with the supplied arguments
        Mockito.verify(delegateFactory, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);

        // the parameters.configure method must have been invoked with the wrapper
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket capturedWrapper = captor.getValue();
        assertSame("The wrapper passed to parameters.configure must be the same instance returned by the factory",
                   wrapper, capturedWrapper);

        // verify that the wrapper really contains the delegate socket
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        SSLSocket underlying = (SSLSocket) socketField.get(wrapper);
        assertSame("The underlying socket inside the wrapper must be the one returned by the delegate",
                   delegateSocket, underlying);
    }
}
