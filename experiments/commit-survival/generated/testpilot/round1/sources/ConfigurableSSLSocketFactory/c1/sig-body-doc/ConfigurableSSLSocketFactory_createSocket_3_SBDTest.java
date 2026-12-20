package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the exact arguments.</li>
 *   <li>The socket returned by the delegate is returned to the caller.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with an
 *       {@link SSLConfigurableSocket} that wraps the same socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create mocks for the collaborators
        // -----------------------------------------------------------------
        SSLSocketFactory delegateMock = Mockito.mock(SSLSocketFactory.class);
        SSLParameters parametersMock = Mockito.mock(SSLParameters.class);
        SSLSocket socketMock = Mockito.mock(SSLSocket.class);

        // Sample arguments
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // Stub the delegate to return our socket mock
        Mockito.when(delegateMock.createSocket(host, port, localHost, localPort))
               .thenReturn(socketMock);

        // -----------------------------------------------------------------
        // Create the factory instance and inject the mocks via reflection
        // -----------------------------------------------------------------
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The fields in ConfigurableSSLSocketFactory are private; we set them reflectively.
        java.lang.reflect.Field delegateField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(factory, delegateMock);

        java.lang.reflect.Field parametersField = ConfigurableSSLSocketFactory.class
                .getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(factory, parametersMock);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // -----------------------------------------------------------------
        // Assert – verify interactions and result
        // -----------------------------------------------------------------
        // 1. The returned socket must be the one supplied by the delegate.
        assertSame("Factory should return the socket produced by the delegate",
                socketMock, result);

        // 2. The delegate must have been called exactly once with the supplied arguments.
        Mockito.verify(delegateMock, Mockito.times(1))
               .createSocket(host, port, localHost, localPort);

        // 3. The parameters object must have been asked to configure an SSLConfigurableSocket
        //    that wraps the same socket.
        ArgumentCaptor<SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        Mockito.verify(parametersMock, Mockito.times(1)).configure(captor.capture());

        SSLConfigurableSocket captured = captor.getValue();
        // Use reflection to obtain the underlying socket from SSLConfigurableSocket
        java.lang.reflect.Method getSocketMethod = SSLConfigurableSocket.class
                .getDeclaredMethod("getSocket");
        getSocketMethod.setAccessible(true);
        Object innerSocket = getSocketMethod.invoke(captured);

        assertSame("The SSLConfigurableSocket should wrap the socket returned by the delegate",
                socketMock, innerSocket);
    }
}
