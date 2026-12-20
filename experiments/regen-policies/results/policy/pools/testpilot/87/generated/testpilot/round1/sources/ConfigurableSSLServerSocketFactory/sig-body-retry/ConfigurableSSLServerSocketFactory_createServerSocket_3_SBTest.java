package ch.qos.logback.core.net.ssl;

// Use JUnit‑4, Mockito and Hamcrest
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link ServerSocketFactory} is invoked with the supplied port.</li>
 *   <li>The returned socket is the same instance produced by the delegate and is an {@link SSLServerSocket}.</li>
 *   <li>The {@code parameters} object receives a call to {@code configure(...)} with a wrapper that
 *       contains the same underlying {@link SSLServerSocket}.</li>
 * </ul>
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SBTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – mock the collaborators
        // -----------------------------------------------------------------
        final int port = 12345;

        ServerSocketFactory delegate = Mockito.mock(ServerSocketFactory.class);
        SSLServerSocket sslSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(delegate.createServerSocket(port)).thenReturn(sslSocket);

        // The Logback class that holds SSL configuration
        SSLParameters parameters = Mockito.mock(SSLParameters.class);

        // -----------------------------------------------------------------
        // Act – create the factory and invoke the method under test
        // -----------------------------------------------------------------
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(delegate, parameters);

        ServerSocket result = factory.createServerSocket(port);

        // -----------------------------------------------------------------
        // Assert – verify interactions and returned value
        // -----------------------------------------------------------------
        // 1. The delegate must have been called exactly once with the given port
        Mockito.verify(delegate, Mockito.times(1)).createServerSocket(port);

        // 2. The socket returned by the factory must be the same instance the delegate gave us
        assertSame("Factory should return the delegate's socket", sslSocket, result);
        assertTrue("Returned socket must be an SSLServerSocket", result instanceof SSLServerSocket);

        // 3. The parameters object must have been asked to configure a wrapper that
        //    contains the same underlying SSLServerSocket.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(parameters, Mockito.times(1)).configure(captor.capture());

        Object wrapper = captor.getValue();
        assertNotNull("configure(...) should receive a non‑null wrapper", wrapper);

        // The wrapper is expected to hold the real SSLServerSocket in a private field.
        // We look for any field whose type is assignable from ServerSocket and compare
        // its value with the mock we created.
        boolean found = false;
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            if (ServerSocket.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object inner = f.get(wrapper);
                    if (inner == sslSocket) {
                        found = true;
                        break;
                    }
                } catch (IllegalAccessException e) {
                    // ignore – the test will fail later if we cannot read the field
                }
            }
        }
        assertTrue("Wrapper should contain the underlying SSLServerSocket", found);
    }
}
