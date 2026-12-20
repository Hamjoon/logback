package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.ServerSocket;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link ServerSocketFactory} is invoked with the supplied port.</li>
 *   <li>The returned {@link ServerSocket} is the same instance produced by the delegate.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableServerSocket} that wraps the socket returned by the delegate.</li>
 * </ul>
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        final int port = 12345;

        // Mock the delegate ServerSocketFactory to return a mock SSLServerSocket.
        ServerSocketFactory delegateFactory = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegateFactory.createServerSocket(port)).thenReturn(mockSslSocket);

        // Mock the SSLParameters (or whatever type the factory expects) to verify
        // that its configure method is called with the proper wrapper.
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);

        // Create the factory under test.  The constructor used here matches the
        // one provided by Logback's ConfigurableSSLServerSocketFactory.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegateFactory, mockParameters);

        // ----- Act -----------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port);

        // ----- Assert --------------------------------------------------------
        // The factory should return exactly the socket produced by the delegate.
        assertSame("Factory must return the delegate's socket", mockSslSocket, resultSocket);

        // Verify that the delegate's createServerSocket method was called once with the correct port.
        Mockito.verify(delegateFactory, Mockito.times(1)).createServerSocket(port);

        // Verify that parameters.configure was called with an SSLConfigurableServerSocket
        // that wraps the mockSslSocket.
        Mockito.verify(mockParameters, Mockito.times(1)).configure(
                Mockito.argThat(arg -> {
                    // The argument must be an instance of SSLConfigurableServerSocket.
                    if (!(arg instanceof SSLConfigurableServerSocket)) {
                        return false;
                    }
                    SSLConfigurableServerSocket wrapper = (SSLConfigurableServerSocket) arg;

                    // Use reflection to obtain the private 'socket' field inside the wrapper.
                    try {
                        java.lang.reflect.Field socketField = wrapper.getClass()
                                .getDeclaredField("socket");
                        socketField.setAccessible(true);
                        Object innerSocket = socketField.get(wrapper);
                        return innerSocket == mockSslSocket;
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        // If we cannot access the field, the test should fail.
                        return false;
                    }
                })
        );
    }
}
