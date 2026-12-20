package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // mock the delegate ServerSocketFactory
        ServerSocketFactory delegateMock = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket sslSocketMock = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegateMock.createServerSocket(port, backlog)).thenReturn(sslSocketMock);

        // mock the SSL parameters holder (the real class in Logback is
        // ch.qos.logback.core.net.ssl.SSLParameters)
        SSLParameters parametersMock = Mockito.mock(SSLParameters.class);

        // create the factory under test and inject the mocks via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateMock);

        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parametersMock);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the same SSLServerSocket that the delegate produced
        assertSame("Factory should return the socket created by the delegate", sslSocketMock, result);

        // verify that the delegate was called exactly once with the supplied arguments
        Mockito.verify(delegateMock, Mockito.times(1)).createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(parametersMock, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableServerSocket configuredWrapper = captor.getValue();
        assertNotNull("Configured wrapper must not be null", configuredWrapper);

        // the wrapper must hold the same underlying SSLServerSocket
        assertThat("Wrapper should contain the SSLServerSocket returned by the delegate",
                configuredWrapper.getSSLServerSocket(), sameInstance(sslSocketMock));
    }
}
