package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Constructor;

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

        // Find a suitable constructor (most Logback versions provide a
        // constructor that accepts the delegate SSLServerSocket). If such a
        // constructor is not present we fall back to any accessible constructor.
        Constructor<?> ctor = null;
        for (Constructor<?> c : SSLConfigurableServerSocket.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && SSLServerSocket.class.isAssignableFrom(params[0])) {
                ctor = c;
                break;
            }
        }
        if (ctor == null) {
            // As a safety‑net, use the no‑arg constructor (if it exists) and inject the delegate later.
            ctor = SSLConfigurableServerSocket.class.getDeclaredConstructor();
        }
        ctor.setAccessible(true);

        // Create the SSLConfigurableServerSocket instance.
        SSLConfigurableServerSocket socket;
        if (ctor.getParameterCount() == 1) {
            socket = (SSLConfigurableServerSocket) ctor.newInstance(mockDelegate);
        } else {
            socket = (SSLConfigurableServerSocket) ctor.newInstance();
            // Inject the mock delegate into the private 'delegate' field.
            java.lang.reflect.Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(socket, mockDelegate);
        }

        // Act & Assert: verify that the delegate receives the correct boolean value.
        socket.setNeedClientAuth(true);
        Mockito.verify(mockDelegate).setNeedClientAuth(true);

        socket.setNeedClientAuth(false);
        Mockito.verify(mockDelegate).setNeedClientAuth(false);
    }
}
