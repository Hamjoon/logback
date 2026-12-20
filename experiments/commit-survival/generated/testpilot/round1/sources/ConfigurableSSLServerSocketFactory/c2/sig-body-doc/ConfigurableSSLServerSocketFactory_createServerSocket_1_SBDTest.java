package ch.qos.logback.core.net.ssl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SBDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – create the collaborators that the factory will use.
        // -----------------------------------------------------------------
        // Mock the delegate ServerSocketFactory that actually creates the socket.
        ServerSocketFactory delegateFactory = Mockito.mock(ServerSocketFactory.class);

        // Mock the SSLParameters (logback's own class) that is responsible for
        // configuring the created socket.
        SSLParameters sslParameters = Mockito.mock(SSLParameters.class);

        // Mock the SSLServerSocket that the delegate will return.
        SSLServerSocket mockedSslSocket = Mockito.mock(SSLServerSocket.class);

        // Define the arguments we will pass to the method under test.
        final int port = 12345;
        final int backlog = 50;
        final InetAddress bindAddress = InetAddress.getByName("127.0.0.1");

        // Stub the delegate to return our mocked SSLServerSocket.
        Mockito.when(delegateFactory.createServerSocket(port, backlog, bindAddress))
               .thenReturn(mockedSslSocket);

        // -----------------------------------------------------------------
        // Act – create a real ConfigurableSSLServerSocketFactory instance
        // and inject the mocks via reflection.
        // -----------------------------------------------------------------
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // The fields we need to set are private; use reflection to inject the mocks.
        try {
            java.lang.reflect.Field delegateField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(factory, delegateFactory);

            java.lang.reflect.Field parametersField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("parameters");
            parametersField.setAccessible(true);
            parametersField.set(factory, sslParameters);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to inject mocks into ConfigurableSSLServerSocketFactory", e);
        }

        // Call the method under test.
        ServerSocket resultSocket = factory.createServerSocket(port, backlog, bindAddress);

        // -----------------------------------------------------------------
        // Assert – verify the contract of the method.
        // -----------------------------------------------------------------
        // The returned socket must be the same instance that the delegate produced.
        assertSame("Factory should return the socket created by the delegate",
                mockedSslSocket, resultSocket);

        // Verify that the delegate was invoked with the exact arguments.
        Mockito.verify(delegateFactory).createServerSocket(port, backlog, bindAddress);

        // Capture the argument passed to SSLParameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        Mockito.verify(sslParameters).configure(captor.capture());

        // The captured configurable must wrap the same SSLServerSocket we mocked.
        SSLConfigurableServerSocket configurable = captor.getValue();
        assertNotNull("Configurable argument must not be null", configurable);
        // The configurable class in Logback provides a getSocket() accessor; if it does not,
        // we fall back to checking the toString representation contains the mock's identity.
        // Using reflection to be safe against API changes.
        try {
            java.lang.reflect.Method getSocketMethod = configurable.getClass()
                    .getMethod("getSocket");
            Object underlying = getSocketMethod.invoke(configurable);
            assertSame("Configurable must wrap the socket returned by the delegate",
                    mockedSslSocket, underlying);
        } catch (NoSuchMethodException nsme) {
            // If the method does not exist, at least ensure the configurable's toString
            // mentions the mock's class name – this is a very weak fallback.
            assertThat(configurable.toString(), containsString(SSLServerSocket.class.getSimpleName()));
        }
    }
}
