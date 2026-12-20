package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_3_SBTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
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

        // mock the SSL parameters holder (the type used by ConfigurableSSLSocketFactory)
        // In Logback this is ch.qos.logback.core.net.ssl.SSLParameters
        SSLParameters parametersMock = mock(SSLParameters.class);

        // create the factory under test and inject the mocks via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        Field delegateField = ConfigurableSSLSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateMock);

        Field parametersField = ConfigurableSSLSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parametersMock);

        // ----- act -----------------------------------------------------------
        java.net.Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert ---------------------------------------------------------
        // the returned socket must be the one supplied by the delegate
        assertSame("Factory should return the socket created by the delegate", socketMock, result);

        // verify that parameters.configure was called exactly once with a wrapper
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parametersMock, times(1)).configure(captor.capture());

        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // the wrapper should expose the same underlying socket
        assertSame("Wrapper must contain the delegate socket", socketMock, wrapper.getSocket());

        // no other interactions
        verifyNoMoreInteractions(delegateMock, parametersMock, socketMock);
    }
}
