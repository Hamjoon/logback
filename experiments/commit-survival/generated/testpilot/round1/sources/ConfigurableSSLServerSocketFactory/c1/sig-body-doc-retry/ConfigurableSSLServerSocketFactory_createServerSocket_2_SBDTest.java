package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // mock the delegate SSLServerSocketFactory
        SSLServerSocketFactory mockDelegate = mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);
        when(mockDelegate.createServerSocket(port, backlog)).thenReturn(mockSslSocket);

        // mock the SSLParametersConfiguration used by the factory
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);

        // create the factory under test using the constructor that accepts the
        // parameters configuration and the delegate factory
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockParameters, mockDelegate);

        // ----- act -----------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port, backlog);

        // ----- assert ---------------------------------------------------------
        // the returned socket must be the same instance we mocked
        assertSame("Factory should return the socket produced by the delegate",
                mockSslSocket, resultSocket);

        // verify delegate was called exactly once with the supplied arguments
        verify(mockDelegate, times(1)).createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        // The captured argument must be an SSLConfigurableServerSocket wrapping our mockSslSocket
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertThat("configure should receive an SSLConfigurableServerSocket",
                wrapper, instanceOf(SSLConfigurableServerSocket.class));

        // The wrapper should expose the same underlying SSLServerSocket.
        // The underlying delegate field is private; obtain it via reflection.
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        Object underlying = delegateField.get(wrapper);
        assertSame("Wrapper must contain the original SSLServerSocket",
                mockSslSocket, underlying);
    }
}
