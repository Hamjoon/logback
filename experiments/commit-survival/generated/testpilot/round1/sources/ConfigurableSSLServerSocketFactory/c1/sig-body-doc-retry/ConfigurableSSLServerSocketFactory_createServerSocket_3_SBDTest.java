package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLParameters;
import java.net.ServerSocket;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link ServerSocketFactory} is invoked with the supplied port.</li>
 *   <li>The returned {@link ServerSocket} is a {@link SSLConfigurableServerSocket}
 *       that wraps the socket produced by the delegate.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with the
 *       {@link SSLConfigurableServerSocket} wrapper.</li>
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

        // Mock the SSLParameters to verify that its configure method is called.
        SSLParameters mockParameters = Mockito.mock(SSLParameters.class);

        // Create the factory under test.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegateFactory, mockParameters);

        // ----- Act -----------------------------------------------------------
        ServerSocket resultSocket = factory.createServerSocket(port);

        // ----- Assert --------------------------------------------------------
        // The factory should return a wrapper, not the raw delegate socket.
        assertTrue("Factory must return an SSLConfigurableServerSocket wrapper",
                resultSocket instanceof SSLConfigurableServerSocket);

        // Verify that the wrapper really contains the mock SSLServerSocket.
        SSLConfigurableServerSocket wrapper = (SSLConfigurableServerSocket) resultSocket;
        java.lang.reflect.Field socketField = wrapper.getClass()
                .getDeclaredField("socket");
        socketField.setAccessible(true);
        Object innerSocket = socketField.get(wrapper);
        assertSame("Wrapper must contain the delegate's socket", mockSslSocket, innerSocket);

        // Verify that the delegate's createServerSocket method was called once with the correct port.
        Mockito.verify(delegateFactory, Mockito.times(1)).createServerSocket(port);

        // Verify that parameters.configure was called exactly once with the wrapper.
        Mockito.verify(mockParameters, Mockito.times(1)).configure(Mockito.same(wrapper));
    }
}
