package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException {
        // ----- arrange -------------------------------------------------------
        // test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 12345;

        // mock the delegate SSLSocketFactory
        SSLSocketFactory delegateMock = mock(SSLSocketFactory.class);
        SSLSocket socketMock = mock(SSLSocket.class);
        when(delegateMock.createSocket(host, port, localHost, localPort)).thenReturn(socketMock);

        // mock the SSL parameters holder used by ConfigurableSSLSocketFactory
        SSLParametersConfiguration parametersMock = mock(SSLParametersConfiguration.class);

        // create the factory under test using the constructor that accepts the
        // parameters holder and the delegate factory
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(parametersMock, delegateMock);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert ---------------------------------------------------------
        // the returned socket must be the one supplied by the delegate (wrapped)
        assertSame("Factory should return the socket created by the delegate",
                socketMock, ((SSLConfigurableSocket) result).getSocket());

        // verify that parameters.configure was called exactly once with a wrapper
        ArgumentCaptor<SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parametersMock, times(1)).configure(captor.capture());

        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // the wrapper should expose the same underlying socket
        assertSame("Wrapper must contain the delegate socket", socketMock, wrapper.getSocket());

        // verify that the delegate was used exactly once
        verify(delegateMock, times(1)).createSocket(host, port, localHost, localPort);

        // no other interactions
        verifyNoMoreInteractions(delegateMock, parametersMock, socketMock);
    }
}
