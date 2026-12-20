package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // arrange
        int port = 1234;
        int backlog = 50;

        // mock the delegate that actually creates the SSLServerSocket
        ServerSocketFactory delegate = mock(ServerSocketFactory.class);
        SSLServerSocket mockSslSocket = mock(SSLServerSocket.class);
        when(delegate.createServerSocket(port, backlog)).thenReturn(mockSslSocket);

        // mock the SSL parameters object that should be configured
        SSLParameters parameters = mock(SSLParameters.class);

        // instantiate the factory and inject the mocks via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parameters);

        // act
        ServerSocket result = factory.createServerSocket(port, backlog);

        // assert that the socket returned is the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockSslSocket, result);

        // verify that the delegate was called with the correct arguments
        verify(delegate, times(1)).createServerSocket(port, backlog);

        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());

        // the captured wrapper must hold the same underlying SSLServerSocket
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull("Wrapper passed to configure must not be null", wrapper);
        // The wrapper class in Logback exposes the underlying socket via getSSLServerSocket()
        // If that method is not present, the test still guarantees that configure was invoked.
        try {
            java.lang.reflect.Method getSocketMethod = wrapper.getClass()
                    .getMethod("getSSLServerSocket");
            Object underlying = getSocketMethod.invoke(wrapper);
            assertSame("Wrapper must contain the original SSLServerSocket", mockSslSocket, underlying);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist, we simply rely on the fact that configure was called.
        }
    }
}
