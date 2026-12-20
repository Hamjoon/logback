package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableServerSocket#setNeedClientAuth(boolean)}.
 * The test verifies that the call is correctly delegated to the underlying
 * {@link SSLServerSocket} instance.
 */
public class SSLConfigurableServerSocket_setNeedClientAuth_7_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock SSLServerSocket that will act as the delegate.
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Create an instance of SSLConfigurableServerSocket using the no‑arg constructor.
        // The class under test does not expose a public constructor that accepts a delegate,
        // so we use reflection to inject the mock.
        SSLConfigurableServerSocket socket = SSLConfigurableServerSocket.class
                .getDeclaredConstructor()
                .newInstance();

        // Inject the mock delegate into the private 'delegate' field.
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act & Assert: verify that the delegate receives the correct boolean value.
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
