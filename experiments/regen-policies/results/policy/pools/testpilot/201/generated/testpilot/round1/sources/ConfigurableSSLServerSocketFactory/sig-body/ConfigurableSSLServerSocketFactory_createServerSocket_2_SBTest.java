package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.ServerSocket;
import java.lang.reflect.Field;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SBTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // arrange
        int port = 1234;
        int backlog = 50;

        // mock the delegate that actually creates the SSLServerSocket
        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port, backlog)).thenReturn(mockedSslSocket);

        // mock the SSL parameters object that should be asked to configure the socket
        SSLParameters mockedParameters = Mockito.mock(SSLParameters.class);

        // instantiate the factory and inject the mocks via reflection (the fields are package‑private)
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        Field delegateField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegate);

        Field parametersField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, mockedParameters);

        // act
        ServerSocket result = factory.createServerSocket(port, backlog);

        // assert that the socket returned is exactly the one produced by the delegate
        assertSame("Factory should return the socket created by the delegate", mockedSslSocket, result);

        // verify that the delegate was called with the correct arguments
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port, backlog);

        // verify that the parameters' configure method was invoked once with any SSLConfigurableServerSocket
        Mockito.verify(mockedParameters, Mockito.times(1)).configure(Mockito.any());
    }
}
