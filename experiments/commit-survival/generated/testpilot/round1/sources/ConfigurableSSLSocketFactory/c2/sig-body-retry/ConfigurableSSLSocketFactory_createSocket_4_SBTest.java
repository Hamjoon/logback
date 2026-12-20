package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException,
            IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        final String host = "example.com";
        final int port = 443;

        // mock the underlying SSLSocket that the delegate will return
        SSLSocket mockSslSocket = mock(SSLSocket.class);

        // mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegateFactory = mock(SSLSocketFactory.class);
        when(mockDelegateFactory.createSocket(host, port)).thenReturn(mockSslSocket);

        // mock the SSLParametersConfiguration (the class that performs configuration)
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);

        // create the factory under test – it requires the configuration and the delegate
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParameters, mockDelegateFactory);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // ----- assert --------------------------------------------------------
        // the socket returned by the factory must be the same instance the delegate created
        assertSame("Factory should return the socket produced by the delegate", mockSslSocket, result);

        // verify that the delegate was called exactly once with the supplied host/port
        verify(mockDelegateFactory, times(1)).createSocket(host, port);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        // the captured argument must be an instance of the (private) inner class
        // ConfigurableSSLSocketFactory$SSLConfigurableSocket and must wrap the same socket
        Object captured = captor.getValue();
        assertNotNull("configure should receive a non‑null argument", captured);
        assertTrue("configure should receive an SSLConfigurableSocket",
                captured.getClass().getName()
                        .equals(ConfigurableSSLSocketFactory.class.getName() + "$SSLConfigurableSocket"));

        // use reflection to obtain the underlying socket from the wrapper
        java.lang.reflect.Field socketField = captured.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket wrappedSocket = (Socket) socketField.get(captured);
        assertSame("The SSLConfigurableSocket must wrap the socket returned by the delegate",
                mockSslSocket, wrappedSocket);
    }
}
