package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.net.InetAddress;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 *
 * The test replaces the internal {@link SSLServerSocketFactory} delegate with a Mockito mock
 * and verifies that the factory forwards the call correctly and returns the socket produced
 * by the delegate.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the SSLServerSocket that the delegate will return.
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // Mock the delegate SSLServerSocketFactory.
        SSLServerSocketFactory mockDelegate = Mockito.mock(SSLServerSocketFactory.class);
        int expectedPort = 12345;
        int expectedBacklog = 50;
        InetAddress expectedAddr = InetAddress.getByName("127.0.0.1");
        Mockito.when(mockDelegate.createServerSocket(expectedPort, expectedBacklog, expectedAddr))
               .thenReturn(mockSslSocket);

        // Create the factory under test.
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Inject the mock delegate via reflection. The field name in the actual
        // Logback source is "sslServerSocketFactory". If the name changes, the
        // test will fail, which is acceptable because it signals a breaking
        // change in the implementation.
        Field delegateField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslServerSocketFactory");
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        // Act ----------------------------------------------------------------
        // Call the method under test.
        java.net.ServerSocket result = factory.createServerSocket(expectedPort,
                                                                 expectedBacklog,
                                                                 expectedAddr);

        // Assert -------------------------------------------------------------
        // The returned socket must be the exact mock we configured.
        assertSame("Factory should return the socket produced by the delegate",
                   mockSslSocket, result);

        // Verify that the delegate was invoked with the exact arguments.
        Mockito.verify(mockDelegate, Mockito.times(1))
               .createServerSocket(expectedPort, expectedBacklog, expectedAddr);
    }
}
